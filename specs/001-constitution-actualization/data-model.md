# Phase 1 Data Model: Constitution Actualization

This feature adds one type, changes one field on an existing hierarchy, and changes the return type
of one mapping. Nothing else in the data model moves, and the stored schema is untouched.

## Secret (new, `core:otp`)

The material an OTP is derived from. It exists so that the rule "two secrets are equal when their
bytes are equal" has one home instead of two, and so that a secret cannot be printed by accident.

| Member | Purpose |
|---|---|
| construction from `ByteArray` | Takes a defensive copy, so a caller mutating its array cannot change a stored secret |
| byte access | Returns a defensive copy, so a caller cannot reach in and mutate the secret |
| `equals` / `hashCode` | Compare and hash by content, not identity |
| `toString` | Names the type and prints no bytes |

**Validation**: none beyond the type. A secret is whatever `Base32` decoding produced;
`SecretValidator` already rejects a string that does not decode, and that check stays where it is,
in `feature:add:manual`, because it is about user input rather than about the secret itself.

**Visibility**: public. `core:db` constructs one from a stored blob and reads its bytes back to
persist it, so both operations cross a module boundary.

**As built**: `Secret` is an ordinary class, not a `@JvmInline value class` — a value class
delegates equality to the wrapped value, which for a `ByteArray` is identity, the very defect
being fixed. Byte access is the function `bytes()` rather than a property, because it allocates a
copy on every call. Introducing it also removed a third copy of the same hand-written equality,
in `TotpGeneratorTest`'s own test-data class.

## OtpConfig (changed, `core:otp`)

```
OtpConfig (sealed)
├── hashingAlgorithm : HashingAlgorithm
├── digits           : Int
└── secret           : Secret          ← was `key : ByteArray`
    ├── HotpConfig — counter : Long
    └── TotpConfig — period  : Duration
```

`HotpConfig` and `TotpConfig` keep their `data class` declarations and **lose** their hand-written
`equals` and `hashCode`. With `Secret` comparing by content, the generated implementations are
correct, which removes about forty lines that had to be kept in step by hand.

**Relationships**: `OtpInfo` holds one `OtpConfig` and is unchanged. `HotpGenerator` and
`TotpGenerator` read the secret's bytes to compute an HMAC; they live in `core:otp` alongside
`Secret`.

**Field rename**: `key` becomes `secret`. The stored column, `SecretValidator` and `SecretError`
already call this concept a secret, so `key` was a second word for one concept.

## The stored-entry read path (changed, `core:db`)

The SQLite schema does not change. What changes is what the mapper promises.

| Direction | Before | After |
|---|---|---|
| `OtpEntry` → `OtpInfo` | Returns `OtpInfo`; throws on an unrecognised `otpType` or `hashingAlgorithm` | Returns `OtpInfo?`; yields `null` on an unrecognised value |
| `OtpInfo` → `OtpEntry` | Returns `OtpEntry` | Unchanged |

**State transition on read**: a stored row is either *readable*, and becomes an `OtpInfo`, or
*unreadable*, and is dropped from the list. There is no third state and no repair path — an
unreadable row stays in the table untouched, so a later version that understands it will read it.

`SqliteOtpDb.all()` and `SqliteOtpDb.getAll()` change from `map` to `mapNotNull`. Every caller
above them keeps receiving `List<OtpInfo>`, so nothing downstream changes.

**Validation rules**, from FR-002: every value read from storage is untrusted. The two enum-valued
columns are the only ones that can fail to parse; `digits`, `counter`, `period` and `usageCount` are
integers the schema already constrains, and the text columns are nullable strings with no
enumerated domain.

## CounterError (changed, `feature:add:manual`)

```
CounterError (sealed)
├── Empty
└── OutOfRange(min : Long, max : Long)   ← was a data object
```

The error now carries the range it was raised against, so the message that mentions the range takes
it from the error rather than reading the validator's constants. `CounterValidator` keeps the bounds
privately and is their one owner.

## Not changed

- The `OtpEntry` table: no column added, removed, or retyped, so no migration is needed and existing
  installations read their data exactly as before.
- `OtpInfo`, `HashingAlgorithm`, `OtpType`, `NameError`, `SecretError`, `CounterInput`.
- Each feature's store state and the separate UI state it is mapped into. The architecture requires
  the UI never to see a store state, and the mapping already has one home — recorded as a deliberate
  non-change in the spec's Assumptions.
