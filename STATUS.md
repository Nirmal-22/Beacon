# Status

Last updated: 2026-12-27. Update this file with every change.

## Done
- M0–M7 features: discovery, 1:1 chat, rooms, ephemerality, intents and icebreakers, Need Help Nearby, block, opt-in map.
- Room names work in every script and with emoji only.
- Room messages left behind by a killed app are deleted on the next start.
- The icebreaker and room membership are enforced on the receiving phone, not just in the UI.
- Block screen and docs say a block lasts until the other person restarts the app.
- Last step of the demo script matches the shared helper chat.
- Checkpoints B and F in the development guide match how the app behaves.
- 73 unit tests pass.

## Pending
- Two-phone checkpoints C–H in [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md), including the fixes above; only M1 and M2 are recorded as verified. To be done later by the project owner.
- Demo video. To be done later by the project owner.
- Release prep: version still `0.2.0-m2`, no release signing, no CI. To be done later by the project owner.
- Unit tests for `NearbyManager` and `MeshRouter`.
- Deferred: QR contacts, Event Companion.

## Next
1. Add unit tests for `MeshRouter`, then `NearbyManager`.
2. Fix whatever the two-phone checkpoints turn up.
