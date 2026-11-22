# feature:sync

The screen that turns Google Drive sync on and off. It shows the signed-in account, when the last
sync was and why a sync failed, and it offers to sign in again when access is lost. Turning the
switch off opens a sheet that keeps or deletes the backup in Google Drive, and deleting asks a
second time. After the sign-in the feature runs the first sync and shows its result; later syncs run
in the background, and the screen reads their result when it resumes. The time of the last sync is
read with the state; the screen does not poll to refresh it.
