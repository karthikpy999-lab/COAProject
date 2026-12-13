# Development Notes

## 2026-12-07 — Phase 0 foundation
- Workspace inspected (`C:\Users\HP`). `RAILCORE-COA-PROJECT` did not exist; no existing project files overwritten.
- Found `COA_PBL.pdf` at `C:\Users\HP\CrossDevice\OnePlus Nord CE 3 Lite 5G (1)\storage\Android\media\com.whatsapp\WhatsApp\Media\WhatsApp Documents\COA_PBL.pdf` (151425 bytes, 2026-11-12). Also present: `COA_PBL_Synopsis.pdf` (duplicate name candidate) in same folder.
- Could not extract PDF text: file is cloud-synced/locked (Python pypdf OSError; PowerShell copy failed with "reserved for a connected cloud sync provider"). **Action needed:** manually confirm PDF contents match the brief and note any extra mandatory requirement.
- Created full Phase 0 folder structure and documentation set per brief.
- No backend/frontend code scaffolded; no packages installed; no Ubuntu/server actions.

## Conventions to carry forward
- Keep client and dashboard as separate apps.
- Label all rail operations and COA outputs as simulated.
- Keep real hardware metrics separate from simulated COA metrics.
- Do not add fake working functionality.
- Use clear, beginner-friendly Markdown.
- Record changes in `CHANGELOG.md` and tasks in `TASK_TRACKER.md`.

## Next review checklist
- Confirm PDF requirements fully covered.
- Confirm UI direction (client Nothing+Apple refinement; dashboard dark control centre).
- Confirm API draft fields/naming.
- Decide MySQL necessity.
- Approve moving to Phase 1 (client scaffold).
