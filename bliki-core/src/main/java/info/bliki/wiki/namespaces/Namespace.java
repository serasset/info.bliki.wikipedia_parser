package info.bliki.wiki.namespaces;

import info.bliki.Messages;
import info.bliki.wiki.filter.Encoder;

import javax.annotation.Nullable;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.ResourceBundle;
import java.util.TreeMap;

import static info.bliki.wiki.namespaces.INamespace.NamespaceCode.*;
import static java.lang.String.CASE_INSENSITIVE_ORDER;

/**
 * Mediawiki Namespaces.
 * @see <a href="https://www.mediawiki.org/wiki/Manual:Namespace#Built-in_namespaces"> Mediawiki - Manual:Namespace</a>
 */
public class Namespace implements INamespace {
    /**
     * Maps namespaces case-insensitively to their according
     * {@link NamespaceValue} objects.
     */
    private final Map<String, NamespaceValue> TEXT_TO_NAMESPACE_MAP = new TreeMap<>(CASE_INSENSITIVE_ORDER);
    private final Map<Integer, NamespaceValue> namespaceMap = new TreeMap<>();

    /**
     * The "Media" namespace for the current language.
     */
    public final NamespaceValue MEDIA = new NamespaceValue(MEDIA_NAMESPACE_KEY, "Media");
    /**
     * The "Special" namespace for the current language.
     */
    public final NamespaceValue SPECIAL = new NamespaceValue(SPECIAL_NAMESPACE_KEY, "Special");
    /**
     * The "Talk" namespace for the current language.
     */
    public final NamespaceValue TALK = new NamespaceValue(TALK_NAMESPACE_KEY, "Talk");
    /**
     * The main namespace for the current language.
     */
    public final NamespaceValue MAIN = new NamespaceValue(MAIN_NAMESPACE_KEY, "");
    /**
     * The "User talk" namespace for the current language.
     */
    public final NamespaceValue USER_TALK = new NamespaceValue(USER_TALK_NAMESPACE_KEY, "User_talk");
    /**
     * The "User" namespace for the current language.
     */
    public final NamespaceValue USER = new NamespaceValue(USER_NAMESPACE_KEY, "User");
    /**
     * The "Meta talk" namespace for the current language.
     */
    public final NamespaceValue PROJECT_TALK = new NamespaceValue(PROJECT_TALK_NAMESPACE_KEY, "Project_talk");
    /**
     * The "Meta" namespace for the current language.
     */
    public final NamespaceValue PROJECT = new NamespaceValue(PROJECT_NAMESPACE_KEY, "Project");

    /**
     * NS_IMAGE and NS_IMAGE_TALK are the pre-v1.14 names for NS_FILE and
     * NS_FILE_TALK respectively, and are kept for compatibility.
     */
    public final NamespaceValue IMAGE_TALK = new NamespaceValue(FILE_TALK_NAMESPACE_KEY,  "File_talk", "Image_talk");
    public final NamespaceValue IMAGE = new NamespaceValue(FILE_NAMESPACE_KEY, "File", "Image");
    /**
     * The "MediaWiki talk" namespace for the current language.
     */
    public final NamespaceValue MEDIAWIKI_TALK = new NamespaceValue(MEDIAWIKI_TALK_NAMESPACE_KEY,  "MediaWiki_talk");
    /**
     * The "MediaWiki" namespace for the current language.
     */
    public final NamespaceValue MEDIAWIKI = new NamespaceValue(MEDIAWIKI_NAMESPACE_KEY, "MediaWiki");

    /**
     * The "Module talk" namespace for the current language.
     */
    public final NamespaceValue MODULE_TALK = new NamespaceValue(MODULE_TALK_NAMESPACE_KEY, "Module_talk");

    /**
     * The "Module" namespace for the current language.
     */
    public final NamespaceValue MODULE = new NamespaceValue(MODULE_NAMESPACE_KEY, "Module", "MOD");
    /**
     * The "Template talk" namespace for the current language.
     */
    public final NamespaceValue TEMPLATE_TALK = new NamespaceValue(TEMPLATE_TALK_NAMESPACE_KEY, "Template_talk");
    /**
     * The "Template" namespace for the current language.
     */
    public final NamespaceValue TEMPLATE = new NamespaceValue(TEMPLATE_NAMESPACE_KEY, "Template", "T");

