# core:work

Holds the contract of work that runs in the background and one scheduler per platform. A work tells
when it is on and what it does. The app shell starts the scheduler with the app lifecycle, in a
coroutine scope the shell owns. The scheduler reads whether each work is on at start and at each
stop of that lifecycle: while a work is on it keeps it running regularly and runs it at those
events where the platform has them; when it is off it stops it. The scheduler does not run a work
when it turns on. Modules contribute their works to the graph as a set. The module has no project
dependencies.
