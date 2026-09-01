# feature:MAIN-MENUi-test

Holds the page object for the main-menu UI: the one place that knows how to find and drive its nodes.

It sits in a main source set because two test source sets consume it — the feature's own UI tests
and the Android end-to-end tests — and Gradle cannot share test code across projects.
