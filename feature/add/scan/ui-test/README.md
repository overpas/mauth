# feature:add:scan:ui-test

Holds the page object for the scanner UI: the one place that knows how to find and drive its close
button, torch button, notice and manual-entry button.

It sits in a main source set because Gradle cannot share test code across projects.
