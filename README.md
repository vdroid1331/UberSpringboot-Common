# UberCommon

Code shared by the services. Clone it next to them: each service's `settings.gradle` includes `../UberCommon`,
so nothing has to be published.

- `contracts`: request, response and event records, and the names and cookies of the three web apps (`App`).
  No JPA entities and no logic.
- `web-support`, which every service except the gateway and Eureka uses:
  - Security: every request needs a token, checked with auth's public keys. A service opens a path only by
    declaring a `PublicPaths` bean. Roles become `ROLE_X`, permissions keep their name (`ride:view`).
  - `Caller`: who is calling, from the token.
  - `ServiceClients`: calls other services through Eureka with a service token, timeouts, retries and a circuit breaker.
  - One error format (`ProblemDetail`).

Services need `SERVICE_SECRET` (shared by all) and `AUTH_URL` (default `http://localhost:7475`).

Changes here affect every service, so merge this repo before the services that need the change.
