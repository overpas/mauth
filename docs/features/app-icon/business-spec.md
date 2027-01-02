# App icon

## Goal

People recognize mAuth by its own icon on Android, iOS, macOS, Windows and Linux. Before this
feature the app shows a stock icon or no icon.

## Users and flows

- Find the app: the user looks at the home screen, the app list, the Dock, the Start menu or the
  taskbar, sees the mAuth icon and opens the app.
- Use a themed home screen: the user turns on themed icons on Android, or dark or tinted icons on
  iOS. The mAuth icon changes with the other icons.
- Publish the app: the owner uploads the icon image from the repository to the store listing.

## Acceptance criteria

1. Every platform shows the same drawing: three dots in a row inside a rounded square countdown
   ring. The ring has a strong part for the time that is left and a faint part for the time that
   has passed. The faint part starts at the top center and goes clockwise.
2. The standard icon has a paper background, an ember ring and ink dots, in the light colors of the
   app theme.
3. Android shows the icon on every Android version that the app supports. No part of the ring or
   the dots is cut off when the phone shows icons as circles, squares or other shapes.
4. With themed icons on, Android shows the drawing in the colors of the phone, and the ring and the
   dots stay visible.
5. iOS shows the standard icon in light mode. In dark mode it shows the drawing in the dark colors
   of the app theme on a dark background. In tinted mode it shows the drawing in the tint of the
   phone.
6. The installed app shows the icon on macOS, Windows and Linux.
7. The window of the running desktop app shows the icon where the system shows window icons, such as
   the Windows taskbar, also when the app starts from the source code.
8. The three dots and the ring can be told apart at 32 px. At 16 px the ring can be recognized.
9. The repository holds a square 512 px image of the standard icon for Google Play, with no rounded
   corners and no transparency. The iOS icon is the image for the App Store.
10. No stock Android, Kotlin or Compose icon is left in the apps.

## Scope

- In: the icon of the Android, iOS and desktop apps, its themed, dark and tinted forms, and the
  store icon image.
- Out: the store listings with their texts, screenshots and banner, the app name under the icon, a
  splash screen, the icon inside the screens of the app, and a choice of icons for the user.

## Edge cases and errors

- Old Android versions without shaped icons show a ready-made round or square icon.
- A phone without themed, dark or tinted icons shows the standard icon.
- After an update, some systems show the old icon for some time. This is the behavior of the system.

## Security and privacy

- None. The icon shows no user data.

## Assumptions

- The icon departs from the Flatbird guideline that puts the bird in the app icon, because the user
  picked the countdown.
- Linux shows the icon through the installed package. A desktop environment can choose not to show
  window icons.

## Platforms

Android, iOS, and desktop on macOS, Windows and Linux.

## Design

Decision board: https://claude.ai/artifact/6qh2R1aSmYeH9AP1M4c2oT

- Standard: paper background, ember ring, ink dots.
- iOS dark: night background, light orange ring, light dots.
- iOS tinted: dark background, one light color that the phone tints.
- Android themed: one shape that the phone colors, with the passed part of the ring fainter.
- Small desktop sizes: the same drawing. It may be simpler so that it stays clear.
