# core:work

Holds the contract of background work and a scheduler for each platform. A work tells whether it is
enabled and what it does. The owner of the state of a work schedules the work when it becomes
enabled and cancels it when it stops being enabled. Modules contribute their works to the graph as a
set.

The scheduler follows the app lifecycle, in a coroutine scope that the platform entry point owns. At
start it schedules or cancels each work from whether it is enabled. Where the platform has
background events, it runs the enabled works when the lifecycle stops. Scheduling a work does not
run it.
