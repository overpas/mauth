# core:ui-test

Holds the base every Compose UI test extends, together with the Ultron configuration, the shared
matchers, and the entry point an end-to-end test uses to drive the installed application. Its single
Android implementation serves both the Robolectric host tests and the tests dexed onto a device.

It is a published module rather than a test fixture, because Gradle cannot share test code across
projects.

`:core:ui-test:camera` shows a chosen image to the emulator's back camera, and `:core:ui-test:gallery`
puts a chosen image into the gallery and picks it in the system photo picker.
