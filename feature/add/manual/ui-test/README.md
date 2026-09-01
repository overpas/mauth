# feature:add:manual:ui-test

Holds the page object for the manual-entry UI: the one place that knows how to find and drive its
fields, its additional properties and its save control.

It sits in a main source set because two test source sets consume it — the feature's own UI tests
and the Android end-to-end tests — and Gradle cannot share test code across projects.
