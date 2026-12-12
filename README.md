> The Java Wikipedia API (Bliki engine)
> is a parser library for converting
> Wikipedia wikitext notation to HTML.

[![Build Status](https://travis-ci.org/axkr/info.bliki.wikipedia_parser.svg?branch=master)](https://travis-ci.org/axkr/info.bliki.wikipedia_parser)
[![codecov.io](https://codecov.io/github/axkr/info.bliki.wikipedia_parser/coverage.svg?branch=master)](https://codecov.io/github/axkr/info.bliki.wikipedia_parser?branch=master)

## Installation from source

    $ mvn install -DskipTests

## The `bliki-core` module

### Objectives

`bliki-core` is the engine. It provides:

* **Wikitext rendering:** turn MediaWiki markup into HTML, plain text or PDF,
  with templates expanded the way MediaWiki would expand them.
* **MediaWiki compatibility:** parser functions (`{{#if:}}`, `{{#switch:}}`,
  `{{#expr:}}`, `{{#time:}}`…), magic words, namespaces, interwiki links and
  Lua modules (`{{#invoke:}}` through Scribunto). Without these, pages from
  Wikipedia or Wiktionary don't render correctly.
* **Dump processing:** stream articles out of the big MediaWiki XML dumps.
* **Online access:** a small client for the MediaWiki `api.php`.
* **HTML to wikitext:** convert HTML back into wiki markup.

### How rendering works

Rendering takes two passes, both driven by an `IWikiModel`:

1. **Template pass** (`wiki.filter.TemplateParser`). Strips comments and
   handles `<noinclude>`/`<includeonly>`. Expands `{{template}}` calls,
   `{{{parameters}}}` and parser functions, recursing until only plain
   wikitext is left. The model supplies template and module source through
   `getRawWikiContent()`. Override it to read pages from a dump, a database
   or the API.
2. **Wikitext pass** (`wiki.filter.WikipediaParser` / `WikipediaScanner`).
   Tokenizes the expanded text into a tree of tag nodes (`TagStack` of
   `WikiTagNode`/`HTMLTag`): headings, lists, tables, links, bold/italic,
   `<ref>` and so on.
3. **Output.** An `ITextConverter` walks that tree and writes HTML
   (`HTMLConverter`), plain text (`PlainTextConverter`) or PDF-ready XHTML
   (`PDFConverter`).

The default model is `WikiModel` (via `AbstractWikiModel`). Applications
subclass it to resolve links, images, categories and template sources for
their own wiki. `Configuration` holds the shared registries: tags, template
functions and interwiki mappings.

```java
WikiModel model = new WikiModel("${image}", "${title}");
String html = model.render("This is a '''bold''' [[link]].");
```

### Main packages (`info.bliki.*`)

| Package | Role |
|---|---|
| `wiki.model` | `IWikiModel`, `AbstractWikiModel`, `WikiModel`, `Configuration`: the rendering context and extension points (links, images, categories, TOC, references, semantic attributes). |
| `wiki.filter` | The parsers (`TemplateParser`, `WikipediaParser`, `WikipediaScanner`, `WikipediaPreTagParser`), table and list structures (`WPTable`, `WPList`), output converters, `MagicWord`, `ParsedPageName`. |
| `wiki.template` | Built-in parser functions (`If`, `Ifeq`, `Switch`, `Expr`, `Time`, `Formatnum`, `Plural`, `Padleft`, `Subst`/`Safesubst`, `UC`/`LC`…), implementing `ITemplateFunction`. |
| `wiki.template.expr` | Parser, AST and evaluator for `{{#expr:}}` / `{{#ifexpr:}}` (operators are defined in `operators.txt`). |
| `wiki.template.dates` | PHP-compatible date handling for `{{#time:}}` (`PHPDate`, `StringToTime`). |
| `wiki.template.namedargs`, `wiki.template.extension` | Base classes for named-argument functions, plus extra non-MediaWiki macros. |
| `wiki.tags` | The tag node types for wiki and HTML elements (`WPTag`, `HTMLTag`, `RefTag`, `ReferencesTag`, `NowikiTag`, `PreTag`, `MathTag`, `SourceTag`, `TableOfContentTag`…). |
| `wiki.tags.util` | `TagStack`, `WikiTagNode` and the attribute model used by the parsed tree. |
| `wiki.tags.code` | Syntax highlighting for `<source>` (Java, Python, PHP, SQL, XML, JS, C#, Groovy, ABAP). |
| `wiki.namespaces` | `INamespace`/`Namespace`: localized namespace names and their aliases. |
| `wiki.dump` | Streaming SAX reader for XML dumps (`WikiXMLParser`, `IArticleFilter`, `WikiArticle`, `Siteinfo`). |
| `extensions.scribunto` | `{{#invoke:}}` support. `Invoke` and `Frame` implement the template side. `ScribuntoLuaEngine` runs modules on LuaJ, and `engine.lua.interfaces.Mw*` are Java ports of the Scribunto `mw.*` libraries (`mw.title`, `mw.text`, `mw.ustring`, `mw.language`, `mw.site`, `mw.uri`, `mw.html`, `mw.message`, `mw.hash`). |
| `api`, `api.query` | MediaWiki API client (`Connector`, `User`, `Page`, `RequestBuilder`, plus query, parse, edit and search requests). |
| `html`, `html.wikipedia` | HTML to wikitext (`HTML2WikiConverter`, `ToWikipedia`). |
| `htmlcleaner` | Embedded, adapted copy of HtmlCleaner: cleans up malformed HTML before conversion and serializes the result. |
| `commons.validator.routines` | Embedded e-mail, domain, IP and regex validators, used for link detection. |
| root | `Messages` (i18n, see `Messages_*.properties`). |
| `wiki` | `BlikiConverter` (a small Swing tool for trying conversions by hand). |

### Resources and sources outside Java

* `src/main/resources`: i18n messages, `interwiki.properties`,
  `operators.txt` and `mw.title.reusable.lua`.
* `src/main/scribunto`: a git **submodule** holding upstream MediaWiki
  Scribunto. Its Lua libraries (`includes/Engines/LuaCommon/lualib`) are
  packaged as classpath resources, and its Lua unit tests are used as test
  resources. Check out with `git submodule update --init` before building.
* `src/main/php`: a helper script that regenerates `interwiki.properties`.

### Dependencies

LuaJ (`luaj-jse`, for Scribunto), Apache HttpClient (for the API),
commons-text and commons-compress (to read compressed dumps), and SLF4J.

## Links

  * [Wiki][]

[Wiki]: https://github.com/axkr/info.bliki.wikipedia_parser/wiki
