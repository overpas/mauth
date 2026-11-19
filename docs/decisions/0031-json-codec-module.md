# 0031. JSON copy format and a serialization module

- Status: accepted
- Date: 2026-11-19
- Feature: google-drive-sync

## Context

The copy in Drive outlives app versions, and criterion 18 reads its version. Modules must not create
their own `Json` instances.

## Decision

The copy is one JSON file, `mauth-sync.json`, in the Drive app data folder, with a `formatVersion`,
the accounts and the removals. `:core:serialization` exposes `JsonCodec` with `encode(serializer,
value): String` and `decode(deserializer, text): Result<T>`, plus `inline reified` extensions without
a serializer. It binds one implementation over a single `Json` with `ignoreUnknownKeys` in the app
graph. Existing `Json` instances outside this feature stay.

## Alternatives

- Protobuf: smaller, but not readable and field numbers kept by hand.
- One `Json` instance in the graph: callers use kotlinx directly and wrap its exceptions.

## Consequences

- One module sets the JSON rules and maps decode errors to `Result`.
