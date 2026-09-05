# Data Model: Definition conversion

## Source definition

An agent has a safe name, description, body, model metadata, and effort; a skill has a safe name, description, body, optional compatibility and metadata, optional invocation defaults, and resources. Names are unique within each target namespace and use lowercase letters, digits, and internal hyphens; reject empty names, path separators, dot segments, missing identity fields, and wrong field types.

Agent fields are `name`, `description`, `model`, `effort`, and the exact current reviewer `tools` exception; other fields fail. Skill fields are `name`, `description`, `compatibility`, `metadata`, `argument-hint`, `user-invocable`, and `disable-model-invocation`; changed invocation defaults and unknown fields fail instead of losing behavior.

## Output file

Each output has one repository-relative destination, rendered bytes, and a created, updated, or unchanged status. Destination uniqueness, containment, non-symlink ancestry, and required file/directory types are validated before mutation.

Agent destinations are `.codex/agents/<name>.toml`; skill destinations are `.agents/skills/<name>/` with `SKILL.md` and the source resource layout. Text resources receive reference conversion when safely recognized as text, while binary bytes remain intact.

## Conversion state

The run advances through discovered, validated, rendered, classified, and written states; dry run ends after classification. Invalid metadata or paths stop before writes with a file-specific error and nonzero status.

Each changed file replacement is atomic, but a later operating-system failure can leave earlier files converted. Identical and unrelated files never enter the write state, and stale outputs are retained.
