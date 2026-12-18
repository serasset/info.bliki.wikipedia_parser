package info.bliki.wiki.namespaces;

import info.bliki.wiki.namespaces.INamespace.NamespaceCode;
import info.bliki.wiki.namespaces.Namespace.NamespaceValue;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for {@link Namespace}.
 *
 * @author Nico Kruber, kruber@zib.de
 */
public class NamespaceTest {
    protected Namespace namespace = null;

    @Before
    public void setUp() throws Exception {
        namespace = new Namespace(Locale.ENGLISH);
    }

    /**
     * Checks whether all core namespaces exist and have a content space.
     */
    @Test public void testEnsureContentSpacesNotNull() {
        Namespace namespaceObj = new Namespace();
        for (NamespaceCode nsCode : NamespaceCode.values()) {
            NamespaceValue ns = namespaceObj.getNamespaceByNumber(nsCode.code);
            assertThat(ns).isNotNull();
            assertThat(ns.getCode()).isEqualTo(nsCode);
            assertThat(ns.getContentspace()).isNotNull();
        }
    }

    @Test public void testNamespace001() {
        assertThat(namespace.getNamespace("Meta")).isEqualTo(namespace.PROJECT);
        assertThat(namespace.getNamespace("Meta_talk")).isEqualTo(namespace.PROJECT_TALK);
        assertThat(namespace.getNamespace("Meta talk")).isEqualTo(namespace.PROJECT_TALK);
        assertThat(namespace.getNamespace("Project")).isEqualTo(namespace.PROJECT);
        assertThat(namespace.getNamespace("Project_talk")).isEqualTo(namespace.PROJECT_TALK);
        assertThat(namespace.getNamespace("Project talk")).isEqualTo(namespace.PROJECT_TALK);
        assertThat(namespace.getNamespace("WP")).isEqualTo(namespace.PROJECT);
        assertThat(namespace.getNamespace("WT")).isEqualTo(namespace.PROJECT_TALK);
        // wiki specific names are no longer built in
        assertThat(namespace.getNamespace("Wiktionary")).isNull();
    }

    @Test public void testTalkspace001() {
        assertThat(namespace.getTalkspace("Meta")).isEqualTo(namespace.PROJECT_TALK);
        assertThat(namespace.getTalkspace("Meta_talk")).isEqualTo(namespace.PROJECT_TALK);
        assertThat(namespace.getTalkspace("Project")).isEqualTo(namespace.PROJECT_TALK);
        assertThat(namespace.getTalkspace("Project talk")).isEqualTo(namespace.PROJECT_TALK);
        assertThat(namespace.getTalkspace("WT")).isEqualTo(namespace.PROJECT_TALK);
    }

    @Test public void testContentspace001() {
        assertThat(namespace.getContentspace("Meta")).isEqualTo(namespace.PROJECT);
        assertThat(namespace.getContentspace("Meta_talk")).isEqualTo(namespace.PROJECT);
        assertThat(namespace.getContentspace("Project")).isEqualTo(namespace.PROJECT);
        assertThat(namespace.getContentspace("Project talk")).isEqualTo(namespace.PROJECT);
        assertThat(namespace.getContentspace("WT")).isEqualTo(namespace.PROJECT);
    }

    @Test public void testOldAliases001() {
        namespace.getCategory_talk().setTexts("Kategorie Diskussion");
        assertThat(namespace.getNamespace("Category talk")).isEqualTo(null);
        assertThat(namespace.getNamespace("Category_talk")).isEqualTo(null);
    }

    @Test public void testCategoryNamespace() {
        assertThat(namespace.getNamespace("Category")).isEqualTo(namespace.CATEGORY);
        assertThat(namespace.getContentspace("Category_talk")).isEqualTo(namespace.CATEGORY);
        assertThat(namespace.getNamespace("Category talk")).isEqualTo(namespace.CATEGORY_TALK);
        assertThat(namespace.getNamespace("CAT")).isEqualTo(namespace.CATEGORY);
    }

    @Test public void testModuleNamespace() {
        assertThat(namespace.getNamespace("Module")).isEqualTo(namespace.MODULE);
        assertThat(namespace.getContentspace("Module_talk")).isEqualTo(namespace.MODULE);
        assertThat(namespace.getNamespace("Module_talk")).isEqualTo(namespace.MODULE_TALK);
        assertThat(namespace.getNamespace("MOD")).isEqualTo(namespace.MODULE);
    }

    @Test public void testTimedTextNamespace() {
        assertThat(namespace.getNamespace("TimedText")).isEqualTo(namespace.TIMEDTEXT);
        assertThat(namespace.getContentspace("TimedText_talk")).isEqualTo(namespace.TIMEDTEXT);
        assertThat(namespace.getNamespace("TimedText_talk")).isEqualTo(namespace.TIMEDTEXT_TALK);
    }

    @Test public void testTemplateNamespace() {
        assertThat(namespace.getNamespace("Template")).isEqualTo(namespace.TEMPLATE);
        assertThat(namespace.getContentspace("Template_talk")).isEqualTo(namespace.TEMPLATE);
        assertThat(namespace.getNamespace("Template_talk")).isEqualTo(namespace.TEMPLATE_TALK);
        assertThat(namespace.getContentspace("T")).isEqualTo(namespace.TEMPLATE);
    }