    /**
     * The "Help talk" namespace for the current language.
     */
    public final NamespaceValue HELP_TALK = new NamespaceValue(HELP_TALK_NAMESPACE_KEY,  "Help_talk");
    /**
     * The "Help" namespace for the current language.
     */
    public final NamespaceValue HELP = new NamespaceValue(HELP_NAMESPACE_KEY, "Help");
    /**
     * The "Category talk" namespace for the current language.
     */
    public final NamespaceValue CATEGORY_TALK = new NamespaceValue(CATEGORY_TALK_NAMESPACE_KEY, "Category_talk");
    /**
     * The "Category" namespace for the current language.
     */
    public final NamespaceValue CATEGORY = new NamespaceValue(CATEGORY_NAMESPACE_KEY, "Category", "CAT");
    public final NamespaceValue TIMEDTEXT_TALK = new NamespaceValue(TIMEDTEXT_TALK_NAMESPACE_KEY, "TimedText_talk");
    public final NamespaceValue TIMEDTEXT = new NamespaceValue(TIMEDTEXT_NAMESPACE_KEY, "TimedText");

    protected ResourceBundle fResourceBundle, fResourceBundleEn;

    /**
     * Creates the namespace table with the core namespaces and the default
     * (en.wikipedia) wiki specific ones, without localisation.
     */
    public Namespace() {
        this((ResourceBundle) null);
    }

    public Namespace(Locale locale) {
        this(Messages.getResourceBundle(locale));
    }

    public Namespace(ResourceBundle resourceBundle) {
        fResourceBundle = resourceBundle;
        fResourceBundleEn = Messages.getResourceBundle(Locale.ENGLISH);
        initializeNamespaces();
    }

    /**
     * Loads a site profile, a classpath resource
     * <tt>info/bliki/wiki/namespaces/&lt;profile&gt;.properties</tt> that maps
     * namespace numbers to local names (e.g. <tt>enwiktionary</tt>).
     *
     * @throws IllegalArgumentException if the profile does not exist
     */
    public static Map<Integer, String> siteProfile(String profile) {
        Properties props = new Properties();
        try (InputStream in = Namespace.class.getResourceAsStream(profile + ".properties")) {
            if (in == null) {
                throw new IllegalArgumentException("unknown namespace profile: " + profile);
            }
            props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalArgumentException("cannot read namespace profile: " + profile, e);
        }
        Map<Integer, String> names = new TreeMap<>();
        for (String key : props.stringPropertyNames()) {
            names.put(Integer.valueOf(key.trim()), props.getProperty(key).trim());
        }
        return names;
    }

    /**
     * @return a namespace table for the given locale with the given site
     *         profile applied (see {@link #siteProfile(String)})
     */
    public static Namespace forSite(Locale locale, String profile) {
        Namespace namespace = new Namespace(locale);
        namespace.applySiteNamespaces(siteProfile(profile));
        return namespace;
    }

    @Override
    public boolean isNamespace(String namespace, NamespaceCode code) {
        NamespaceValue nsVal = getNamespace(namespace);
        return nsVal != null && isNamespace(nsVal, code);
    }

    @Override
    public boolean isNamespace(INamespaceValue namespace, NamespaceCode code) {
        return namespace != null && namespace.isType(code);
    }

    @Override @Nullable
    public NamespaceValue getNamespace(String namespace) {
        return TEXT_TO_NAMESPACE_MAP.get(namespace);
    }

    @Override
    public NamespaceValue getNamespaceByNumber(NamespaceCode numberCode) {
        return getNamespaceByNumber(numberCode.code);
    }

    @Override @Nullable
    public NamespaceValue getNamespaceByNumber(int numberCode) {
        return namespaceMap.get(numberCode);
    }

    @Override
    public ResourceBundle getResourceBundle() {
        return fResourceBundle;
    }

