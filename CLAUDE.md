# bliki (serasset fork)

Fork of bliki used by dbnary.

- **Working branch:** `develop-bump-for-dbnary` (not `master`).
- **Tests on Java 25** need the lang module opened:
  `mvn test "-DargLine=--add-opens java.base/java.lang=ALL-UNNAMED"`
- **Known failure:** `StringToTimeTest` already has 1 failing test. It was there before our changes, so leave it alone.
- **Versions** follow the `3.1.xG` scheme (e.g. `3.1.19G`). Bump the root `pom.xml` and the module versions in its `dependencyManagement` together.
- **Deploy** goes to the Maven repo at `lig-getalp.imag.fr/m2` (not Sonatype, even though the `release` profile in `pom.xml` points there).
- **Consumer:** dbnary depends on bliki through `bliki-core` in its `pom.xml`. After a release, bump that version in dbnary.
