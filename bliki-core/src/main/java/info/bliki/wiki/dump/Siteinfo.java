package info.bliki.wiki.dump;

import info.bliki.wiki.namespaces.INamespace;
import info.bliki.wiki.namespaces.Namespace;
import info.bliki.wiki.namespaces.Namespace.NamespaceValue;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/**
 * The site and namespace information found in the header of a Mediawiki dump
 */
public class Siteinfo {
    private String sitename;
    private String base;
    private String generator;
    private String characterCase;
    private final Map<Integer, String> namespaceNames = new TreeMap<>();
    private Namespace namespace;

    public Siteinfo() {
    }

    public void addNamespace(String integerKey, String namespaceText) {
        int key;
        try {
            key = Integer.parseInt(integerKey);
        } catch (NumberFormatException nfe) {
            throw new IllegalArgumentException("invalid key "+integerKey);
        }
        namespaceNames.put(key, namespaceText == null ? "" : namespaceText);
        namespace = null;
    }

    /**
     * @return the namespace table of the site (number to local name), as read
     *         from the dump
     */
    public Map<Integer, String> getNamespaceNames() {
        return Collections.unmodifiableMap(namespaceNames);
    }

    /**
     * Applies the namespace table of this site to the given namespaces (e.g.
     * the one of a localised WikiModel), see
     * {@link INamespace#applySiteNamespaces(Map)}.
     */
    public void applyTo(INamespace ns) {
        ns.applySiteNamespaces(namespaceNames);
    }

    /**
     * Get the namespace of this site from the given integer key. For example in
     * an english Mediawiki installation <i>10</i> is typically the
     * <i>Template</i> namespace and <i>14</i> is typically the <i>Category</i>
     * namespace.
     *
     * @param key
     * @return <code>null</code> if no namespace is defined for the given key.
     */
    @Nullable public String getNamespace(Integer key) {
        final NamespaceValue ns = getNamespace().getNamespaceByNumber(key);
        return ns == null ? null : ns.getPrimaryText();
    }

    /**
     * Gets the full namespace mappings: the default namespaces with the site
     * table applied.
     *
     * @return the namespace object
     */
    public Namespace getNamespace() {
        if (namespace == null) {
            namespace = new Namespace();
            applyTo(namespace);
        }
        return namespace;
    }

    /**
     * Get the integer value of this site from the given namespace. For example in
     * an english Mediawiki installation <i>10</i> is typically the
     * <i>Template</i> namespace and <i>14</i> is typically the <i>Category</i>
     * namespace.
     *
     * @param namespace
     * @return <code>null</code> if no integer value is defined for the given
     *         namespace.
     */
    @Nullable public Integer getIntegerNamespace(String namespace) {
        final NamespaceValue ns = getNamespace().getNamespace(namespace);
        return ns == null ? null : ns.getId();
    }

    /**
     * Get the "MainPage" URL of the wiki.
     *
     * @return the base
     */
    public String getBase() {
        return base;
    }

    /**
     * Get the character case of the wiki. For example <i>first-letter</i> is set,
     * if the first letter of a wiki title is converted to an upper case letter.
     *
     * @return the characterCase
     */
    public String getCharacterCase() {
        return characterCase;
    }

    /**
     * Get the generator signature of the wiki (i.e. <i>MediaWiki 1.xx.....</i>).
     *
     * @return the generator
     */
    public String getGenerator() {
        return generator;
    }

    /**
     * Get the site name of the wiki.
     *
     * @return the sitename
     */
    public String getSitename() {
        return sitename;
    }

    /**
     * @param base
     *          the base to set
     */
    public void setBase(String base) {
        this.base = base;
    }

    /**
     * @param characterCase
     *          the characterCase to set
     */
    public void setCharacterCase(String characterCase) {
        this.characterCase = characterCase;
    }

    /**
     * @param generator
     *          the generator to set
     */
    public void setGenerator(String generator) {
        this.generator = generator;
    }

    /**
     * @param sitename
     *          the sitename to set
     */
    public void setSitename(String sitename) {
        this.sitename = sitename;
    }
}
