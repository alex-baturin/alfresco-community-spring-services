# Applying 1.3.0 patch

Copy the ZIP contents over the existing project. Then delete the obsolete files:

- `src/main/java/pro/abgrid/alfresco/model/ZipDeepIndexPolicy.java`
- `src/test/java/pro/abgrid/alfresco/unit/ZipDeepIndexPolicyTest.java`

The new universal class is `ArchiveDeepIndexPolicy`. The public upload overloads remain unchanged. Upgrade the patched **Repository** image together with this client; the old repository image intentionally supports only ZIP. Run `mvn clean verify` before publishing.
