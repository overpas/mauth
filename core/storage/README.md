# core:storage

Holds the secure storage that the platform gives for a small secret, such as a key or a token. A
caller asks for a storage under its own service name, so that two callers never share an entry. It
asks once for each name and keeps the storage. A storage that the platform does not supply gives a
failure, not an exception. On a phone an entry can be read after the first unlock of the device and
never leaves the device.

It does not know what a secret is for. The key of an entry, and what to do when the entry is missing,
belong to the caller. Only this module knows the mechanism of the platform.
