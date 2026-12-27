package com.beacon.domain

import com.beacon.data.Identity

/**
 * Decides whether an incoming chat message may be stored and shown. The UI
 * only hides the text box while a DM is locked; this is the receiving side of
 * that rule, so a modified client can't skip the icebreaker. Pure Kotlin.
 */
class InboxPolicy(
    private val identity: Identity,
    private val gate: DmGate,
    private val rooms: RoomRegistry,
    private val help: HelpBoard,
) {

    fun accepts(roomCode: String, senderId: String): Boolean {
        if (!roomCode.startsWith("dm:")) return rooms.rooms.value[roomCode]?.isJoined == true
        // A DM only counts in the sender's own thread with me.
        if (roomCode != IdGen.dmRoomCode(identity.sessionId, senderId)) return false
        if (gate.isUnlocked(senderId)) return true

        // Two cases where I already invited them: I sent the icebreaker (their
        // message is a yes, even if the reply got lost), or I have an open help
        // request, which anyone nearby may answer privately.
        val invited = gate.stateFor(senderId) == DmGate.State.SENT ||
            help.myActivePayloads().isNotEmpty()
        if (invited) gate.unlock(senderId)
        return invited
    }
}
