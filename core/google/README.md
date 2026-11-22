# core:google

Holds everything that talks to Google: the sign-in of each platform, the store of the signed-in
account, and access to the hidden application data folder through the Google Drive API. Sign-in gives an
account and an access token. The Drive API finds, reads, writes and deletes one file and tells its
version. Every failure is mapped to one of four outcomes: no connection, no access, storage full and
not found.

Android signs in with the platform authorization service and keeps no tokens. iOS and desktop share
one browser sign-in with a proof key and token refresh in a source set of their own. Only the
browser, the secure storage of the refresh token and the client id are different per platform. The
client ids come from the local machine configuration, and an empty id makes sign-in fail as no
access.
