# Alfresco Community 26.3 compatibility additions

- `AlfrescoClient.namespaces().listRaw()` calls `GET /namespace-prefix` in the core API group, returning raw Jackson `JsonNode`. The response structure must be captured from a live Community 26.3 instance before defining a typed DTO.
- `SearchCriteria.searchAfter("")` enables optional cursor mode; `SearchResultPage.nextSearchAfterToken()` reads the server cursor. Cursor mode omits `skipCount`, cannot use non-zero `.page()`, and does not change legacy offset pagination.
- **Important:** Search API upstream Swagger notes cursor paging may be Enterprise-only, while 26.3 Community release notes describe it as an addition. Do not promise support in Community without a successful integration test on the target deployment.
- Multi-value `d:noderef`, read-only discovery, audit policy and folder rule adjustments are server behavior/configuration; add dedicated live integration tests when these features are required.
- No official Swagger YAML files have been overwritten; retain `swagger/VERIFIED-CORRECTIONS.md`.
- No live Docker integration tests have been executed in this environment.

## Live validation on Community 26.3.0 (2026-12-19)

- Namespace Prefixes API returned namespace mappings successfully.
- Search with `searchAfter("")`, page size 1: the server reported `hasMoreItems=true` but did **not** return `nextSearchAfterToken`. Cursor continuation is therefore **not confirmed/available in this tested deployment**. This observation does not establish a universal limitation across every deployment.
- `SearchResultPage.hasNextSearchAfterToken()` reports whether the *current response* carries a usable continuation token. This is not a server-wide capability flag.
- Live cursor integration test now marks the unsupported/inconclusive case **skipped** with an explicit diagnostic; a server error, or a token that produces a broken/repeated next page, still **fails** the test. Skipped must not be interpreted as cursor support.
- Continue using `skipCount/maxItems` for Community unless cursor mode has been proven on the actual deployment.

## Русский — результаты проверки 26.3

- `AlfrescoNamespaceService.listRaw()` подтвердил получение JSON-словаря префиксов, в том числе `cm`, `sys`, `st`.
- Обычный поиск продолжает работать. При запросе курсора сервер вернул `hasMoreItems=true`, но не предоставил `nextSearchAfterToken`.
- Тест пропущен **только** при отсутствии токена: это не означает поддержку функциональности. При ошибках сервера либо неправильном продолжении курсора тест падает.
- Swagger-исправления, сделанные и проверенные для 26.2, сохранены отдельно в `swagger/VERIFIED-CORRECTIONS.md`.
- Не подменяйте характеристики Community возможностями Enterprise без живой проверки.

## Namespace high-level API / Высокоуровневый API пространств имён

`getPrefixUriMap()` unwraps the live-verified `list.entries[].entry.prefixUriMap` structure into an immutable `Map<String,String>` (URI to prefix). `getUriByPrefix(prefix)` returns an `Optional<String>`; `listRaw()` remains available. Both convenience methods use live REST data and do not cache the registry. The new convenience tests must still be run against the local ACS instance after applying this patch.

## ECorp client 1.2.0: metadata updates and authorization

- Typed properties in high-level update APIs use `Map<String, Object>`. For
  existing `Map<String, String>` variables, change the declared type in
  application code; an ordinary `Map<String, String>` is not a subtype of
  `Map<String, Object>`.
- `metadata().updateMetadata(nodeId, aspectNames, properties)` updates the
  complete desired aspect list and supplied properties in one REST call.
  Preserve existing aspects where necessary; either argument can be null to
  leave it unchanged, but both null is rejected.
- These metadata APIs use the **ordinary Alfresco node update REST API**;
  they do not depend on the ECorp-patched Repository. In contrast,
  selective archive deep indexing (`upload(request, true)`) requires the
  matching custom content model and patched Repository 26.3.0.128.
- Owner/sender/recipient metadata does **not** grant ACL rights. Requests
  made with the configured technical Alfresco credentials do not inherit
  an ECorp end user's permissions. Apply and verify effective ACL checks
  before exposing full-text results and document contents.
- This note documents API and deployment expectations, **not** a new live
  Alfresco integration-test certification.