    @Override
    public Collection<NamespaceValue> getNamespaces() {
        return Collections.unmodifiableCollection(namespaceMap.values());
    }

    @Override
    public NamespaceValue define(int id, String name) {
        NamespaceValue ns = namespaceMap.get(id);
        if (ns == null) {
            ns = new NamespaceValue(id);
        }
        ns.setName(name);
        if (id >= 0 && id % 2 == 0 && !namespaceMap.containsKey(id + 1)) {
            new NamespaceValue(id + 1).setName(name + "_talk");
        }
        return ns;
    }

    @Override
    public NamespaceValue define(int id, String name, String canonicalName) {
        NamespaceValue ns = define(id, name);
        ns.setCanonicalName(canonicalName);
        return ns;
    }

    @Override
    public void remove(int id) {
        NamespaceValue ns = namespaceMap.remove(id);
        if (ns != null) {
            ns.unmapTexts();
        }
    }

    @Override
    public void applySiteNamespaces(Map<Integer, String> localNames) {
        for (Map.Entry<Integer, String> e : new TreeMap<>(localNames).entrySet()) {
            int id = e.getKey();
            String name = e.getValue() == null ? "" : e.getValue();
            if (id == MAIN_NAMESPACE_KEY.code) {
                continue;
            }
            NamespaceValue ns = namespaceMap.get(id);
            if (ns == null || ns.getCode() == null) {
                // wiki specific namespace: the site names replace the default
                // ones, and the local name is the canonical name
                remove(id);
                ns = new NamespaceValue(id);
                ns.setName(name);
            } else {
                // core namespace: keep the canonical and localised names as aliases
                ns.setName(name);
            }
        }
        for (NamespaceValue ns : new ArrayList<>(namespaceMap.values())) {
            if (ns.getCode() == null && !localNames.containsKey(ns.getId())) {
                remove(ns.getId());
            }
        }
    }

    private void extractFromResource(ResourceBundle resourceBundle,
            String ns1Id, String ns2Id, int id, boolean localised) {
        NamespaceValue namespace = getNamespaceByNumber(id);
        if (namespace == null) {
            return;
        }
        String ns1 = Messages.getString(resourceBundle, ns1Id, null);
        if (ns1 != null) {
            String ns2 = Messages.getString(resourceBundle, ns2Id, null);
            if (localised) {
                namespace.setName(ns1);
            } else {
                namespace.addAlias(ns1);
            }
            if (ns2 != null) {
                namespace.addAlias(ns2);
            }
        }
    }

