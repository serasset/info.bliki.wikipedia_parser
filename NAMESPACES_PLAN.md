# Namespace refactoring (bliki `wiki.namespaces`) — plan

## Context
- **Why:** bliki hard-codes one namespace table that mixes Wikipedia and Wiktionary names. For example, 100 is "Portal" with the alias "Appendix", and 118 is "Draft" with the alias "Reconstruction". So `fullPagename()` produces titles that don't exist, such as `Portal:Glossary` for `Appendix:Glossary` (the dbnary `Module:get IDs:134` errors).
- **Per-wiki namespaces:** live siteinfo shows that namespaces ≥ 90 are configured per wiki and that ns 4 is local everywhere. No fixed table can be right.
- **Goal:** a small core enum, plus a per-wiki table that can be extended in layers: canonical → localisation → siteinfo → code. It must also feed `mw.site.namespaces` directly.
- **Constraints:**
  - The `wiki.namespaces` package doesn't depend on where the namespace data comes from: no XML or dump code goes in it. It only takes data through `define(...)` and `applySiteNamespaces(Map)`.
  - The sources adapt themselves in their own packages. The dump source is `WikiXMLParser` + `Siteinfo` in `wiki.dump`.
  - Outside these two packages, only method bodies change (`MwSite`, `MwTitle`, `MagicWord`).

## Usage facts that shape the design (bliki + dbnary)
- **No code outside the package uses a non-core `NamespaceCode`** (PORTAL, DRAFT, BOOK, THESAURUS…) or `getPortal()`.
- **dbnary only uses** `isType(TEMPLATE|MODULE|MEDIA|FILE|MEDIAWIKI)`, `getModule()`, `getMain()`, `getNamespace(String)`, `getTexts()` (the alias loop) and `toString()`. All of these are core.
- **Four bliki call sites read `getCode().code`:** `MagicWord.java:377`, `Siteinfo.java:69`, `MwSite.java:90,136-167` and `MwTitle.java:434`. They would throw an NPE for a non-core namespace.
- **`MwSite.namespaces()` iterates `NamespaceCode.values()`**, so the namespaces it emits come from the enum, not from the wiki.
- **`Siteinfo.addNamespace` drops unknown keys** and `setTexts()` wipes the English aliases. Nothing passes the result to a `WikiModel`.
- **One test depends on a default Portal namespace:** `TemplateParserTest.java:919` expects `{{TALKSPACE:Portal:Main Page}}` → `Portal_talk`.

## Target design

### 1. `NamespaceCode`: core only
Keep:
- −2 … 15
- 710/711 TimedText
- 828/829 Module

Possibly 2600 Topic, though not needed.

Remove 90–119 and 446/447 (Thread, Summary, Portal, Concordance, Index, Rhymes, Book, Thesaurus, Citations, Sign gloss, Draft, EP). They become ordinary numbered namespaces.

Add to the enum:
- `static NamespaceCode fromNumber(int)`, which returns `null` when the number isn't core;
- the existing `hasSubpages()` set.

### 2. `INamespaceValue`: number first, code optional
- Add `int getId()`, the namespace number, which always exists.
- `getCode()` returns `null` for non-core namespaces. Document this.
- `isType(code)` compares numbers, so it is null-safe.
- Add `List<String> getAliases()`, meaning every text except the primary text. This is exactly MediaWiki's `aliases`.
- Add mutators:
  - `setName(String)` makes a new primary/local name. The old primary text becomes an alias.
  - `setCanonicalName(String)` redefines the canonical name.
  - `setContent(boolean)`, `setSubpages(boolean)`, `setCapitalized(boolean)` let siteinfo or code adjust the flags.
- Defaults for the flags:
  - `hasSubpages` uses the core set, or `isTalk()` for non-core namespaces.
  - `isContent` is MAIN only.
  - `isCapitalized` is true.
- **Primary text vs canonical name:**
  - `getPrimaryText()` is the local name and is what `makeFullPagename` uses.
  - `getCanonicalName()` is the English canonical name for core namespaces. For a non-core namespace it is the first name it was defined with, unless `setCanonicalName` changes it.
