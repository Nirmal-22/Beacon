package com.beacon.domain

import com.beacon.data.ChatRepository
import com.beacon.data.FakeDao
import com.beacon.data.FakeIdentity
import com.beacon.data.FakeTransport
import com.beacon.nearby.protocol.BeaconEnvelope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InboxPolicyTest {

    private val identity = FakeIdentity()
    private val gate = DmGate()
    private val rooms = RoomRegistry(identity)
    private var time = 0L
    private val help = HelpBoard(identity, now = { time })
    private val policy = InboxPolicy(identity, gate, rooms, help)

    private val them = "bbbb-remote"
    private val dm = IdGen.dmRoomCode(identity.sessionId, them)

    @Test
    fun `dm that skips the icebreaker is not stored, counted or ACKed`() = runTest {
        val dao = FakeDao()
        val transport = FakeTransport()
        val repo = ChatRepository(dao, transport, identity, backgroundScope, accepts = policy::accepts)
        testScheduler.runCurrent()
        val message = BeaconEnvelope(
            type = BeaconEnvelope.TYPE_CHAT_MSG, msgId = "m-1", senderId = them,
            senderName = "Them", roomCode = dm, ts = 1, body = "hi",
        )

        transport.inbound.emit("ep-1" to message)
        testScheduler.runCurrent()
        assertTrue(dao.rows.isEmpty())
        assertTrue(repo.unreadCounts.value.isEmpty())
        assertTrue(transport.sent.isEmpty())

        gate.onRequestReceived(them, "👍")
        gate.onLocalReply(them, accepted = true)
        transport.inbound.emit("ep-1" to message)
        testScheduler.runCurrent()
        assertEquals(setOf("m-1"), dao.rows.keys)
    }

    @Test
    fun `an unanswered or declined icebreaker does not let messages in`() {
        gate.onRequestReceived(them, "👍")
        assertFalse(policy.accepts(dm, them))
        gate.onLocalReply(them, accepted = false)
        assertFalse(policy.accepts(dm, them))
    }

    @Test
    fun `a message back from someone I sent an icebreaker to unlocks the chat`() {
        gate.onRequestSent(them, "👍")
        assertTrue(policy.accepts(dm, them))
        assertTrue(gate.isUnlocked(them))
    }

    @Test
    fun `my open help request lets helpers message me until it expires`() {
        help.createPost(HelpCategory.CHARGER, "USB-C?", ttlMinutes = 10)
        assertTrue(policy.accepts(dm, them))

        time = 11 * 60_000L
        assertTrue(policy.accepts(dm, them)) // conversation already open
        val late = "cccc-late"
        assertFalse(policy.accepts(IdGen.dmRoomCode(identity.sessionId, late), late))
    }

    @Test
    fun `an unlocked peer cannot post into someone else's thread`() {
        gate.unlock(them)
        assertFalse(policy.accepts(IdGen.dmRoomCode(identity.sessionId, "cccc-other"), them))
    }

    @Test
    fun `room messages only arrive for rooms I joined`() {
        assertFalse(policy.accepts("cafe", them))
        rooms.join("cafe")
        assertTrue(policy.accepts("cafe", them))
        rooms.leave("cafe")
        assertFalse(policy.accepts("cafe", them))
    }
}
