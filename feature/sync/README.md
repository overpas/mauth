# feature:sync

The screen that controls the sync of the accounts. It shows the signed-in account and the status of
the sync, and it offers to sign in again when access is lost. Turning sync off lets the user keep or
delete the backup, and a deletion asks for confirmation.

The first sync after sign-in runs from the screen; later syncs run in the background, and the screen
reads their result when it resumes. The screen does not poll.