- Keep `setTexts` and `addAlias` for compatibility.

### 3. `INamespace`: a table that can be extended
- `NamespaceValue define(int id, String name)`:
  - creates the namespace or renames an existing one;
  - for an even id, also creates the talk namespace `id+1` if missing, named `name + "_talk"`. The caller or siteinfo can override that name;
  - for an odd id, links it to `id−1`.
- `NamespaceValue define(int id, String name, String canonicalName)`.
- `void remove(int id)`: drops the namespace's names from the lookup.
- `Collection<NamespaceValue> getNamespaces()`: every namespace, sorted by id. This is the single source for Lua and iteration.
- `void applySiteNamespaces(Map<Integer,String> site)`: applies a full site table in one call (rules in step 5).
  - It knows nothing about XML, dumps or the API. Any source that can produce `id → local name` can use it.
- `getPortal()` / `getPortal_talk()`:
  - become `@Deprecated` and return `getNamespaceByNumber(100/101)`, which may be null;
  - the public final fields PORTAL, DRAFT, BOOK… are removed. Nothing outside the package uses them.

### 4. Name resolution (the requirement that "English default names resolve to local names")
`TEXT_TO_NAMESPACE_MAP` maps every name a namespace has ever had to its value, case-insensitively, treating `_` and space as the same:
- canonical names
- localised names
- site names
- aliases

So `Template:X`, `Modèle:X` and `T:X` all resolve to 10. `fullPagename()` always uses the **current primary name**, so `Template:X` becomes `Modèle:X` on fr.wiktionary, and `Appendix:Glossary` stays `Appendix:Glossary` on en.wiktionary.

**Name conflict rule:** defining a name that already belongs to another number moves it to the new number. The last layer wins. This fixes the fr `Portail` 100 vs 104 conflict.

### 5. Layering, applied in this order in `Namespace`'s constructor and afterwards
1. **Canonical:** the core English names, plus the standard MediaWiki aliases (Image, Image_talk, Project).
2. **Built-in defaults for non-core namespaces:** the en.wikipedia set only, with **no Wiktionary aliases**:
   - 100/101 Portal
   - 118/119 Draft
   - 126/127 MOS
   - 710 TimedText

   This keeps `TemplateParserTest:919` and Wikipedia users working.
3. **Localisation:** `Messages_xx` (`wiki.api.*1/2`). The existing `extractFromResource` keeps working, now through `setName(...)`, so the English names stay as aliases. The hard-coded `Appendix`/`AP`/`RC`/`Wiktionary` aliases in `initializeNamespaces()` are removed. The `WP`/`WT`/`T`/`CAT`/`MOD` shortcuts stay, as aliases only.
4. **Siteinfo:** `applySiteNamespaces(map)`:
   - For each id it calls `define(id, siteName)`. The local name becomes primary, and earlier names stay as aliases.
   - Then it `remove()`s every number ≥ 90 that isn't in the site table, for example Portal and Draft on en.wiktionary.
   - It calls `setCapitalized` from the dump's `case` attribute only if that is cheap to read. Skipped in the first version.
5. **Code:** any call to `define` / `setName` / `setCanonicalName` / `addAlias` / `remove`. Subclasses can make these calls on `getNamespace()` after `super(...)`, or build a `Namespace` and pass it to the existing `WikiModel(conf, locale, INamespace, …)` constructor.

### 6. Dump source: `Siteinfo` only (`WikiXMLParser` unchanged)
`WikiXMLParser` stays exactly as it is. It already reads `<siteinfo>` with SAX, calls `Siteinfo.addNamespace` for each `<namespace>`, and passes the `Siteinfo` to `IArticleFilter.process(article, siteinfo)` with every page. A filter can therefore apply the site table to its model when it sees the first page.

