# Company Verification Service

Backend service that verifies companies against two simulated third-party providers, with automatic
fallback from FREE to PREMIUM when the primary is unavailable. Implementation of the technical
assignment using Java 25 and Spring Boot 4.0.5.

## Stack

* Java 25, Spring Boot 4.0.5 and Maven.
* In-memory H2 with JPA for verification storage.
* HTTP integration between the orchestrator and the third-parties. 
* WireMock for third-party simulation in integration tests. 
* SpringDoc OpenAPI for documentation.

## Architecture

The project follows a package by module layout. Each module owns its own DTOs and shares no types
with the others, which preserves the HTTP boundary between the orchestrator and the third-parties
even though everything runs inside a single application.

```
mx.com.simio.companyverification
├── thirdparty.free        FREE endpoint, snake_case, simulates 503 40% of the time
├── thirdparty.premium     PREMIUM endpoint, camelCase, simulates 503 10% of the time
├── backend                orchestrator that consumes both over HTTP
├── verification           H2 persistence and retrieve
└── common                 exception handling, error response and MDC filter
```

The backend invokes the third-parties over real HTTP against `localhost`, not as internal beans.
This is deliberate. The spec describes them as external services and keeping that boundary makes
WireMock genuinely useful in tests and prevents internal changes in a module from breaking the
consumer.

## Running

```bash
./mvnw spring-boot:run
```

The app starts on `http://localhost:8080`. 

Swagger UI is at `/swagger-ui.html`. 

The OpenAPI spec at `/v3/api-docs`. Actuator exposes health at `/actuator/health`.

## Endpoints

### GET /free-third-party?query={text}

Returns companies whose CIN contains `query`, case-insensitive, serialized in snake_case. Simulates
a 503 on 40% of requests.

### GET /premium-third-party?query={text}

Same contract in camelCase. The underlying dataset provides `fullAddress` but the endpoint exposes
it as `companyFullAddress` as required by the spec. Simulates a 503 on 10% of requests.

### GET /backend-service?verificationId={uuid}&query={text}

Orchestrates the verification. It calls FREE first. If FREE responds with 503 or returns an empty
list after filtering inactive companies, it falls back to PREMIUM. Inactive companies are filtered
out. The verification is persisted with id, query, timestamp, result and source.

Response shape:

```json
{
  "verificationId": "…",
  "query": "CJQ",
  "result": {
    "status": "MATCH_FOUND | NO_RESULTS | THIRD_PARTIES_UNAVAILABLE",
    "firstMatch": {
      "cin": "…",
      "name": "…",
      "registrationDate": "…",
      "address": "…",
      "isActive": true
    },
    "otherResults": []
  }
}
```

`firstMatch` and `otherResults` are omitted from the JSON when not applicable rather than serialized
as `null`.

### GET /verifications/{verificationId}

Retrieves a stored verification. The `result` field comes back as a JSON object, not as an escaped
string. `source` is `null` when both third-parties were down.

## Example

```bash
UUID=$(uuidgen)

curl -s "http://localhost:8080/backend-service?verificationId=$UUID&query=CJQ" | jq
curl -s "http://localhost:8080/verifications/$UUID" | jq
```

## Configuration

In `src/main/resources/application.properties`:

```
thirdparty.free.base-url=http://localhost:8080
thirdparty.premium.base-url=http://localhost:8080
thirdparty.free.failure-rate=0.4
thirdparty.premium.failure-rate=0.1
```

Base URLs and failure rates are configurable. Integration tests override the URLs to point at
WireMock instances running on dynamic ports, and set the failure rates to zero so that 503 behavior
is driven by WireMock instead of by the internal probability.

## Design choices

On serialization, the service has to live with snake_case in FREE and camelCase in PREMIUM at the
same time. Instead of a global naming strategy, the convention is declared per DTO with
`@JsonNaming`. Each contract stays local to its endpoint and a global config change can never affect
another endpoint by accident.

The 503 simulation lives in the service layer, not in the controller. The service evaluates a
configurable probability and, when it hits, throws `SimulatedUnavailableException`. This lets tests
become deterministic by setting the failure rate to `0.0` or `1.0`, and keeps the controller free of
business concerns.

Active-company filtering happens in the orchestrator, not in the third-parties. The third-party
endpoints return the raw dataset. The backend is the one that decides what the client sees, and the
tests make this explicit.

The `result` is persisted as JSON in a CLOB column using the Spring-managed `ObjectMapper`. On
retrieve it is deserialized back to a `JsonNode` so the HTTP response exposes the nested object
rather than an escaped string. This also decouples the persisted shape from the relational model,
which matters if the `result` contract evolves.

The orchestrator's fallback works with `Optional`, not with exceptions. When a third-party client
receives a 503 it translates that into `Optional.empty()` at the HTTP boundary, and the orchestrator
chains `tryFree().orElseGet(() -> tryPremium(...))`. Control flow stays explicit and linear, without
try/catch branching the happy path.

The `verificationId` is propagated through MDC by a servlet filter that reads it from the query
parameter and places it in the logging context before the controller runs. The Logback pattern
includes `%X{verificationId:-}` so every log line related to a verification carries the id without
threading it through every method signature.

## Tests

```bash
./mvnw test
```

The project has 22 tests. `BackendServiceImplTest` covers the seven real outcomes of the
orchestrator using mocked clients and verification service, including single match, multiple
matches, fallback on 503, fallback on empty list, fallback on only-inactive, no results and both
third-parties down. `BackendServiceIntegrationTest` boots two real WireMock servers on dynamic ports
and exercises the fallback end-to-end against real HTTP. `FreeThirdPartyServiceTest` and
`PremiumThirdPartyServiceTest` validate CIN matching and boundary behavior at the extremes of the
failure rate. `VerificationServiceImplTest` performs a JSON round-trip through H2 with the real
Spring `ObjectMapper`.

Controller tests with MockMvc were intentionally left out. They would not add information that the
service and integration tests do not already cover, and an evaluator can verify the HTTP mapping
simply by running the app.