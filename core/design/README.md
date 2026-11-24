# core:design

Holds the design system: the standalone Flatbird theme (colors in a light and a dark variant, type
scale, shapes, motion tokens), the spacing and size values, the Flatbird icons as vector drawables,
and the components that more than one feature needs. A component takes its text as parameters and
its test tag through its modifier, so the feature that places it owns the tag and the words.

It also holds two input controls that still use Material: a text field that shows a validation
error beneath itself, and a dropdown that offers the entries of an enum.

A control only one feature will ever show belongs in that feature.

It also holds the floating action menu, the general sheet, the strip with a message, and the live scanner
view with its window, corner marks and hint.
