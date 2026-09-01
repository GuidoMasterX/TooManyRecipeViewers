# Task Plan: Fix Issue #95 — JEI 19.44.0.401 compatibility (NeoForge 1.21.1)

## Goal
Update TMRV for NeoForge 1.21.1 so it works with JEI 19.44.0.401 (latest for 1.21.1), keeping JEI/EMI addon compatibility and good performance.

## Key Facts
- Issue #95: JEI shows "This mod requires JEI 19.44.0.401, and TMRV 0.9.1-dev.2 is not sufficient."
- Likely JEI's strict API version gate: mods must declare/compile against the required JEI API version.
- Repo uses stonecutter multi-version setup; versions/ dir; jei-api/ dir (likely vendored JEI API stub?).

## Phases

### Phase 1: Research — Status: complete
- Understand repo structure, current JEI version pinned, integration code.
- Research JEI 19.44.0.401 changes (API version enforcement, plugin API changes).

### Phase 2: Plan implementation — Status: complete
- Decide: bump JEI dep, adapt code to new API, keep EMI compat.

### Phase 3: Implement — Status: complete
### Phase 4: Build/verify — Status: complete
### Phase 5: Summarize — Status: complete

## Next Step
All phases complete. See progress.md.

## Errors Encountered
| Error | Attempt | Resolution |
|-------|---------|------------|
| (none yet) | | |