    /**
     * Reads the namespace names of a resource bundle (<tt>wiki.api.*</tt>
     * keys). Localised names become the primary names, the previous ones stay
     * as aliases.
     */
    protected void extractFromResource(ResourceBundle resource, boolean localised) {
        if (resource == null) {
            return;
        }
        extractFromResource(resource, Messages.WIKI_API_MEDIA1,         Messages.WIKI_API_MEDIA2, MEDIA_NAMESPACE_KEY.code, localised);
        extractFromResource(resource, Messages.WIKI_API_SPECIAL1,       Messages.WIKI_API_SPECIAL2, SPECIAL_NAMESPACE_KEY.code, localised);
        extractFromResource(resource, Messages.WIKI_API_TALK1,          Messages.WIKI_API_TALK2, TALK_NAMESPACE_KEY.code, localised);
        extractFromResource(resource, Messages.WIKI_API_USER1,          Messages.WIKI_API_USER2, USER_NAMESPACE_KEY.code, localised);
        extractFromResource(resource, Messages.WIKI_API_USERTALK1,      Messages.WIKI_API_USERTALK2, USER_TALK_NAMESPACE_KEY.code, localised);
        extractFromResource(resource, Messages.WIKI_API_META1,          Messages.WIKI_API_META2, PROJECT_NAMESPACE_KEY.code, localised);
        extractFromResource(resource, Messages.WIKI_API_METATALK1,      Messages.WIKI_API_METATALK2, PROJECT_TALK_NAMESPACE_KEY.code, localised);
        extractFromResource(resource, Messages.WIKI_API_IMAGE1,         Messages.WIKI_API_IMAGE2, FILE_NAMESPACE_KEY.code, localised);
        extractFromResource(resource, Messages.WIKI_API_IMAGETALK1,     Messages.WIKI_API_IMAGETALK2, FILE_TALK_NAMESPACE_KEY.code, localised);
        extractFromResource(resource, Messages.WIKI_API_MEDIAWIKI1,     Messages.WIKI_API_MEDIAWIKI2, MEDIAWIKI_NAMESPACE_KEY.code, localised);
        extractFromResource(resource, Messages.WIKI_API_MEDIAWIKITALK1, Messages.WIKI_API_MEDIAWIKITALK2, MEDIAWIKI_TALK_NAMESPACE_KEY.code, localised);
        extractFromResource(resource, Messages.WIKI_API_TEMPLATE1,      Messages.WIKI_API_TEMPLATE2, TEMPLATE_NAMESPACE_KEY.code, localised);
        extractFromResource(resource, Messages.WIKI_API_TEMPLATETALK1,  Messages.WIKI_API_TEMPLATETALK2, TEMPLATE_TALK_NAMESPACE_KEY.code, localised);
        extractFromResource(resource, Messages.WIKI_API_HELP1,          Messages.WIKI_API_HELP2, HELP_NAMESPACE_KEY.code, localised);
        extractFromResource(resource, Messages.WIKI_API_HELPTALK1,      Messages.WIKI_API_HELPTALK2, HELP_TALK_NAMESPACE_KEY.code, localised);
        extractFromResource(resource, Messages.WIKI_API_CATEGORY1,      Messages.WIKI_API_CATEGORY2, CATEGORY_NAMESPACE_KEY.code, localised);
        extractFromResource(resource, Messages.WIKI_API_CATEGORYTALK1,  Messages.WIKI_API_CATEGORYTALK2, CATEGORY_TALK_NAMESPACE_KEY.code, localised);
        extractFromResource(resource, Messages.WIKI_API_PORTAL1,        Messages.WIKI_API_PORTAL2, 100, localised);
        extractFromResource(resource, Messages.WIKI_API_PORTALTALK1,    Messages.WIKI_API_PORTALTALK2, 101, localised);
        extractFromResource(resource, Messages.WIKI_API_MODULE1,        Messages.WIKI_API_MODULE2, MODULE_NAMESPACE_KEY.code, localised);
        extractFromResource(resource, Messages.WIKI_API_MODULETALK1,    Messages.WIKI_API_MODULETALK2, MODULE_TALK_NAMESPACE_KEY.code, localised);
    }

    /**
     * Layers 2 (default wiki specific namespaces) and 3 (localisation); layer
     * 1 (core canonical names) is done by the field initialisers.
     */
    private void initializeNamespaces() {
        // Defaults for wiki specific namespaces: the en.wikipedia ones.
        define(100, "Portal");
        define(118, "Draft");
        define(126, "MOS");

        // Standard shortcuts, see
        // https://en.wikipedia.org/wiki/Wikipedia:Namespace#Aliases
        PROJECT.addAlias("WP");
        PROJECT_TALK.addAlias("WT");
        CATEGORY.addAlias("CAT");
        MODULE.addAlias("MOD");
        TEMPLATE.addAlias("T");

        extractFromResource(fResourceBundle, true);
        extractFromResource(fResourceBundleEn, false);
    }

    @Override
    public NamespaceValue getTalkspace(String namespace) {
        NamespaceValue nsVal = getNamespace(namespace);
        if (nsVal != null) {
            return nsVal.getTalkspace();
        }
        return null;
    }

    @Override
    public NamespaceValue getContentspace(String talkNamespace) {
        NamespaceValue nsVal = getNamespace(talkNamespace);
        if (nsVal != null) {
            return nsVal.getContentspace();
        }
        return null;
    }

    @Override
    public INamespaceValue getMedia() {
        return MEDIA;
    }

    @Override
    public INamespaceValue getSpecial() {
        return SPECIAL;
    }

    @Override
    public INamespaceValue getMain() {
        return MAIN;
    }

