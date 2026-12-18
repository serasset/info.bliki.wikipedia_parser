package info.bliki.wiki.namespaces;

import info.bliki.wiki.filter.Encoder;
import info.bliki.wiki.namespaces.Namespace.NamespaceValue;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * The namespace table of a wiki: every namespace, identified by its number,
 * with the names that resolve to it.
 *
 * <h2>Names, aliases and canonical name</h2>
 * Each namespace ({@link INamespaceValue}) has three kinds of names:
 * <ul>
 * <li><b>Primary name</b> ({@link INamespaceValue#getPrimaryText()}): the
 * name the wiki itself uses. Bliki writes it when it builds a title
 * ({@link INamespaceValue#makeFullPagename(String)}), and Scribunto exposes it
 * as <tt>mw.site.namespaces[id].name</tt>.</li>
 * <li><b>Aliases</b> ({@link INamespaceValue#getAliases()}): every other name
 * that resolves to the namespace. They are accepted when reading a title but
 * never written.</li>
 * <li><b>Canonical name</b> ({@link INamespaceValue#getCanonicalName()}): the
 * language independent name, i.e. the English name for core namespaces. It is
 * stable whatever the localisation or the site table, and Scribunto exposes it
 * as <tt>mw.site.namespaces[id].canonicalName</tt>. It normally also resolves,
 * as an alias, unless another namespace took that name.</li>
 * </ul>
 * {@link INamespaceValue#getTexts()} is the primary name followed by the
 * aliases. Lookups ({@link #getNamespace(String)}) accept all of these names,
 * ignoring case and treating <tt>'_'</tt> and <tt>' '</tt> alike. A name
 * belongs to at most one namespace.
 *
 * <h2>Example: namespace 10 on fr.wiktionary</h2>
 * <pre>
 * Namespace fr = Namespace.forSite(Locale.FRENCH, "frwiktionary");
 * fr.TEMPLATE.getPrimaryText();   // "Modèle"         (written in titles)
 * fr.TEMPLATE.getAliases();       // ["Template", "T"]
 * fr.TEMPLATE.getCanonicalName(); // "Template"
 * fr.getNamespace("template");    // fr.TEMPLATE
 * fr.TEMPLATE.makeFullPagename("X"); // "Modèle:X"
 * </pre>
 *
 * <h2>Example: namespace 100 (wiki specific)</h2>
 * <pre>
 * new Namespace().getNamespaceByNumber(100);       // Portal (en.wikipedia default)
 * Namespace en = Namespace.forSite(Locale.ENGLISH, "enwiktionary");
 * NamespaceValue ap = en.getNamespaceByNumber(100);
 * ap.getPrimaryText();        // "Appendix"
 * ap.getCanonicalName();      // "Appendix" (the site name: there is no English default)
 * en.getNamespace("Portal");  // null: the site table replaced the default
 * </pre>
 *
 * <h2>Layers</h2>
 * The table is built in this order; each layer can rename what the previous
 * ones defined:
 * <ol>
 * <li>canonical English names of the core namespaces (primary = canonical),
 * plus en.wikipedia defaults for some wiki specific ones (Portal, Draft, MOS);</li>
 * <li>localisation (<tt>Messages_xx</tt>): the localised name becomes primary,
 * English names stay as aliases;</li>
 * <li>site table ({@link #applySiteNamespaces(Map)}): the site name becomes
 * primary. Core namespaces keep their canonical name and previous names as
 * aliases; wiki specific namespaces are replaced entirely (the site name is
 * also their canonical name) and those absent from the table are removed;</li>
 * <li>code: {@link #define(int, String)}, {@link #remove(int)},
 * {@link INamespaceValue#setName(String)},
 * {@link INamespaceValue#addAlias(String)},
 * {@link INamespaceValue#setCanonicalName(String)}.</li>
 * </ol>
 *
 * @see <a href="https://www.mediawiki.org/wiki/Manual:Namespace#Built-in_namespaces">Mediawiki - Manual:Namespace</a>
 * @see <a href="https://www.mediawiki.org/wiki/Extension_default_namespaces">Extension default namespaces</a>
 * @see <a href="https://github.com/wikimedia/mediawiki-core/blob/master/includes/Defines.php">Defines.php</a>
 * @see <a href="https://en.wiktionary.org/wiki/Wiktionary:Namespace">Wiktionary namespaces</a>
 *
 */
public interface INamespace {
    /**
     * The core namespaces: those defined by the MediaWiki platform itself (see
     * Defines.php), plus the ones of extensions that became standard
     * (TimedMediaHandler, Scribunto). All other namespaces (Portal, Appendix,
     * Draft, Reconstruction...) are wiki specific: they are only identified by
     * their number and defined through {@link INamespace#define(int, String)}
     * or {@link INamespace#applySiteNamespaces(java.util.Map)}.
     */
    public enum NamespaceCode {
        /**
         * Alias for direct links to media files.
         */
        MEDIA_NAMESPACE_KEY(-2),

        /**
         * Holds special pages.
         */
        SPECIAL_NAMESPACE_KEY(-1),

        /**
         * "Real" content; articles. Has no prefix.
         */
        MAIN_NAMESPACE_KEY(0),

        /**
         * Talk pages of "Real" content
         */
        TALK_NAMESPACE_KEY(1),

        /**
         *
         */
        USER_NAMESPACE_KEY(2),

        /**
         * Talk pages for User Pages
         */
        USER_TALK_NAMESPACE_KEY(3),

        /**
         * Information about the wiki. Prefix is the same as $wgSitename of the PHP
         * installation.
         */
        PROJECT_NAMESPACE_KEY(4),

        /**
         *
         */
        PROJECT_TALK_NAMESPACE_KEY(5),

        /**
         * Media description pages.
         */
        FILE_NAMESPACE_KEY(6),
        FILE_TALK_NAMESPACE_KEY(7),

        /**
         * Site interface customisation. Protected.
         */
        MEDIAWIKI_NAMESPACE_KEY(8),

        /**
         *
         */
        MEDIAWIKI_TALK_NAMESPACE_KEY(9),

        /**
         * Template pages.
         */
        TEMPLATE_NAMESPACE_KEY(10),

        /**
         *
         */
        TEMPLATE_TALK_NAMESPACE_KEY(11),

        /**
         * Help pages.
         */
        HELP_NAMESPACE_KEY(12),

        /**
         *
         */
        HELP_TALK_NAMESPACE_KEY(13),

        /**
         * Category description pages.
         */
        CATEGORY_NAMESPACE_KEY(14),

        /**
         *
         */
        CATEGORY_TALK_NAMESPACE_KEY(15),

        TIMEDTEXT_NAMESPACE_KEY(710),      // NS_TIMEDTEXT
        TIMEDTEXT_TALK_NAMESPACE_KEY(711), // NS_TIMEDTEXT_TALK

        /**
         * Scribunto
         */
        MODULE_NAMESPACE_KEY(828),      // NS_MODULE
        MODULE_TALK_NAMESPACE_KEY(829); // NS_MODULE_TALK

        /**
         * The integer number code of this namespace.
         */
        public final Integer code;
        private NamespaceCode(Integer code) {
            this.code = code;
        }

        /**
         * Which namespaces should support subpages?
         * See Language.php for a list of namespaces.
         * @see $wgNamespacesWithSubpages
         */
        private static final EnumSet<NamespaceCode> wgNamespacesWithSubpages = EnumSet.of(
            TALK_NAMESPACE_KEY,
            USER_NAMESPACE_KEY,
            USER_TALK_NAMESPACE_KEY,
            PROJECT_NAMESPACE_KEY,
            PROJECT_TALK_NAMESPACE_KEY,
            FILE_TALK_NAMESPACE_KEY,
            MEDIAWIKI_NAMESPACE_KEY,
            MEDIAWIKI_TALK_NAMESPACE_KEY,
            TEMPLATE_TALK_NAMESPACE_KEY,
            HELP_NAMESPACE_KEY,
            HELP_TALK_NAMESPACE_KEY,
            CATEGORY_TALK_NAMESPACE_KEY
        );

        public boolean hasSubpages() {
            return wgNamespacesWithSubpages.contains(this);
        }

        /**
         * @return the core namespace with the given number or <tt>null</tt> if
         *         the number is not a core namespace
         */
        public static NamespaceCode fromNumber(int number) {
            for (NamespaceCode c : values()) {
                if (c.code == number) {
                    return c;
                }
            }
            return null;
        }
    }

    /**
     * Interface for all namespace constants.
     *
     * @author Nico Kruber, kruber@zib.de
     */
    public interface INamespaceValue {

        /**
         * @return the namespace number (always defined)
         */
        int getId();

        /**
         * @return the core namespace code of this namespace, or <tt>null</tt>
         *         for wiki specific namespaces (use {@link #getId()} instead)
         */
        NamespaceCode getCode();

        /**
         * Sets the primary name of this namespace (the one written in titles).
         * The previous primary name becomes an alias. If the name belongs to
         * another namespace, it is taken from it. The canonical name is not
         * changed, unless the namespace had none.
         * <pre>
         * ns.TEMPLATE.setName("Modèle");
         * // primary "Modèle", aliases ["Template", "T"], canonical "Template"
         * </pre>
         */
        void setName(String name);

        /**
         * Redefines the canonical (language independent) name of this
         * namespace. The name is also added as an alias, unless it already
         * belongs to a namespace. The primary name is not changed.
         * <pre>
         * // en.wiktionary: 100 is "Appendix"
         * appendix.setCanonicalName("Portal");
         * // primary "Appendix", canonical "Portal", "Portal:X" resolves to 100
         * </pre>
         */
        void setCanonicalName(String canonicalName);

        /**
         * @return every name except the primary one, i.e. names accepted when
         *         reading a title but never written (MediaWiki's "aliases").
         *         May contain the canonical name, e.g. <tt>["Template", "T"]</tt>
         *         for primary <tt>"Modèle"</tt>.
         */
        List<String> getAliases();

        /** Overrides the default value of {@link #isContent()}. */
        void setContent(boolean content);

        /** Overrides the default value of {@link #hasSubpages()}. */
        void setSubpages(boolean subpages);

        /** Overrides the default value of {@link #isCapitalized()}. */
        void setCapitalized(boolean capitalized);

        /**
         * Replaces all names of this namespace: the first becomes the primary
         * name, the others aliases. Previous names, English ones included, no
         * longer resolve; the canonical name is not changed. Prefer
         * {@link #setName(String)}, which keeps them.
         *
         * @param aliases
         *            all names for the namespace, primary first
         */
        void setTexts(String... aliases);

        /**
         * Adds a name that resolves to this namespace without being written.
         * Does nothing if the name already belongs to a namespace (this one or
         * another): unlike {@link #setName(String)}, it never takes a name.
         * <pre>
         * appendix.addAlias("AP"); // "AP:X" resolves to Appendix:X
         * </pre>
         *
         * @param alias
         *            the alias
         */
        void addAlias(String alias);

        /**
         * @return the primary name, i.e. the first value of {@link #getTexts()}:
         *         the name the wiki uses and that bliki writes in titles, e.g.
         *         <tt>"Modèle"</tt> on fr.wiktionary, <tt>"Wiktionary"</tt> for
         *         namespace 4 on en.wiktionary, <tt>""</tt> for the main namespace
         */
        String getPrimaryText();

        /**
         * @return the canonical name: the English name for core namespaces
         *         (<tt>"Template"</tt>, <tt>"Project"</tt>), whatever the
         *         localisation or site table; for wiki specific namespaces, the
         *         first name they were defined with (e.g. the site name
         *         <tt>"Appendix"</tt>) unless {@link #setCanonicalName(String)}
         *         changed it. It may differ from {@link #getPrimaryText()}.
         */
        String getCanonicalName();

        /**
         * @return all names that resolve to this namespace in this order: the
         *         primary name, then the aliases
         */
        List<String> getTexts();

        /**
         * @return the associated talk namespace (may be <tt>null</tt>)
         */
        NamespaceValue getTalkspace();

        /**
         * @return the associated content namespace
         */
        NamespaceValue getContentspace();

        /**
         * Get the associated namespace.
         * For talk namespaces, returns the subject (non-talk) namespace
         * For subject (non-talk) namespaces, returns the talk namespace
         *
         * @return int or null if no associated namespace could be found
         */
        NamespaceValue getAssociatedspace();

        /**
         * Prepends the namespace to the given pagename and returns the full
         * name with a separation character between a (non-empty) namespace and
         * the page name.
         *
         * @param pageName
         *            the page name without a namespace, e.g. &quot;Test&quot;
         *
         * @return the full page name, e.g. &quot;Template:Test&quot;
         */
        String makeFullPagename(String pageName);

        /**
         * Checks whether the namespace is a namespace of the given type.
         *
         * @param code
         *            the code
         *
         * @return <tt>true</tt> if the namespace is of the given code,
         *         <tt>false</tt> otherwise
         */
        boolean isType(NamespaceCode code);

        /**
         * Does the namespace allow subpages?
         */
        boolean hasSubpages();

        /**
         * Does the namespace (potentially) have different aliases for different
         * genders. Not all languages make a distinction here.
         */
        boolean hasGenderDistinction();

        /**
         * Is the namespace first-letter capitalized?
         */
        boolean isCapitalized();

        /**
         * Does this namespace contain content, for the purposes of calculating
         * statistics, etc?
         */
        boolean isContent();

        /**
         * It possible to use pages from this namespace as template?
         */
        boolean isIncludable();

        /**
         * Can pages in the given namespace be moved?
         */
        boolean isMovable();

        /**
         * Is the given namespace is a subject (non-talk) namespace?
         */
        boolean isSubject();

        /**
         * Is the given namespace a talk namespace?
         */
        boolean isTalk();
    }
    /**
     * Get the &quot;Media&quot; namespace for the current language.
     *
     * @return the namespace
     */
    public INamespaceValue getMedia();

    /**
     * Get the &quot;Special&quot; namespace for the current language.
     *
     * @return the namespace
     */
    public INamespaceValue getSpecial();

    /**
     * The main namespace for the current language.
     *
     * @return the namespace
     */
    public INamespaceValue getMain();

    /**
     * The &quot;Talk&quot; namespace for the current language.
     *
     * @return the namespace
     */
    public INamespaceValue getTalk();

    /**
     * The &quot;User&quot; namespace for the current language.
     *
     * @return the namespace
     */
    public INamespaceValue getUser();

    /**
     * The &quot;User talk&quot; namespace for the current language.
     *
     * @return the namespace
     */
    public INamespaceValue getUser_talk();

    /**
     * The &quot;Meta&quot; namespace for the current language.
     *
     * @return the namespace
     */
    public INamespaceValue getProject();

    /**
     * The &quot;Meta talk&quot; namespace for the current language.
     *
     * @return the namespace
     */
    public INamespaceValue getProject_talk();

    /**
     * The &quot;File&quot; namespace for the current language.
     *
     * @return the namespace
     */
    public INamespaceValue getImage();

    /**
     * The &quot;File talk&quot; namespace for the current language.
     *
     * @return the namespace
     */
    public INamespaceValue getImage_talk();

    /**
     * The &quot;MediaWiki&quot; namespace for the current language.
     *
     * @return the namespace
     */
    public INamespaceValue getMediaWiki();

    /**
     * The &quot;MediaWiki talk&quot; namespace for the current language.
     *
     * @return the namespace
     */
    public INamespaceValue getMediaWiki_talk();

    /**
     * The &quot;Module&quot; namespace for the current language.
     *
     * @return the namespace
     */
    public INamespaceValue getModule();

    /**
     * The &quot;Template&quot; namespace for the current language.
     *
     * @return the namespace
     */
    public INamespaceValue getTemplate();

    /**
     * The &quot;Template talk&quot; namespace for the current language.
     *
     * @return the namespace
     */
    public INamespaceValue getTemplate_talk();

    /**
     * The &quot;Help&quot; namespace for the current language.
     *
     * @return the namespace
     */
    public INamespaceValue getHelp();

    /**
     * The &quot;Help talk&quot; namespace for the current language.
     *
     * @return the namespace
     */
    public INamespaceValue getHelp_talk();

    /**
     * The &quot;Category&quot; namespace for the current language.
     *
     * @return the namespace
     */
    public INamespaceValue getCategory();

    /**
     * The &quot;Category talk&quot; namespace for the current language.
     */
    public INamespaceValue getCategory_talk();

    /**
     * @return namespace 100, which is wiki specific (Portal, Appendix, Annexe...)
     * @deprecated use {@link #getNamespaceByNumber(int)}; may be <tt>null</tt>
     */
    @Deprecated
    public INamespaceValue getPortal();

    /**
     * @return namespace 101
     * @deprecated use {@link #getNamespaceByNumber(int)}; may be <tt>null</tt>
     */
    @Deprecated
    public INamespaceValue getPortal_talk();

    /**
     * Checks whether the given string is a valid namespace of the given type.
     *
     * @param namespace
     *            the potential namespace string
     * @param code
     *            the code
     *
     * @return <tt>true</tt> if the given namespace is of the given code,
     *         <tt>false</tt> otherwise
     */
    public abstract boolean isNamespace(String namespace, NamespaceCode code);

    /**
     * Checks whether the given namespace is a namespace of the given type.
     *
     * @param namespace
     *            the namespace
     * @param code
     *            the code
     *
     * @return <tt>true</tt> if the given namespace is of the given code,
     *         <tt>false</tt> otherwise
     */
    public abstract boolean isNamespace(INamespaceValue namespace, NamespaceCode code);

    public INamespaceValue getNamespace(String namespace);

    public INamespaceValue getNamespaceByNumber(NamespaceCode numberCode);
    public INamespaceValue getNamespaceByNumber(int numberCode);

    public ResourceBundle getResourceBundle();

    /**
     * @return all namespaces of this wiki, sorted by number
     */
    public Collection<? extends INamespaceValue> getNamespaces();

    /**
     * Creates the namespace with the given number, or renames it if it exists
     * (see {@link INamespaceValue#setName(String)}). Creating a subject
     * namespace (even number) also creates its talk namespace, named
     * <tt>name + "_talk"</tt>, if it does not exist yet.
     *
     * @return the namespace
     */
    public INamespaceValue define(int id, String name);

    /**
     * Same as {@link #define(int, String)}, and sets the canonical name.
     */
    public INamespaceValue define(int id, String name, String canonicalName);

    /**
     * Removes the namespace with the given number and all its names.
     */
    public void remove(int id);

    /**
     * Applies the namespace table of a wiki (e.g. from the
     * <tt>&lt;siteinfo&gt;</tt> of a dump): each local name becomes the primary
     * name of its namespace, previous names stay as aliases, unknown numbers
     * are created and wiki specific namespaces (not core) that are absent
     * from the table are removed.
     *
     * @param localNames namespace number to local name
     */
    public void applySiteNamespaces(Map<Integer, String> localNames);

    /**
     * Get the Talk namespace.
     *
     * @param namespace
     *          the namespace
     * @return the talk namespace for the given namespace or <tt>null</tt> if the
     *         namespace is invalid or there is no talk namespace
     *
     * @see #getContentspace(String)
     */
    public INamespaceValue getTalkspace(String namespace);

    /**
     * Gets the content namespace for a given (talk) namespace.
     *
     * @param talkNamespace
     *          the namespace, potentially a talkspace
     *
     * @return the content namespace or <tt>null</tt>
     *
     * @see #getTalkspace(String)
     */
    public INamespaceValue getContentspace(String talkNamespace);

    /**
     * Splits the given full title into its namespace and page title components
     * and normalises both components using
     * {@link Encoder#normaliseTitle(String, boolean, char, boolean)}. Assumes
     * <tt>underScoreIsWhitespace</tt>, uses a space as <tt>whiteSpaceChar</tt>
     * and capitalises the first character.
     *
     * @param fullTitle
     *            the (full) title including a namespace (if present)
     *
     * @return a 2-element array with the raw namespace string (index 0) and the
     *         page title (index 1)
     * @see #splitNsTitle(String, boolean, char, boolean)
     */
    public abstract String[] splitNsTitle(String fullTitle);

    /**
     * Splits the given full title into its namespace and page title components
     * and normalises both components using
     * {@link Encoder#normaliseTitle(String, boolean, char, boolean)}.
     *
     * @param fullTitle
     *            the (full) title including a namespace (if present)
     * @param underScoreIsWhitespace
     *            whether '_' should be seen as whitespace or not
     * @param whiteSpaceChar
     *            the character to replace whitespace with
     * @param firstCharacterAsUpperCase
     *          if <code>true</code> convert the first of the title to upper case
     *
     * @return a 2-element array with the raw namespace string (index 0) and the
     *         page title (index 1)
     */
    public abstract String[] splitNsTitle(String fullTitle,
            boolean underScoreIsWhitespace, char whiteSpaceChar,
            boolean firstCharacterAsUpperCase);
}
