# 0006. Opt-in step screenshots

- Status: accepted
- Date: 2026-10-06
- Feature: demo-step-screenshots

## Context

Feature demos use a screenshot at the end of each E2E step as stills. A screenshot taken as soon
as the step action returns often shows the previous screen. On Android the Compose test clock
draws a new frame only when the test synchronizes, and neither Compose idling nor XCUITest
quiescence waits for window, keyboard and screen transition animations. Waiting fixes this, but
adds ~0.4 s on Android and ~0.3 s on iOS to every step.

## Decision

The step helpers on both platforms take no screenshot by default. When the flag is set, they wait
until two screenshots ~100 ms apart are equal (at most 3 s) and attach the last one; on Android
the step is a `ComposeUiTest` extension and calls `waitForIdle()` first. Android reads
the instrumentation argument `stepScreenshots=true`; iOS reads `STEP_SCREENSHOTS=1`, which
`xcodebuild` passes from `TEST_RUNNER_STEP_SCREENSHOTS`. Only the demo capture script sets the
flag.

## Alternatives

- Screenshots and the wait in every run: slower regular E2E runs for stills only the demo uses.
- Ultron `ScreenshotAttachListener` with `OPERATION_SUCCESS`: the same no-wait timing, one
  screenshot per operation named after the operation, and no iOS equivalent.
- Disabled device animations (`testOptions.animationsDisabled`): Android only, and the demo videos
  lose their transitions.

## Consequences

Allure reports of regular E2E runs have no per-step screenshots; Ultron still attaches screenshots
on failure. A screen that never stops changing costs the full timeout on every step of a capture. The still
wait cannot see work on background dispatchers, so each action step also asserts its visible result.
