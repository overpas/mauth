# core:strings

Holds every user-visible string in the application, as Compose resources grouped by the feature that
shows them. It holds no Kotlin of its own.

Every module that displays text depends on it. Test tags and non-textual glyphs used as icons are
not user-visible strings and are not kept here.
