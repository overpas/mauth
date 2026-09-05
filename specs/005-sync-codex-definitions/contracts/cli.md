# CLI contract: Synchronize Codex definitions

## Invocation

`uv run --with pyyaml python scripts/convert-claude.py [--dry-run]` resolves the project and mapping relative to the script, regardless of the working directory. `--help` remains available without requiring valid conversion inputs; no new flag, config registration, or state manifest is added.

## Mapping file

```yaml
opus:
  high:
    model: gpt-6-astra
    model_reasoning_effort: high
  medium:
    model: gpt-6-astra
    model_reasoning_effort: medium
sonnet:
  medium:
    model: gpt-5.6-luna
    model_reasoning_effort: medium
```

The mapping may be edited without a script change; all levels must have the shape described in [data-model.md](../data-model.md). Invalid configuration and unmapped source pairs return nonzero with the affected mapping/source path before output changes.

## Synchronization boundary

Delete immediate agent TOML files absent from the desired agent paths and immediate skill directories containing `SKILL.md` absent from desired skill identities. Remove the entire stale skill tree; leave unrelated files and extra resources inside retained skills unchanged, and treat removal of only a source `SKILL.md` as removal of that skill.

## Reporting and failure

Successful and dry runs report `created`, `updated`, `unchanged`, and `deleted` with project-relative paths, plus existing `unsupported` warnings. Updates precede deletions and each group is path-sorted; dry-run changes no filesystem state, validation errors precede all mutation, and later filesystem errors return nonzero without rollback guarantees.
