# Status

Last updated: 2026-12-27. Update this file with every change.

## Done
- M0–M7 features: discovery, 1:1 chat, rooms, ephemerality, intents and icebreakers, Need Help Nearby, block, opt-in map.
- Room names work in every script and with emoji only.
- Room messages left behind by a killed app are deleted on the next start.
- The icebreaker and room membership are enforced on the receiving phone, not just in the UI.
- Block screen and docs say a block lasts until the other person restarts the app.
- Last step of the demo script matches the shared helper chat.
- 73 unit tests pass.

## Pending
- Review and merge of branch `fix/room-names-purge-icebreaker` (not pushed).
- Two-phone checkpoints C–H in [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md); only M1 and M2 are recorded as verified.
- Checkpoint F step 2 in the same guide still says "I can help" opens a direct chat; it opens the shared helper chat.
- A 1:1 chat starts a new thread after either person restarts the app, so Checkpoint B step 3 needs rewording.
- Unit tests for `NearbyManager` and `MeshRouter`.
- Demo video.
- Release prep: version still `0.2.0-m2`, no release signing, no CI.
- Deferred: QR contacts, Event Companion.

## Next
1. Review the branch, then merge it to `main`.
2. Run checkpoints C–H on two phones, including the three fixes above, and fix what comes up.
3. Correct the two outdated checkpoints and bump the version.
4. Record the demo video.
