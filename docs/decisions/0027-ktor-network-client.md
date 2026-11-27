# 0027. Ktor network client with kotlin.Result

- Status: accepted
- Date: 2026-11-19
- Feature: google-drive-sync

## Context

- Sync is the first network access of mAuth. Source: user (business spec, security and privacy).
- The project had no HTTP library, so the choice adds one to Android, iOS and desktop. Source:
  measured: 2026-11-19.
- The client returns a plain `kotlin.Result`. Source: user (decision board, HTTP client).
- The errors "no access", "Drive full" and "backup deleted" of the spec come from the answers of
  Drive, so a caller must see the status of a failed answer. Source: user (criteria 14, 16, 17).

## Decision

The network module uses the Ktor client behind a contract that has no Ktor types. Its send call
returns `kotlin.Result`, and only a 2xx status is a success.

## Invariants

- Only a 2xx status is a success. Any other status is an HTTP failure that holds the status and the
  body. Why: each caller reads the body only on success and finds all errors in one place. Source:
  user (decision board, HTTP client). Enforced by: `KtorNetworkClientTest` "success status gives the
  body", "client error gives http failure with status and body", "server error gives http failure".
- A connection failure is "no connection", a timeout is "timeout", and an answer that the client
  cannot handle is "unknown". Why: the sync shows "no connection" only when the network is the
  cause. Source: user (criteria 15, 21). Enforced by: `KtorNetworkClientTest` "connection error
  gives no connection failure", "timeout gives timeout failure", "endless redirect gives unknown
  failure", "unreadable content type of the answer gives unknown failure".
- An unexpected exception is not a failure value; it goes to the caller. Why: a bug must fail fast
  and not show as a sync error. Source: user (this decision; coding reference). Enforced by:
  `KtorNetworkClientTest` "an illegal state is not hidden".
- The text form of a request, a response or an HTTP failure holds no headers, no query and no body.
  Why: these carry the tokens, and tokens never go to logs. Source: user (business spec, security
  and privacy). Enforced by: `NetworkRequestTest` "the text form of a request holds only its method
  host and path", `NetworkResponseTest` "the text form of a response does not hold its body",
  `NetworkExceptionTest` "the text form of an http failure does not hold its body".

## Left to code

The Ktor engine per platform, the names of the failure types, the timeouts and the way tests fake
the engine.

## Alternatives

- Platform APIs (`HttpURLConnection`, `NSURLSession`) with expect/actual: two implementations to
  write and test.
- Every HTTP answer as a success with its status: each caller checks the status before it reads the
  body.

## Consequences

- Tests fake the transport once, in common code.
- The Google module maps the failures to Google failures, and the sync module maps these to the
  sync errors of the spec.
