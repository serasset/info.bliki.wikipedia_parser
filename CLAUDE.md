# bliki (serasset fork)

Fork of bliki used by dbnary.

- **Working branch:** `develop-bump-for-dbnary` (not `master`).
- **Tests** run on Java 25 with plain `mvn test` / `mvn package`; no extra flags are needed.
  Don't pass `-DargLine=...` on the command line: it replaces the `argLine` that JaCoCo sets, which silently disables coverage.
  If the test JVM ever needs a flag, add it to the surefire `<argLine>` in the root `pom.xml`.
- **Versions** follow the `3.1.xG` scheme (e.g. `3.1.19G`). Bump the root `pom.xml` and the module versions in its `dependencyManagement` together.
- **Deploy** goes to the Maven repo at `lig-getalp.imag.fr/m2` (not Sonatype, even though the `release` profile in `pom.xml` points there).
- **Consumer:** dbnary depends on bliki through `bliki-core` in its `pom.xml`. After a release, bump that version in dbnary.
