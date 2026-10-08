# 0013. Accounts feature splits its logic into three stores

- Status: accepted
- Date: 2026-10-08
- Feature: accounts-screen

## Context

One store of the accounts feature held three unrelated concerns: the account list, the account menu
with the remove confirmation, and the short message after an action. The architecture gives a
component one store per independent responsibility. The store and the UI state also named the
message after the widget that shows it, a toast.

## Decision

The component owns three stores: a list store (accounts, first load, copy, add), a menu store (menu
and remove confirmation) and a notification store (current notification and its lifetime). The menu
and the remove confirmation share one store, because opening the confirmation closes the menu in one
step. A store that has a message to show publishes a `Notify` label, and the component forwards it
as an intent to the notification store. The presentation layer calls the message a notification;
only the UI layer names the widget.

## Alternatives

- One store: keeps unrelated state and handlers together.
- A shared flow injected into the handlers of several stores: hides the link between the stores.
- The UI owns the notification lifetime: the timer is feature logic and stays testable in a store.

## Consequences

- Each store has its own package (`list`, `menu`, `notification`) with its handler maps, executor
  factory, store factory, handlers and the types that only it uses.
- The component combines three store states into one UI state and wires the labels of two stores.
