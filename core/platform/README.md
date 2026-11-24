# core:platform

Holds what the app must ask the running target about: which platform it is on, and the services
that only that target can supply. Each target contributes its own graph, so a caller reaches these
through injection and not through a target check.

Behaviour that is the same on every target does not belong here — it belongs in whichever module
owns the concept.
