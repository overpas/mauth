# core:google

Holds all communication with Google: the sign-in of each platform, the store of the signed-in
account, and access to the hidden application data folder in Google Drive. Every failure maps to an
outcome that a caller can act on, so no Google or HTTP detail goes out of the module.

The platforms share the sign-in flow where they can; only what a platform must supply is different
per platform. A token that must be kept stays in the secure storage of the platform. The client ids
come from the local machine configuration, and an empty id makes sign-in fail as no access.
