# core:lock

Holds what app lock needs below any screen: whether the lock is on, the lock state of the app, the
platform check for a device screen lock, the system prompt, and the confirmation that a feature
asks before an action that shows secret keys or removes data. The module keeps only whether the
lock is on; it never sees the fingerprint, the face or the device PIN. A target with no lock
reports an unsupported lock and a failed prompt.
