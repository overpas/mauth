# Accounts search

## Goal

With many accounts, the user scrolls to find the right code. Search lets the user type a part of
the site or account name and see only the matching accounts. The accounts screen also gets the
"direction A" look: a large title that collapses into a bar while the list scrolls, and a floating
"Add account" button in place of the bottom bar, so more rows fit on the screen.

## Users and flows

- See accounts: the user opens the app. The screen shows the large title "Accounts", a search field
  "Search accounts", the hint "Tap an account to copy its code. Hold it for more." and the list.
  A wide "Add account" button with a plus icon floats in the bottom-right corner.
- Scroll: the user scrolls the list down. The "Add account" button shrinks to a round plus button at
  once. When the large title has scrolled away, a solid bar with a small "Accounts" title and a search
  icon shows at the top. Back at the very top of the list, the button is wide again and the bar
  goes.
- Search: the user types in the search field. The list shows only the accounts whose site or account
  name contains the text, at once, with each letter. The hint changes to the count, for example
  "3 accounts". The "Add account" button hides while there is a search text.
- Search from the bar: in the scrolled state, the user taps the search icon in the bar. The list
  scrolls back to the top and the search field gets the focus, with the keyboard open.
- Clear: the user taps the clear icon at the end of the field, or "Clear search" in the no-match
  state. The field empties and all accounts show again.
- No match: nothing contains the text. The screen shows a dashed frame with a search icon,
  "No accounts match “<text>”", "Search looks at the site and the account name." and the
  "Clear search" button.
- Use a found account: tap to copy, hold for the menu, next code, edit, and remove work on a found
  account the same as on the full list.
- No accounts: the screen shows the title, the "No accounts yet" empty state and the wide
  "Add account" button. There is no search field.

## Acceptance criteria

1. With at least one account, the search field "Search accounts" shows under the title "Accounts".
2. Typing a text shows only the accounts whose site or account name contains it, without regard to
   letter case and to spaces at the start and the end of the text.
3. While searching, the line under the field shows the number of found accounts: "1 account" or
   "<n> accounts".
4. The clear icon shows at the end of the field only while the field holds text. A tap on it empties
   the field and shows all accounts.
5. With no found account, the screen shows "No accounts match “<text>”", "Search looks at the site
   and the account name." and "Clear search". "Clear search" empties the field and shows all
   accounts.
6. With no accounts at all, the screen shows "No accounts yet", the "Add account" button and no
   search field.
7. The "Add account" button shows its label only while the list is at its very top. Any scroll down
   changes it to the round plus button with an animation, and the return to the top changes it back.
8. The "Add account" button is not shown while the search text, without spaces at the ends, is not
   empty.
9. When the large title has scrolled out of view, a bar with the title "Accounts" and a search icon
   shows at the top. A tap on the search icon scrolls the list to the top and puts the focus in the
   search field.
10. A tap on a found account copies its code. Holding it opens its menu, and the menu actions work
    on that account.
11. Removing the last found account shows the no-match state.
12. The search text stays when the user goes to the add screen and back, and when the device
    rotates. A new app start shows an empty field.
13. The last account row is not covered by the "Add account" button when the list is scrolled to its
    end.
14. The system back action works as before: it does not clear the search.
15. With "reduce motion" on, the button and the bar change without movement.
16. The screen follows the light or dark appearance of the system.

## Scope

- In: the search field with its clear icon, live filtering by site and account name, the found
  count, the no-match state, the collapsing title with the bar and its search icon, the floating
  "Add account" button (wide at the top, round when scrolled, hidden while searching), and the
  three new Flatbird components that make them: the search field, the collapsing header and the
  floating action button.
- Out: search by code or by other account data, search history or suggestions, saving the search
  text across app starts, a search keyboard shortcut on desktop, a change to the system back action,
  sorting or grouping, and the redesign of the add screen.

## Edge cases and errors

- A text of spaces only shows all accounts with the normal hint, and the clear icon shows.
- An account without an issuer is found by its name.
- An account added, removed or changed while a search text is in the field shows or hides at once
  by the same rule.
- Codes and countdowns of found accounts keep updating while searching.
- A long search text is cut in the no-match title on one line with an ellipsis.
- The search text does not change the order of the accounts.
- The "Search" key of the keyboard closes the keyboard and keeps the text.

## Security and privacy

- The search text stays in memory only, on the device. It is not saved and is not logged.
- Search reads the site and account names only, never the secret key or the code.

## Platforms

Android, iOS and desktop.

## Design

- Screens: https://claude.ai/artifact/T4KJBPXVJNECwezqTqSse4 (mAuth, row "Accounts list, direction
  A with search": "A+ · Collapsing title with search, at rest", "A+ · Scrolled", "A+ · Searching
  “f”"). Copies: `flatbird/screens/AltSearch*.dc.html` in this folder.
- Design system: https://claude.ai/artifact/Bx3gUPnKJLnVycCLZtr5o2 (Flatbird: SearchField,
  CollapsingTitleScaffold, FloatingActionButton, the `size-fab` token and the "Long lists" layout pattern).
  Copies: `flatbird/guidelines/` and `flatbird/tokens.json` in this folder.

- At rest: no top bar. Large title "Accounts" (title-1), 12 px below it the search field (40 px,
  raised fill, hairline border that turns ink on focus, 8 px corners, search icon, placeholder
  "Search accounts"), 12 px below it the hint (body-small, secondary), 16 px below it the card of
  account rows as now. The wide "Add account" button floats 16 px from the right and 32 px above the
  bottom safe area: 56 px ink pill, 20 px plus icon, label, float shadow.
- Scrolled: the round 56 px plus button with a 24 px icon. After about 60 px of scroll, a solid bar
  fades in at the top: surface fill, hairline at its foot, "Accounts" in title-3 at the center, a
  40 px round search icon button at the end.
- Searching: the clear icon (32 px round icon button) at the end of the field, the hint is the
  count, only the found rows in the card, no "Add account" button.
- No match: a dashed frame with a 32 px search icon, the title "No accounts match “<text>”"
  (title-3), the line "Search looks at the site and the account name." (body-small, secondary) and
  the outlined "Clear search" button.
- No accounts: the title, the current "No accounts yet" empty state and the wide "Add account"
  button.
- Dark: the same screens in the Flatbird "Night" colors.
