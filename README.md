# UberCommon

Code shared by the services. Clone it next to them: each service's `settings.gradle` includes `../UberCommon`,
so nothing has to be published.

- `contracts`: request, response and event records. No JPA entities and no logic.
- `web-support`: one error format (`ProblemDetail`) and `ServiceClients` for calling other services
  through Eureka with timeouts, retries and a circuit breaker.
