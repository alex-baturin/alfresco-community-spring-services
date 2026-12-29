# Changelog

## 1.2.0 — ECorp selective archive deep indexing API (2026-12-28)

- Updated metadata write API to accept typed property values (`Map<String, Object>`) in `NodeBodyUpdate`, `AlfrescoMetadataService`, `AlfrescoDocumentService` and `AlfrescoContentService.update(...)`. Added `AlfrescoMetadataService.updateMetadata(nodeId, aspectNames, properties)` to update aspects and properties in one REST call; aspect names are a **complete desired set**. This deliberately changes the Java source API (`Map<String, String>` variables require adaptation). Corrected a missed `AlfrescoContentService.update(...)` signature that initially broke compilation; no additional version bump.

- Added `upload(request, boolean deepIndex)` overloads for byte-array and streaming uploads in `AlfrescoContentService` and `AlfrescoDocumentService`; existing one-argument methods remain unchanged.
- `deepIndex=true` attaches `ecorp:deepIndexable` and `ecorp:deepIndex=true` in the original multipart upload, preserving existing aspects, properties and flags; no follow-up PUT is required.
- Introduced universal `ArchiveDeepIndexPolicy` (replacing the initial `ZipDeepIndexPolicy` design). The client has no filename-extension whitelist; actual archive content extraction is determined by the deployed Transform Core.
- Requires the matching **ECorp-patched Alfresco Repository 26.3.0.128** (`NodeContentGet` modification and registered custom model). Stock Alfresco does **not** implement per-document deep indexing; other client features remain compatible.
- Confirmed end-to-end search for ZIP containing PDF. Other archive formats and nested archives have not yet been validated in this deployment.
- Added policy unit tests and updated quickstart with an optional `deepIndex` upload parameter; documentation updated in RU/EN.
- Changing the flag after upload, reindexing and cleaning previously indexed content are out of scope; the ECorp application should treat it as immutable.
- Live integration tests for this library version are not claimed as executed in this delivery.


## 1.1.0 — Alfresco Community 26.3 compatibility (2026-12-19)

- Preserves the published 1.0.0 API and the verified Swagger corrections from ACS 26.2.
- Adds `AlfrescoClient.namespaces().listRaw()` backed by the new namespace-prefix REST endpoint; live-verified on ACS Community 26.3.0.
- Adds convenient `namespaces().getPrefixUriMap()` and `getUriByPrefix(prefix)` without removing raw access; includes unit and live integration coverage and quickstart routes.
- Adds opt-in cursor fields and cursor-availability inspection to typed search; default offset pagination remains unchanged.
- Community 26.3 returned `hasMoreItems=true` without a continuation token; the live cursor test is skipped with a diagnostic. **Cursor support is not confirmed or advertised for this deployment.**
- Live verification reported 25 tests, 24 passed, 0 failed/errors, 1 skipped (2026-12-19).
- Updates both RU/EN README sections, runnable quickstart documentation/endpoint, release notes, Maven library and consumer coordinates, and generation manifest to 1.1.0.
- Updates the active Docker Compose file to ACS 26.3 and retains the ACS 26.2 baseline under `docker/backup/`; also supplies a named ACS 26.3 snapshot.

## 1.0.0 — First public release

### Project identity and compatibility

- First public release of **Alfresco Community Spring Services**.
- Maven coordinates: `pro.abgrid:alfresco-community-spring-services:1.0.0`.
- Public Java packages use the `pro.abgrid.alfresco` namespace.
- Compatibility baseline: Java 21, Spring Boot 4.1 and Alfresco Community Edition 26.2.0.
- Other Alfresco Content Services editions may expose compatible REST APIs, but are not currently integration-tested or officially supported by this project.

### High-level API

- Provides `AlfrescoClient` as an optional single entry point while preserving individually injectable high-level service beans.
- Covers content, search, transformations, renditions, metadata, versions, permissions, users, groups, sites, tags, comments, ratings, favorites, shared links, downloads, trash, associations, categories, queries, audit, activities, preferences and images.
- Keeps the generated low-level REST interfaces available for advanced direct use.
- Adds password-safe `AlfrescoInfoService` / `AlfrescoConnectionInfo` diagnostics.

### HTTP behavior and compatibility

- Structured `AlfrescoApiException` / `AlfrescoErrorDetails` handling for ACS REST errors.
- Conservative retries for safe read methods only (`GET`, `HEAD`, `OPTIONS`) on transient network errors and HTTP 429/502/503/504.
- Optional request diagnostics without logging credentials or request/response bodies.
- A single `alfresco.url` configures the core, authentication, search and discovery HTTP Service base URLs automatically.
- Bundled Swagger definitions contain only live-verified compatibility corrections for ACS Community 26.2 behavior.
- `UploadRequest.properties` is forwarded as multipart QName fields; live integration coverage verifies `cm:title` and `cm:description`.
- Uses one shared Java 21 JDK `HttpClient` across all Alfresco HTTP Service groups for connection reuse.
- Adds configurable `alfresco.http.connect-timeout` (default `5s`) and `alfresco.http.read-timeout` (default `30s`).
- Adds constant-memory streaming content APIs: `StreamingUploadRequest` plus `AlfrescoContentService.downloadTo(OutputStream/Path)`.
- Adds an optional Actuator `alfrescoHealthIndicator`, automatically available only when Actuator is present in the consuming application.

### Search and convenience models

- Fluent `SearchCriteria`, typed `SearchResultPage` and `SearchHit`, while retaining raw search methods.
- Paging/search extractors and application-friendly models over generated DTOs.

### Quality, documentation and build

- Live integration suite against Alfresco Community Edition 26.2 plus unit/regression coverage.
- Bilingual RU/EN JavaDoc across public services, APIs, DTOs, models, configuration, exceptions and support code.
- Strict JavaDoc/doclint validation during `mvn verify`.
- Builds a regular library JAR plus attached `sources.jar` and `javadoc.jar`.
- Includes an opt-in Maven Central publishing scaffold; normal builds never publish.
- Includes the tested Docker stack definition used for live verification.

### Runnable quickstart

- `examples/quickstart` is a Spring Boot 4.1 / Java 21 consumer application that uses the high-level `AlfrescoClient`.
- Demonstrates upload with metadata, download, metadata retrieval, typed search and centralized JSON error handling.
- Includes a Spring context smoke test using only `alfresco.url`, `alfresco.username` and `alfresco.password`.
- Includes Windows `cmd.exe` / `curl.exe` usage examples.

### Port alignment — 2026-12-17

- `examples/quickstart/src/main/resources/application.yml`: default example server port changed from 8090 to 8092 to avoid collision with ECorp Crypto. Environment variable `EXAMPLE_PORT` remains the override.
- `examples/quickstart/README.md`: updated local example endpoints to port 8092.
- `src/main/resources/application.yml.example`: Alfresco server default corrected from 9090 to Docker Traefik port 8082.
- No Java code, dependency changes, ECorp services, or Docker port bindings modified.
- Apply relative to the repository root `alfresco-community-spring-services`.
- Static text checks only; integration tests and live Docker startup were not run.

