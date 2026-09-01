# feature:otpags

Holds the test tags the otp UI applies to its nodes, in the same package as that UI.

It is a module of its own so both the UI and the tests can name the same tags, including the iOS
end-to-end tests, which reach them through the exported framework.
