# core:design

Holds the input controls more than one feature needs: a text field that shows a validation error
beneath itself, and a dropdown that offers the entries of an enum. Each takes its test tag as a
parameter, so the feature that places it owns the tag.

It is called by `feature:add:manual`. A control only one feature will ever show belongs in that
feature.
