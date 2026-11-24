# core:arch

Holds the primitives that every feature builds its unidirectional data flow on, the glue between
these primitives and the Decompose components, and the coroutine dispatchers that it supplies
through the graph. A state change goes to the main thread, as MviKotlin requires.

It knows nothing about a particular feature, and nothing about a platform: anything that names a
screen, a store's state, or a target belongs in the feature or in a platform module, not here.