    @Override
    public INamespaceValue getTalk() {
        return TALK;
    }

    @Override
    public INamespaceValue getUser() {
        return USER;
    }

    @Override
    public INamespaceValue getUser_talk() {
        return USER_TALK;
    }

    @Override
    public INamespaceValue getProject() { return PROJECT; }

    @Override
    public INamespaceValue getProject_talk() {
        return PROJECT_TALK;
    }

    @Override
    public INamespaceValue getImage() {
        return IMAGE;
    }

    @Override
    public INamespaceValue getImage_talk() {
        return IMAGE_TALK;
    }

    @Override
    public INamespaceValue getMediaWiki() {
        return MEDIAWIKI;
    }

    @Override
    public INamespaceValue getMediaWiki_talk() {
        return MEDIAWIKI_TALK;
    }

    @Override
    public INamespaceValue getModule() {
        return MODULE;
    }

    @Override
    public INamespaceValue getTemplate() {
        return TEMPLATE;
    }

    @Override
    public INamespaceValue getTemplate_talk() {
        return TEMPLATE_TALK;
    }

    @Override
    public INamespaceValue getHelp() {
        return HELP;
    }

    @Override
    public INamespaceValue getHelp_talk() {
        return HELP_TALK;
    }

    @Override
    public INamespaceValue getCategory() {
        return CATEGORY;
    }

    @Override
    public INamespaceValue getCategory_talk() {
        return CATEGORY_TALK;
    }

    @Override @Deprecated
    public INamespaceValue getPortal() {
        return getNamespaceByNumber(100);
    }

    @Override @Deprecated
    public INamespaceValue getPortal_talk() {
        return getNamespaceByNumber(101);
    }

    @Override
    public String[] splitNsTitle(String fullTitle) {
        return splitNsTitle(fullTitle, true, ' ', true);
    }

    @Override
    public String[] splitNsTitle(String fullTitle,
            boolean underScoreIsWhitespace, char whiteSpaceChar,
            boolean firstCharacterAsUpperCase) {
        int colonIndex = fullTitle.indexOf(':');
        if (colonIndex != (-1)) {
            String maybeNs = Encoder.normaliseTitle(
                    fullTitle.substring(0, colonIndex), underScoreIsWhitespace,
                    whiteSpaceChar, firstCharacterAsUpperCase);
            if (getNamespace(maybeNs) != null) {
                // this is a real namespace
                return new String[] {
                        maybeNs,
                        Encoder.normaliseTitle(
                                fullTitle.substring(colonIndex + 1),
                                underScoreIsWhitespace, whiteSpaceChar,
                                firstCharacterAsUpperCase) };
            }
            // else: page belongs to the main namespace and only contains a
            // colon
        }
        return new String[] {
                "",
                Encoder.normaliseTitle(fullTitle, underScoreIsWhitespace,
                        whiteSpaceChar, firstCharacterAsUpperCase) };
    }

    private static boolean sameName(String a, String b) {
        return a.replace(' ', '_').equalsIgnoreCase(b.replace(' ', '_'));
    }

    /**
     * A namespace of the wiki: its number, its names and its properties.
     *
     * @author Nico Kruber, kruber@zib.de
     */
    public class NamespaceValue implements INamespaceValue {
        private final int id;
        private final NamespaceCode code;
        private String canonicalName;
        private List<String> texts = new ArrayList<>(2);
        private Boolean content, subpages, capitalized;

        private NamespaceValue(int id) {
            this.id = id;
            this.code = NamespaceCode.fromNumber(id);
            namespaceMap.put(id, this);
        }

        /**
         * Core namespace; the first alias is the canonical name.
         */
        private NamespaceValue(NamespaceCode code, String... aliases) {
            this(code.code);
            this.canonicalName = aliases[0];
            setTexts(aliases);
        }

        @Override
        public int getId() {
            return id;
        }

        @Override @Nullable
        public NamespaceCode getCode() {
            return code;
        }

        @Override
        public void setTexts(String... aliases) {
            assert (aliases.length >= 1);
            unmapTexts();
            texts = new ArrayList<>(aliases.length);
            for (String alias : aliases) {
                assert (alias != null);
                addAlias(alias);
            }
        }

