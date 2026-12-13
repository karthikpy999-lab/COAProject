# Assumptions and Constraints

## Assumptions (to confirm)
- **A1:** The supplied `COA_PBL.pdf` is the authoritative synopsis; Phase 0 docs must be reconciled against it (PDF not machine-readable here due to cloud-sync lock).
- **A2:** "Three client laptops" means three physical client machines; concurrency/load may also be simulated logically. This is distinct from simulated CPU cores.
- **A3:** Railway data (trains, seats, fares) will be synthetic/sample data for simulation only.
- **A4:** MySQL is used only if persistence is required; in-memory operation is acceptable for core simulation unless the synopsis mandates DB.
- **A5:** Backend exposes REST over HTTP on LAN; HTTPS/TLS is a deployment hardening item (documented, not assumed in dev).
- **A6:** CircuitVerse/CPUlator artifacts will be created as separate demo files/links; Tinkercad optional.
- **A7:** Windows laptops have Node.js/npm available when frontend implementation begins (to be verified at that phase).

## Constraints
- **C1:** Phase 0 = no backend implementation, no Ubuntu changes, no software install, no external connections, no fake working backend functionality.
- **C2:** Do not overwrite/delete existing files; inspected workspace first (`RAILCORE-COA-PROJECT` did not exist).
- **C3:** Client frontend and server dashboard must be separate apps with distinct visual identities.
- **C4:** All railway operations must be labeled simulated.
- **C5:** Do not confuse physical client laptops with simulated processor cores.
- **C6:** Do not invent actual simulation outputs.
- **C7:** Technology stack is planned, not claimed installed/configured.

## Open decisions (need confirmation)
- Exact PDF requirements not yet text-extracted in-session — reconcile on review.
- Whether MySQL persistence is mandatory per synopsis.
- Final port numbers / LAN IP scheme for Ubuntu server.
- Authentication model (if any) for dashboard vs client.
- Whether "seat availability/PNR" uses seeded dataset or purely generated records.
- Expected demo depth for CircuitVerse/CPUlator (screenshots vs live circuits). 

## Risk notes
- Cloud-synced PDF could not be read programmatically; manual review required.
- Scope is large (13 modules) — roadmap phases prioritize core hierarchy first.
- Mixing real hardware metrics with simulated COA metrics would invalidate results; UI must label clearly.
