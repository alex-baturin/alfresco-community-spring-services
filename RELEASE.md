# Release 1.2.0 / Релиз 1.2.0

**RU:** Добавлена выборочная глубокая индексация содержимого архивов через `upload(request, true)` для обычной и потоковой загрузки. Клиент передаёт `ecorp:deepIndexable` и `ecorp:deepIndex=true` при создании узла. Используется универсальный `ArchiveDeepIndexPolicy`, без проверки расширений в клиенте. **Функция требует модифицированного ECorp Alfresco Repository 26.3.0.128 и зарегистрированной модели; штатный ACS её не предоставляет.** Извлечение зависит от поддержки формата серверным Transform Core: проверен ZIP с вложенным PDF, другие форматы ожидают тестирования. Старые сигнатуры загрузки сохранены. Подробности — README и CHANGELOG.

**EN:** Adds opt-in archive deep indexing via `upload(request, true)` for byte-array and streaming uploads. The client sets `ecorp:deepIndexable` and `ecorp:deepIndex=true` on node creation using the universal `ArchiveDeepIndexPolicy`, without client-side extension checks. **Requires ECorp-patched Alfresco Repository 26.3.0.128 and its custom content model; not a stock ACS feature.** Actual archive support depends on the configured Transform Core: ZIP containing PDF has been verified, while other formats still need testing. Existing upload signatures remain compatible. See README and CHANGELOG.

## Metadata API correction / Исправление API метаданных (1.2.0)

**RU:** Обновление свойств теперь принимает `Map<String, Object>` в
`AlfrescoMetadataService.updateProperties(...)`,
`AlfrescoDocumentService.updateMetadata(...)` и
`AlfrescoContentService.update(...)`. Добавлен
`AlfrescoMetadataService.updateMetadata(nodeId, aspectNames, properties)`
для одного запроса обновления аспектов и свойств. Список аспектов — полное
целевое состояние, поэтому сохраняйте существующие значения; оба параметра
`null` недопустимы. Изменение **несовместимо на уровне исходного кода**
с переменными `Map<String, String>`. Исправлен пропущенный тип в
`AlfrescoContentService.update(...)`, который приводил к ошибке компиляции.
Версия не повышалась. Метаданные получателей сами по себе не обеспечивают
ACL-защиту поиска; требуются серверные проверки прав.

**EN:** Metadata updates now use `Map<String, Object>` in
`AlfrescoMetadataService.updateProperties(...)`,
`AlfrescoDocumentService.updateMetadata(...)`, and
`AlfrescoContentService.update(...)`. Added
`AlfrescoMetadataService.updateMetadata(nodeId, aspectNames, properties)`
to update the complete aspect list and typed properties in one request.
Preserve existing aspects; both values cannot be `null`. This is a
**Java source API change** for `Map<String, String>` variables. A missed
signature in `AlfrescoContentService.update(...)` caused a compilation failure
and was corrected without a version bump. Recipient metadata alone does not
enforce ACL-filtered search.

## Build / Сборка

Run `mvn clean verify` at repository root, followed by `mvn clean test` in `examples/quickstart` after installing the library with `mvn clean install`. Verify actual upload and ZIP searches against the patched Alfresco before publishing.

---

## Previous release / Предыдущий релиз

# Release 1.1.0 / Релиз 1.1.0

**RU:** Релиз добавляет Namespace Prefixes API (ACS 26.3), опциональную модель курсорной пагинации с проверкой токена и два интеграционных теста. Проверка 19.12.2026: 25 тестов, 24 успешно, 1 пропущен (курсор не предоставлен Community 26.3). Подтверждена совместимость в объёме тестов; поддержка курсора НЕ заявлена. Выпуск 1.0.0 уже опубликован, поэтому его Maven-координаты не переиспользуются. Для новой версии используйте `pro.abgrid:alfresco-community-spring-services:1.1.0`.

**EN:** Release 1.1.0 adds the ACS 26.3 Namespace Prefixes API, optional search cursor models with token checks, and live integration tests. On Dec 19, 2026: 25 tests, 24 passed, 1 skipped because the tested Community deployment did not supply a continuation cursor. Cursor support is NOT claimed. Keep published 1.0.0 immutable; use `pro.abgrid:alfresco-community-spring-services:1.1.0` for this release.

Release verification (requires a running ACS instance and `ALFRESCO_TEST_*` environment variables for live tests):

```bash
mvn clean verify
mvn clean install
cd examples/quickstart
mvn test
```

The quickstart depends on the **1.1.0 library**, so install the root project before testing the consumer. Publish GitHub release artifacts only after verifying these commands; `verify`/`install` do not publish to Maven Central. The current `docker/community-compose-tested.yaml` and `docker/community-compose-26.3.yaml` use ACS 26.3 images. The original 26.2 baseline remains in `docker/backup/community-compose-tested.yaml`.

---

# Release preparation / Подготовка релиза

## RU

Обычная проверка релиза остается безопасной и ничего не публикует:

```bash
mvn clean verify
```

Она должна собрать основной JAR, `sources.jar` и `javadoc.jar`, а также прогнать тесты и строгий Javadoc/doclint.

Для Maven Central в `pom.xml` добавлен **opt-in** профиль `central-release` с официальным `org.sonatype.central:central-publishing-maven-plugin:0.11.0`. Профиль не активируется при обычной сборке и настроен на ручное подтверждение публикации (`autoPublish=false`).

Перед первой реальной публикацией необходимо осознанно заполнить четыре вида публичных метаданных, которых сейчас нет в исходном проекте и которые нельзя придумывать автоматически:

1. URL проекта;
2. лицензия распространения;
3. публичные данные разработчика/организации;
4. SCM URL/connection для окончательного репозитория.

Кроме того, Maven Central требует GPG/PGP-подписи. Настройку ключа и signing-плагина следует делать после выбора публичной идентичности релиза, не помещая секреты или passphrase в репозиторий.

Учетные данные Central Portal должны храниться только в Maven `settings.xml` под server id `central`:

```xml
<settings>
    <servers>
        <server>
            <id>central</id>
            <username>YOUR_CENTRAL_TOKEN_USERNAME</username>
            <password>YOUR_CENTRAL_TOKEN_PASSWORD</password>
        </server>
    </servers>
</settings>
```

После заполнения метаданных и настройки GPG публикация будет запускаться явно, а не случайно из `verify`:

```bash
mvn clean deploy -DcentralRelease
```

## EN

The normal release verification remains safe and never publishes artifacts:

```bash
mvn clean verify
```

It builds the main JAR, sources JAR and Javadoc JAR and runs the tests plus strict Javadoc/doclint validation.

The POM now contains an **opt-in** `central-release` profile using the official `org.sonatype.central:central-publishing-maven-plugin:0.11.0`. Normal builds do not activate it, and Central publication requires manual approval (`autoPublish=false`).

Before the first real Maven Central publication, the project still needs deliberate values for the public project URL, distribution license, developer/organization identity and final SCM coordinates. Those values are intentionally not guessed. Maven Central also requires GPG/PGP signatures; signing should be configured only after the public release identity is settled, with no private key or passphrase committed to the project.

## 1.0.0 production transport baseline

- Shared JDK `HttpClient` with connection reuse across all Alfresco API groups.
- Configurable connect/read timeouts under `alfresco.http.*`.
- Streaming upload/download APIs for large content without mandatory `byte[]` materialization.
- Optional Spring Boot health contributor when Actuator is present.
- Live integration coverage includes streaming upload/download against Alfresco Community Edition 26.2.
