# 0018. Protobuf library for Google transfer codes

- Status: accepted
- Date: 2026-10-25
- Feature: import-accounts-from-external-apps

## Context

A Google Authenticator transfer code carries a protobuf `MigrationPayload` in Base64. The project
has kotlinx-serialization JSON but no protobuf decoder.

## Decision

`:core:otp` uses `org.jetbrains.kotlinx:kotlinx-serialization-protobuf` at the version of the JSON
artifact, with internal `@Serializable` classes and `@ProtoNumber` fields.

## Alternatives

- A hand-written varint and length-field reader: no new library, but own parsing code of
  untrusted input.

## Consequences

- `:core:otp` applies the serialization plugin.
- The API is experimental and needs an opt-in.
