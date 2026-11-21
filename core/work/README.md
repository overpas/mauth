# core:work

Holds the contract of work that runs in the background and one scheduler per platform. A work tells
whether it is enabled and what it does. The owner of the state of a work schedules the work
periodically when it becomes enabled and cancels it when it stops being enabled. The app shell
starts the scheduler with the app lifecycle, in a coroutine scope that each platform entry point
owns. At start the scheduler schedules or cancels each work from whether it is enabled; at each stop
of that lifecycle it runs the enabled works once where the platform has background events. The
scheduler does not run a work when it is scheduled. Modules contribute their works to the graph as a
set. The module depends only on the architecture module, for the dispatcher qualifiers.
