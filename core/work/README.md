# core:work

Holds the contract of work that runs in the background and one scheduler per platform. A work tells
when it is on and what it does. The scheduler reads that state at app start and when the app goes
to the background: while the work is on it keeps it running regularly and runs it at those events
where the platform has them; when it is off it stops it. The scheduler does not run a work when it
turns on. Modules contribute their works to the graph as a set. The module has no project
dependencies.
