# UberCommon

Code shared by the services. Clone it next to them: each service's `settings.gradle` includes `../UberCommon`,
so nothing has to be published.

- `contracts`: request, response and event records, and the names and cookies of the three web apps (`App`).
  No JPA entities. The only logic is `BookingStatus.canBecome`, the rules for which ride status can follow which,
  and `CurrencyCode`, how each currency is rounded and where its day begins.
- `web-support`, which every service except the gateway and Eureka uses:
  - Security: every request needs a token, checked with auth's public keys. A service opens a path only by
    declaring a `PublicPaths` bean. Roles become `ROLE_X`, permissions keep their name (`ride:view`).
  - `Caller`: who is calling, from the token.
  - `ServiceClients`: calls other services through Eureka with a service token, timeouts, retries and a circuit breaker.
  - One error format (`ProblemDetail`), in English, Hindi or Arabic by `Accept-Language`. The English text in the code is the key:
    each service adds `errors_hi.properties` and `errors_ar.properties`, and a missing text is shown in English.
  - `Caller.requireSecondFactor()`: for refunds, role changes and exports. Without a recent authenticator code the
    answer is 403 with `code: SECOND_FACTOR_NEEDED`.
  - `TableRequest`, `TableQuery` and `Csv`: search, sorting, pages and CSV files for staff. Only listed columns can be sorted.
  - `Flags`: the switches of the admin service, read every 10 seconds.
  - `Masks`: hides all but the last characters of a phone or document number.

- `kafka-support`, for services that use Kafka:
  - `Outbox`: saves an event in the caller's transaction and sends it afterwards. Needs the table `outbox`.
  - `Inbox`: skips events that were handled before. Needs the table `processed_event` and `inbox.enabled: true`.
  - `AuditLog`: records what staff do as an `admin.action` event, in the transaction of the change.
  - `EventSender`: sends an event directly, for services without a database.
  - Creates the topics, turns messages into event records for `@KafkaListener` methods, and retries. A message that
    still fails goes to the topic's `.dlt` topic. While the database or Kafka is down it waits instead.

Short-lived topics (live positions and chat texts) are kept for 10 minutes.

Every event has `meta` with `eventId`, `type`, `version` and `occurredAt`. Topic names are in `Topics`.

Services need `SERVICE_SECRET` (shared by all) and `AUTH_URL` (default `http://localhost:7475`).

Changes here affect every service, so merge this repo before the services that need the change.