        private void unmapTexts() {
            for (String text : texts) {
                unmap(text);
            }
        }

        private void unmap(String text) {
            TEXT_TO_NAMESPACE_MAP.remove(text);
            TEXT_TO_NAMESPACE_MAP.remove(text.replace(' ', '_'));
            TEXT_TO_NAMESPACE_MAP.remove(text.replace('_', ' '));
        }

        private void map(String text) {
            TEXT_TO_NAMESPACE_MAP.put(text, this);
            TEXT_TO_NAMESPACE_MAP.put(text.replace(' ', '_'), this);
            TEXT_TO_NAMESPACE_MAP.put(text.replace('_', ' '), this);
        }

        /**
         * Adds an alias, unless the name already belongs to a namespace.
         */
        @Override
        public void addAlias(String alias) {
            if (!TEXT_TO_NAMESPACE_MAP.containsKey(alias)) {
                texts.add(alias);
                map(alias);
            }
        }

        @Override
        public void setName(String name) {
            NamespaceValue owner = TEXT_TO_NAMESPACE_MAP.get(name);
            if (owner != null) {
                owner.texts.removeIf(t -> sameName(t, name));
                owner.unmap(name);
            }
            texts.add(0, name);
            map(name);
            if (canonicalName == null) {
                canonicalName = name;
            }
        }

        @Override
        public void setCanonicalName(String canonicalName) {
            this.canonicalName = canonicalName;
            addAlias(canonicalName);
        }

        @Override
        public String getPrimaryText() {
            return texts.isEmpty() ? null : texts.get(0);
        }

        @Override
        public String getCanonicalName() {
            return canonicalName;
        }

        @Override
        public List<String> getTexts() {
            return texts;
        }

        @Override
        public List<String> getAliases() {
            return texts.isEmpty() ? texts : texts.subList(1, texts.size());
        }

        /**
         * @return the talk namespace; for negative (virtual) namespaces the
         *         namespace itself; <tt>null</tt> if the wiki has no talk
         *         namespace for it
         */
        @Override
        public NamespaceValue getTalkspace() {
            if (id < 0 || isTalk()) {
                return this;
            }
            return namespaceMap.get(id + 1);
        }

        @Override
        public NamespaceValue getContentspace() {
            return isTalk() ? namespaceMap.get(id - 1) : this;
        }

        @Override
        public NamespaceValue getAssociatedspace() {
            return isTalk() ? getContentspace() : getTalkspace();
        }

        @Override
        public String makeFullPagename(String pageName) {
            String primaryText = getPrimaryText();
            if (primaryText.isEmpty()) {
                return pageName;
            } else {
                return primaryText + ":" + pageName;
            }
        }

        @Override
        public boolean isType(NamespaceCode code) {
            return code != null && this.id == code.code;
        }

        @Override
        public boolean hasSubpages() {
            if (subpages != null) {
                return subpages;
            }
            return code != null ? code.hasSubpages() : isTalk();
        }

        @Override
        public void setSubpages(boolean subpages) {
            this.subpages = subpages;
        }

        @Override
        public boolean hasGenderDistinction() {
            return this.code == USER_NAMESPACE_KEY || this.code == USER_TALK_NAMESPACE_KEY;
        }

        @Override
        public boolean isCapitalized() {
            return capitalized == null || capitalized;
        }

        @Override
        public void setCapitalized(boolean capitalized) {
            this.capitalized = capitalized;
        }

        @Override
        public boolean isContent() {
            return content != null ? content : this.code == MAIN_NAMESPACE_KEY;
        }

        @Override
        public void setContent(boolean content) {
            this.content = content;
        }

        @Override
        public boolean isIncludable() {
            return true;
        }

        @Override
        public boolean isMovable() {
            return false;
        }

        @Override
        public boolean isSubject() {
            return !isTalk();
        }

        @Override
        public boolean isTalk() {
            return id > 0 && id % 2 == 1;
        }

        @Override
        public String toString() {
            return getPrimaryText();
        }
    }
}
