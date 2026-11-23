# core:network

Holds the single HTTP client of the application. A request gives back a `Result`: a successful
answer succeeds, and every other outcome is a failure that tells what went wrong. It exposes no
library types and knows nothing about the services behind the requests.
