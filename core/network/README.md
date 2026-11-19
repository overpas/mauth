# core:network

Holds the one HTTP client of the application. It sends a request and gives back a `Result`: a 2xx
answer succeeds, and every other outcome is a failure that tells a missing connection, a timeout or
the HTTP status and body. It exposes no library types and knows nothing about the services behind
the requests.