    @Test public void testCanonicalNamespace() throws Exception {
        assertThat(namespace.PROJECT_TALK.getCanonicalName()).isEqualTo("Project_talk");
        assertThat(new Namespace(Locale.GERMAN).PROJECT_TALK.getCanonicalName()).isEqualTo("Project_talk");
        assertThat(new Namespace(Locale.FRENCH).PROJECT_TALK.getCanonicalName()).isEqualTo("Project_talk");
    }

    /** The default table has the en.wikipedia specific namespaces, without Wiktionary aliases. */
    @Test public void testDefaultWikiSpecificNamespaces() {
        NamespaceValue portal = namespace.getNamespace("Portal");
        assertThat(portal.getId()).isEqualTo(100);
        assertThat(portal.getCode()).isNull();
        assertThat(namespace.getNamespace("Portal_talk").getContentspace()).isSameAs(portal);
        assertThat(portal.getTalkspace().getPrimaryText()).isEqualTo("Portal_talk");
        assertThat(namespace.getNamespace("Draft").getId()).isEqualTo(118);
        assertThat(namespace.getNamespace("Appendix")).isNull();
        assertThat(namespace.getNamespace("Reconstruction")).isNull();
    }

    /** Localisation: the local name is primary, the English names still resolve. */
    @Test public void testLocalisedNames() {
        Namespace fr = new Namespace(Locale.FRENCH);
        assertThat(fr.getTemplate().getPrimaryText()).isEqualTo("Modèle");
        assertThat(fr.getNamespace("Template")).isSameAs(fr.TEMPLATE);
        assertThat(fr.getNamespace("Modèle")).isSameAs(fr.TEMPLATE);
        assertThat(fr.getTemplate().getCanonicalName()).isEqualTo("Template");
        assertThat(fr.TEMPLATE.makeFullPagename("X")).isEqualTo("Modèle:X");
    }

    @Test public void testEnglishWiktionarySite() {
        Namespace en = Namespace.forSite(Locale.ENGLISH, "enwiktionary");
        NamespaceValue appendix = en.getNamespace("Appendix");
        assertThat(appendix.getId()).isEqualTo(100);
        assertThat(appendix.makeFullPagename("Glossary")).isEqualTo("Appendix:Glossary");
        assertThat(appendix.getCanonicalName()).isEqualTo("Appendix");
        assertThat(en.getNamespace("Appendix_talk").getId()).isEqualTo(101);
        assertThat(en.getNamespace("Reconstruction").getId()).isEqualTo(118);
        assertThat(en.getNamespace("Portal")).isNull();
        assertThat(en.getNamespace("Draft")).isNull();
        assertThat(en.getNamespace("MOS")).isNull();
        // unknown number, created from the site table
        NamespaceValue event = en.getNamespace("Event");
        assertThat(event.getId()).isEqualTo(1728);
        assertThat(event.getTalkspace().getPrimaryText()).isEqualTo("Event talk");
        // core names keep their English aliases
        assertThat(en.getNamespace("Project")).isSameAs(en.PROJECT);
        assertThat(en.PROJECT.getPrimaryText()).isEqualTo("Wiktionary");
        assertThat(en.TEMPLATE.getCanonicalName()).isEqualTo("Template");
    }

    @Test public void testFrenchWiktionarySite() {
        Namespace fr = Namespace.forSite(Locale.FRENCH, "frwiktionary");
        assertThat(fr.getNamespace("Annexe").getId()).isEqualTo(100);
        assertThat(fr.getNamespace("Portail").getId()).isEqualTo(104);
        assertThat(fr.getNamespace("Template")).isSameAs(fr.TEMPLATE);
        assertThat(fr.getNamespace("Modèle")).isSameAs(fr.TEMPLATE);
        assertThat(fr.getNamespace("Annexe").getAliases()).doesNotContain("Portail");
    }

    /** Code can still customise the table after the site table was applied. */
    @Test public void testCodeLayer() {
        Namespace en = Namespace.forSite(Locale.ENGLISH, "enwiktionary");
        en.getNamespaceByNumber(100).addAlias("AP");
        en.getNamespaceByNumber(118).addAlias("RC");
        assertThat(en.getNamespace("AP").getId()).isEqualTo(100);
        assertThat(en.getNamespace("RC").getId()).isEqualTo(118);

        en.getNamespaceByNumber(100).setCanonicalName("Portal");
        assertThat(en.getNamespace("Portal").getId()).isEqualTo(100);
        assertThat(en.getNamespaceByNumber(100).getPrimaryText()).isEqualTo("Appendix");

        en.define(3000, "Custom");
        assertThat(en.getNamespace("Custom_talk").getId()).isEqualTo(3001);
        en.remove(3000);
        assertThat(en.getNamespace("Custom")).isNull();
    }

    @Test public void testGetNamespacesIsSorted() {
        List<Integer> ids = new ArrayList<>();
        for (NamespaceValue ns : Namespace.forSite(Locale.ENGLISH, "enwiktionary").getNamespaces()) {
            ids.add(ns.getId());
        }
        assertThat(ids).isSorted().contains(-2, 0, 100, 1728, 2600).doesNotContain(126);
    }

    @Test public void testTalkAndSubjectFlags() {
        assertThat(namespace.MEDIA.isSubject()).isTrue();
        assertThat(namespace.SPECIAL.isTalk()).isFalse();
        assertThat(namespace.TALK.isTalk()).isTrue();
        assertThat(namespace.getNamespaceByNumber(101).isTalk()).isTrue();
        assertThat(namespace.getNamespaceByNumber(101).hasSubpages()).isTrue();
        assertThat(namespace.MAIN.isContent()).isTrue();
    }
}