- **`Siteinfo`** becomes the dump-side carrier of the site table. Only its body changes, plus two small additions:
  - `addNamespace` stores the namespace in a `Map<Integer,String>` (a `TreeMap`), keeping unknown keys too;
  - add `getNamespaceNames()`, which returns that map unmodifiable;
  - add `applyTo(INamespace ns)`, which calls `ns.applySiteNamespaces(map)`. This is the one-liner callers use;
  - `getNamespace()` stays. It lazily builds `new Namespace()` + `applyTo`, so existing users see the site names, now **with** the English aliases kept;
  - `getNamespace(Integer)` becomes null-safe, and `getIntegerNamespace` uses `getId()`.
- **Skipped:** reading the dump's `case` attribute, since `WikiXMLParser` doesn't read it.

### 6b. Other changes outside the package (method bodies only)
- **`MwSite`**: `namespaces()` loops over `getNamespaces()`, `ns.getId()` replaces `getCode().code`, and `aliases` comes from `getAliases()`. The generated Lua table now matches the wiki's real namespaces, and `mw.site.lua` derives the subject, talk and content sub-tables from it as before.
- **`MwTitle.java:434`, `MagicWord.java:377`**: `getCode().code` → `getId()`.

### 7. Tests (bliki)
`NamespaceTest` gains these cases:
- **Default table:** `Portal:X` → 100, `Appendix:X` is now main namespace. This is an intended behaviour change and is documented.
- **fr locale:** `Template:X` and `Modèle:X` → 10, primary `Modèle`.
- **en.wikt site map:** `Appendix:Glossary` → 100 with `fullPagename` `Appendix:Glossary`; `Reconstruction:X` → 118; `Portal:X` not a namespace; 1728 `Event` created with its talk namespace.
- **fr.wikt site map:** `Annexe:X` → 100, `Portail:X` → 104.
- **Code layer:** `setCanonicalName` and `addAlias` after siteinfo.
- **`getNamespaces()`:** order, plus the fields of the `MwSite` Lua table for a non-core namespace.

Other test changes:
- `WikiXMLParserTest`:
  - Siteinfo now keeps unknown keys and the English aliases;
  - `siteinfo.applyTo(new Namespace(locale))` gives the expected primary names and aliases.
- The whole suite must stay green: 1700 tests, 0 failures today.

## Impact on DBnary
| Area | Effect | Action |
|---|---|---|
| `isType(TEMPLATE/MODULE/MEDIA/FILE/MEDIAWIKI)` (~20 sites), `getModule()`, `getMain()` | All core: unchanged | none |
| Compilation | No use of removed enum constants or fields | none |
| `DbnaryWikiModel` key building (`namespace + ":" + name`) | Correct once the site table is applied | Pass the site namespaces; drop the uncommitted alias-retry loop |
| Without the site table | `Appendix:X` becomes main namespace, so the dump key is the literal `Appendix:X` and the lookup succeeds anyway. `Reconstruction:` is the same. | none (the fix holds even before wiring) |
| `JapaneseDefinitionExtractorWikiModel.java:50` `toString().equals("User")` | Breaks once the ja site table is applied: the primary name becomes `利用者` | Change to `isType(USER_NAMESPACE_KEY)` |
| dbnary `Messages_*.properties` | Still the localisation layer; the site layer overrides wrong values | none. Later: the duplicate `Messages_en`/`_pl` on the classpath and the `Messages_ga` encoding |
| Wiring | `WiktionaryIndex` has the dump path; dbnary doesn't use `WikiXMLParser` for pages | dbnary gets `id → name` itself (see addition F: the index stores the siteinfo, with a fallback to the profiles from addition A). A static helper builds `new Namespace(locale)` then `ns.applySiteNamespaces(map)` for `DbnaryWikiModel`'s `super(conf, locale, ns, …)`. |
| Lua modules | `mw.site.namespaces` now holds Appendix, Reconstruction, Thesaurus, Rhymes… with their real ids, so en.wikt modules that check `title.namespace == 118` behave as on the wiki | Expect extraction diffs: improvements; compare one run |
| Unrelated | `pol/DefinitionExpanderWikiModel.java:80` `isisType` typo in the working tree | Fix before building |

