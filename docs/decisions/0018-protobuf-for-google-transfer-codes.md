# 0018. Protobuf library for Google transfer codes

- Status: accepted
- Date: 2026-10-25
- Feature: import-accounts-from-external-apps

## Context

- A Google Authenticator transfer code carries a protobuf MigrationPayload in Base64. Source:
  external: Google Authenticator export.
- The camera reads any QR code, so the parser gets untrusted input. Source: user (criterion 11).
- The project uses kotlinx-serialization for JSON and has no protobuf decoder. Source: measured:
  2026-10-25.

## Decision

The OTP core module decodes the payload with kotlinx-serialization-protobuf, through internal
serializable classes with proto numbers.

## Invariants

- The protobuf artifact uses the version of the JSON artifact. Why: the serialization runtime
  artifacts release together, and each one depends on the core of its own version. Source: user
  (this decision), external: kotlinx.serialization. Enforced by: none.
- Input that does not decode is "not a transfer code" and does not fail the app. Why: the input is
  untrusted. Source: user (criterion 11). Enforced by: `GoogleMigrationParserTest` "bad base64 is
  not a transfer code", "otpauth uri is not a transfer code".

The field numbers of the format are invariants of the technical design of the feature.

## Left to code

The names of the protobuf classes and the mapping from them to accounts.

## Alternatives

- A hand-written varint and length-field reader: no new library, but own parsing code of untrusted
  input.

## Consequences

- The OTP core module applies the serialization plugin.
- The protobuf API is experimental and needs an opt-in.
