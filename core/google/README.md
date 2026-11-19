# core:google

Holds everything that talks to Google: the sign-in of each platform, the store of the signed-in
account, and a client for the hidden application data folder of Google Drive. Sign-in gives an
account and an access token. The Drive client finds, reads, writes and deletes one file and tells its
version. Every failure is mapped to one of four outcomes: no connection, no access, storage full and
not found. The client ids come from the local machine configuration, and an empty id makes sign-in
fail as no access.
