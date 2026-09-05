# Research: Synchronize Codex definitions

## Mapping

Decision: reuse the existing safe PyYAML loader with duplicate-key rejection and store the exact accepted model/effort pairs as nested YAML. This avoids a custom parser or hardcoded branches; model IDs were already checked in the local Codex catalog as recorded in the spec, and no further unknown remains.

## Deletion safety

Decision: extend the current render-before-write sequence to include destination inventory and validated deletion targets. A manifest would preserve Codex-only definitions against the accepted mirror policy; absent roots must be distinguished from existing empty roots, while source directories without `SKILL.md` correctly represent removed skills.

## Existing gaps

Decision: repair line-delimited frontmatter parsing, missing-root detection, dangling destination links, source resource links, and ancestor file conflicts as part of preflight. CodeGraph's current converter source shows that `exists()` hides dangling links and directory creation can fail after earlier writes; these gaps directly undermine safe deletion.

## Verification layer

Decision: use the existing isolated filesystem and subprocess CLI suite to prove observable synchronization, with tomli parsing actual outputs and explicit timestamp sentinels. Private helper tests would not catch inventory, working-directory, or preflight ordering faults; new dependencies, mock filesystem layers, and sleep-based checks are unnecessary.
