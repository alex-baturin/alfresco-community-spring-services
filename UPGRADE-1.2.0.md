# Обновление до 1.2.0 / Upgrade to 1.2.0

## RU

1. Примените файлы версии 1.2.0 и все последующие исправления этой версии.
2. Убедитесь, что в `pom.xml` и Quickstart указана версия **1.2.0**.
3. Если после предыдущих патчей остались `UPGRADE-1.3.0.md`,
   `src/main/java/pro/abgrid/alfresco/model/ZipDeepIndexPolicy.java` и
   `src/test/java/pro/abgrid/alfresco/unit/ZipDeepIndexPolicyTest.java`,
   удалите их. Используйте `ArchiveDeepIndexPolicy`.
4. Обновите тип переменных `Map<String, String>` на `Map<String, Object>` в
   вызывающем коде, который передаёт свойства в методы обновления
   `AlfrescoMetadataService`, `AlfrescoDocumentService` или
   `AlfrescoContentService`. `Map.of(...)` часто не нуждается в изменениях.
5. Для смены аспектов используйте `updateMetadata(nodeId, aspectNames,
   properties)` только с **полным** списком целевых аспектов; для добавления
   одного аспекта используйте `addAspect`.
6. Для `upload(request, true)` используйте **ECorp-патч Repository 26.3.0.128**
   с пользовательской моделью. Другие операции работают со штатным Alfresco.
7. Выполните `mvn clean verify` и `mvn clean install`; в проекте ECorp обновите
   Maven-проект. Для подтверждения глубокого индексирования нужны отдельные
   интеграционные тесты на развернутом модифицированном сервере.

Метаданные владельца/получателей не заменяют ACL: поиск через техническую
учётную запись не наследует права сотрудника ECorp.

## EN

1. Apply the 1.2.0 source and subsequent same-version corrections.
2. Keep `pom.xml` and Quickstart on **1.2.0**.
3. Remove obsolete `UPGRADE-1.3.0.md` and old `ZipDeepIndexPolicy.java` and
   `ZipDeepIndexPolicyTest.java` if they remain from prior patches; use
   `ArchiveDeepIndexPolicy`.
4. Change application-side `Map<String, String>` property variables to
   `Map<String, Object>` when calling the updated content, document, or
   metadata services. `Map.of(...)` literals may require no changes.
5. `updateMetadata(nodeId, aspectNames, properties)` expects the **complete**
   desired aspect set; use `addAspect` for adding a single aspect.
6. `upload(request, true)` needs the **ECorp-patched Repository 26.3.0.128**
   and its custom content model; normal library operations work on stock ACS.
7. Run `mvn clean verify` and `mvn clean install`, then reload the Maven
   projects in ECorp. Verify deep indexing with live integration tests.

Sender/recipient metadata does not replace ACL enforcement: a technical
Alfresco account does not inherit the ECorp user's permissions.
