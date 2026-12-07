# Account editing: technical design

## Constraints and invariants

- A save changes only the name, the issuer and the note; the secret, the code settings and the
  counter of the stored account stay. Why: an edit must never break the codes. Source: user
  (decision board, what the user can change; criterion 4). Enforced by: the edit save handler
  test "save keeps the secret and the code settings".
- A save reads the stored account again and writes its update through the database update, which
  sets the change time. Why: a counter or a secret that changed meanwhile stays, and the next sync
  takes the change to the other devices. Source: user (criterion 15, ADR 0033). Enforced by: the
  edit save handler test "save writes the account read at the save".
- The saved state for process death holds the name, the issuer and the note, never the secret.
  Why: the secret never goes to an unencrypted file. Source: user (spec, security and privacy).
  Enforced by: the saved input type has no secret field.
- "Save changes" is enabled only when a value differs from the stored one and the name is not
  blank. Source: user (criteria 5 and 6). Enforced by: the edit input check handler tests.
- A save of an account that is no longer stored posts no result and closes the screen. Source:
  user (spec, edge cases). Enforced by: the edit save handler test "save of a removed account
  closes with no result".

## Approach

- A new edit feature is one main flow destination with the account id in its config
  ([ADR 0040](../../decisions/0040-edit-account-as-root-destination-with-id.md)).
- One edit store loads the account by id, holds the input, the stored values, the name error and
  whether the save is enabled, and saves through the database. The component keeps the input for
  process death as the add screen does (ADR 0013).
- The menu handler of the accounts feature navigates to the edit destination instead of the
  "coming soon" message. A save posts a new kind of account result; the accounts feature shows
  "Changes saved" and marks the row, as for an added account.
- The edit UI uses the design system fields, banner and bottom action bar that the add screen
  uses.

## Left to code

The names of the module, the store, the intents and the result kind; the way the account is read
by id from the existing database calls; the layout of the handlers.

## Assumptions

- The edit feature checks the name with its own blank check; the add feature keeps its validator.
- The edit screen reuses the add screen strings for labels, hints, placeholders, the name error
  and the banner.

## Decisions

- [0040. Edit account as a root destination with the account id](../../decisions/0040-edit-account-as-root-destination-with-id.md)

## Risks

- The e2e tests share the database between tests, so the edit e2e tests must find their account
  without a known position in the list.
- The test files of the "coming soon" stub cannot be deleted or renamed; they change to check that
  the edit screen opens.