## Adopted additions
- **A. Ready-made site profiles (bliki, namespaces package).**
  - Resources at `bliki-core/src/main/resources/info/bliki/wiki/namespaces/<profile>.properties`. Each line is `id=local name`, with talk namespaces listed explicitly.
  - First profiles: `enwiki`, `enwiktionary`, `frwiktionary`, generated from the live `api.php?action=query&meta=siteinfo&siprop=namespaces` when implementing.
  - `static Map<Integer,String> siteProfile(String profile)` loads a profile through `Properties` from the classpath. An unknown profile throws `IllegalArgumentException`.
  - `static Namespace forSite(Locale locale, String profile)` returns `new Namespace(locale)` + `applySiteNamespaces(siteProfile(profile))`.
  - Uses: users without a dump, the bliki tests (they replace hand-written fixtures), and the dbnary fallback when the index has no siteinfo.
  - The profiles are only a default and can go stale: a real siteinfo always wins.
- **F. dbnary stores the siteinfo in its index (replaces any second dump read).**
  - `WiktionaryIndexer` already streams the whole dump with StAX. During that pass it collects `<siteinfo><namespaces><namespace key=…>` (text plus key) and persists the `id → name` map next to the index. The index format gets a version bump, so old indexes are rebuilt or fall back.
  - `WiktionaryIndex.getSiteNamespaces()` returns that map. If an old index lacks it, it falls back to `Namespace.siteProfile(<lang>wiktionary)` when a profile exists, else to `new Namespace(locale)` alone.
  - `DbnaryWikiModel` builds its namespace with a static helper (`new Namespace(locale)` + `applySiteNamespaces(map)`) and passes it to `super(conf, locale, ns, …)`.

## Other alternatives (not adopted)
- **B. Fluent builder:** `Namespace.builder(locale).site(map).define(1728,"Event").alias(100,"AP").build()`. Nicer to read, but it duplicates `define` / `addAlias`. Skip unless several users need it.
- **C. Keep the removed enum constants as `@Deprecated`, with numbers only**, for source compatibility with third-party code. It's cheap but contradicts "core only". Worth it only if bliki has outside users besides dbnary.
- **D. Strict core-only default** (no built-in Portal or Draft). Cleaner, but it breaks `TemplateParserTest:919` and Wikipedia users who never read a siteinfo. Not recommended.
- **G. MediaWiki API source** (`api.php?action=query&meta=siteinfo&siprop=namespaces|namespacealiases`), as a helper in bliki's `api` package. It's richer than the dump (real aliases such as `AP`/`RC`/`WS`, `subpages`, `content`, `canonical`), but it needs network access and a version that matches the dump. It's useful for users without a dump; it fills the same `define`/setters API.
- **E. Lua table built inside the namespaces package** (`toLuaTable()`). It would put a LuaJ dependency into the package. Not recommended: `getNamespaces()` plus the flags is enough, and `MwSite` stays the only LuaJ code.

## Branches, version, delivery
- **bliki:** branch `feature/namespaces-refactor` from `develop-bump-for-dbnary`, version `3.1.21-SNAPSHOT` (root pom + modules + `dependencyManagement`). Release `3.1.21G` after verification and your approval. This **replaces** the earlier `NAMESPACES_PLAN.md` approach. bliki has no separate dump reader: `WikiXMLParser` stays unchanged, and dbnary reads the namespaces in its own indexer.
- **dbnary:** branch `feature/siteinfo-namespaces` from `develop`, with `bliki-core` at `3.1.21-SNAPSHOT`. It covers the wiring, dropping the alias loop and the Japanese fix.
- **Approvals:** pushes, merges and deploys each wait for your go-ahead.

## Verification
- **bliki:** `mvn package`, all green, with the new `NamespaceTest` cases.
- **dbnary:**
  - run `mvn install` for bliki, then run the dbnary tests;
  - re-extract the failing en.wikt pages (among, raven, kill, street) and check that the `Module:get IDs:134` errors go from 16 to 0;
  - spot-check fr.wikt (`Annexe:`, `Portail:`) and ja.wikt for regressions.
