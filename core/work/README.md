# core:work

Holds the contract of work that runs in the background and one scheduler per platform. A work tells
when it is on and what it does. The scheduler reacts to that state: it runs the work when it turns
on, keeps it running regularly while it is on, runs it when the app goes to the background where the
platform has that notion, and stops it when it turns off. Modules contribute their works to the
graph as a set. The module has no project dependencies.
