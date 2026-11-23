# core:ui-test

Holds the base that every Compose UI test extends, its configuration, the shared matchers, and the
entry point that an end-to-end test uses to drive the installed application. One Android
implementation serves both the host tests and the device tests.

It is a published module and not a test fixture, because Gradle cannot share test code across
projects.
