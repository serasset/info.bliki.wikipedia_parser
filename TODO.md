# TODO

## Pull upstream changes into the Scribunto submodule

### Context
`bliki-core/src/main/scribunto` is a git submodule of MediaWiki's Scribunto extension (`.gitmodules`: url `https://gerrit.wikimedia.org/r/p/mediawiki/extensions/Scribunto`, branch `master`). bliki uses two parts of it:
- the Lua libraries in `includes/Engines/LuaCommon/lualib`, packaged as classpath resources;
- the Lua test files in `tests/phpunit/Engines/LuaCommon`, used as test resources and run by `Mw*Test.java`, e.g. `MwTextTest` runs `TextLibraryTests.lua`.

**State as of 2026-12-12:**
- The pinned commit is `96601c9` "Ignoring tests that fail due to updated Lua engine" (2023-04-13).
- It's a local commit on top of upstream `fe8d45b`. It changes one line in `MessageLibraryTests.lua` (`−1.23` → `-1.23`).
- It is on **no branch** (the submodule is on a detached HEAD) and exists **only in one local clone**: you can't push to Gerrit. So anyone cloning `serasset/info.bliki.wikipedia_parser` can't run `git submodule update` successfully.
- Upstream `origin/master` is **510 commits** ahead. Of those changes:
  - 15 lualib files changed (+1318/−491), including `mw.lua`, `mwInit.lua`, `mw.title.lua`, `mw.text.lua`, `mw.language.lua` and `ustring.lua`;
  - two new libraries, `mw.date.lua` and `mw.svg.lua`;
  - updated and new test `.lua` files.
- Expect Java work in `ScribuntoLuaEngine` and `engine/lua/interfaces/Mw*.java`: the new Lua code calls `mw_interface` functions that the Java ports don't provide yet.

### Steps
Run from the repo root unless noted. Start with a clean working tree.

- [ ] **1. Keep the local patch on a branch** so it can't be lost:
  ```
  cd bliki-core/src/main/scribunto
  git switch -c bliki 96601c9
  ```
- [ ] **2. Fetch upstream and rebase the patch onto it** (target: upstream `master`, which tracks what Wikipedia and Wiktionary run in production, i.e. what dbnary parses):
  ```
  git fetch origin
  git rebase origin/master
  ```
  - On a conflict in `MessageLibraryTests.lua`, check whether upstream already changed that expectation. If so, drop the patch: `git rebase --skip`.
- [ ] **3. Build and test:**
  ```
  cd ../../../..
  mvn package
  ```
  - The Lua test files run through the `Mw*Test` classes.
  - For each failure, either port the missing `mw_interface` function into the matching `Mw*.java`, or mark the test as skipped the same way the existing skip lists do.
  - If `mw.date` / `mw.svg` must be loadable, register them in `ScribuntoLuaEngine` next to the existing libraries.
- [ ] **4. Host the submodule commit somewhere clonable.** Fork Scribunto to GitHub (e.g. `serasset/Scribunto`) and push the `bliki` branch there:
  ```
  cd bliki-core/src/main/scribunto
  git remote add serasset git@github.com:serasset/Scribunto.git
  git push serasset bliki
  cd ../../../..
  git config -f .gitmodules submodule.bliki-core/src/main/scribunto.url https://github.com/serasset/Scribunto.git
  git config -f .gitmodules submodule.bliki-core/src/main/scribunto.branch bliki
  git submodule sync
  ```
- [ ] **5. Record the new submodule commit in bliki:**
  ```
  git add .gitmodules bliki-core/src/main/scribunto bliki-core/src/main/java bliki-core/src/test/java
  git commit -m "Update Scribunto to <upstream sha> and adapt the Lua engine"
  ```
  Then push the bliki branch.

### Later updates (after step 4)
```
cd bliki-core/src/main/scribunto
git fetch origin
git rebase origin/master
mvn package
git push -f serasset bliki
```
Then `git add` the submodule in the superproject and commit.

### Verification
- `git submodule status` shows the new SHA with no `+` or `-` prefix.
- `mvn package`: BUILD SUCCESS, 0 failures and 0 errors.
- A fresh `git clone --recurse-submodules` of the bliki GitHub repo checks out the submodule without errors (this proves step 4 worked).
