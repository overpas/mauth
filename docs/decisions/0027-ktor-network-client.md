# 0027. Ktor network client with kotlin.Result

- Status: accepted
- Date: 2026-11-19
- Feature: google-drive-sync

## Context

Sync is the first network access of mAuth. No HTTP library is in the project.

## Decision

`:core:network` uses the Ktor client: OkHttp engine on Android, Darwin on iOS, Java on desktop. Its
interface has no Ktor types. `send` returns `kotlin.Result`: only a 2xx status succeeds; the failure
holds `NetworkException.NoConnection`, `NetworkException.Timeout`, `NetworkException.Http(status,
body)` or `NetworkException.Unknown` for an answer that the client cannot handle. An unexpected
exception is not a failure value.

## Alternatives

- Platform APIs (`HttpURLConnection`, `NSURLSession`) with expect/actual: two implementations to
  write and test.
- Every HTTP answer as a success with its status: each caller checks the status before it reads the
  body.

## Consequences

- Tests use Ktor's `MockEngine` once, in common code.
- `:core:google` maps the failures to Google failures, and `:core:sync` maps these to the sync errors
  of the spec.
- The text form of a request or a response holds no headers, no query and no body, so it shows no
  token.
