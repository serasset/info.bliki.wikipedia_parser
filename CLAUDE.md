# bliki (serasset fork)

Fork of bliki used by dbnary.

- **Working branch:** `develop-bump-for-dbnary` (not `master`).
- **Tests** run on Java 25 with plain `mvn test` / `mvn package`; no extra flags are needed.
  Don't pass `-DargLine=...` on the command line: it replaces the `argLine` that JaCoCo sets, which silently disables coverage.
  If the test JVM ever needs a flag, add it to the surefire `<argLine>` in the root `pom.xml`.
- **Versions** follow the `3.1.xG` scheme (e.g. `3.1.19G`). Bump the root `pom.xml` and the module versions in its `dependencyManagement` together.
- **Deploy** by hand with `mvn -P getalp deploy`. There is no CI deploy: `.travis.yml` is a dead upstream leftover, and the Sonatype `release` profile is commented out.
  The `getalp` profile in the root `pom.xml` copies artifacts over SSH (`scpexe`, using the system `ssh`) to `getalp.imag.fr:/opt/getalp/m2`. That folder is served at `https://getalp.imag.fr/m2/`, where dbnary gets bliki. This needs SSH key access to `getalp.imag.fr`.
- **Consumer:** dbnary depends on bliki through `bliki-core` in its `pom.xml`. After a release, bump that version in dbnary.
