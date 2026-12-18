package info.bliki.wiki.dump;

import info.bliki.wiki.namespaces.Namespace;
import org.junit.Test;
import org.xml.sax.SAXException;

import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

public class WikiXMLParserTest {
    @Test
    public void testParseWikipediaDump() throws Exception {
        parse(getClass().getResource("/dump/enwiki-20150112-pages-articles1.xml"));
    }

    @Test
    public void testParseWikipediaDumpBZ2Compressed() throws Exception {
        parse(getClass().getResource("/dump/enwiki-20150112-pages-articles1.xml.bz2"));
    }

    private void parse(URL dump) throws IOException, SAXException, ParserConfigurationException {
        assertThat(dump).isNotNull();

        final List<WikiArticle> articles = new ArrayList<>();
        final Siteinfo[] parsedSiteInfo = new Siteinfo[1];
        WikiXMLParser parser = new WikiXMLParser(new File(dump.getFile()), new IArticleFilter() {
            @Override
            public void process(WikiArticle article, Siteinfo siteinfo) {
                articles.add(article);
                parsedSiteInfo[0] = siteinfo;
            }
        });
        parser.parse();

        assertThat(articles).hasSize(3);
        assertThat(parsedSiteInfo[0]).isNotNull();
        Siteinfo siteinfo = parsedSiteInfo[0];

        assertThat(siteinfo.getSitename()).isEqualTo("Wikipedia");
        assertThat(siteinfo.getGenerator()).isEqualTo("MediaWiki 1.25wmf13");
        assertThat(siteinfo.getBase()).isEqualTo("http://en.wikipedia.org/wiki/Main_Page");
        final Namespace.NamespaceValue main = siteinfo.getNamespace().getNamespaceByNumber(0);
        assertThat(main.getCanonicalName()).isEqualTo("");
        final Namespace.NamespaceValue topic = siteinfo.getNamespace().getNamespaceByNumber(2600);
        assertThat(topic.getCanonicalName()).isEqualTo("Topic");

        // the whole site table is kept, including non-core numbers
        assertThat(siteinfo.getNamespaceNames()).hasSize(31).containsEntry(446, "Education Program");
        assertThat(siteinfo.getIntegerNamespace("Education Program talk")).isEqualTo(447);
        // site names are primary, canonical names stay as aliases
        Namespace ns = siteinfo.getNamespace();
        assertThat(ns.PROJECT.getPrimaryText()).isEqualTo("Wikipedia");
        assertThat(ns.getNamespace("Project")).isSameAs(ns.PROJECT);
        assertThat(siteinfo.getIntegerNamespace("Template_talk")).isEqualTo(11);
        assertThat(siteinfo.getIntegerNamespace("MOS")).isNull();

        // applied to a localised table
        Namespace fr = new Namespace(Locale.FRENCH);
        siteinfo.applyTo(fr);
        assertThat(fr.TEMPLATE.getPrimaryText()).isEqualTo("Template");
        assertThat(fr.getNamespace("Modèle")).isSameAs(fr.TEMPLATE);
        assertThat(fr.getNamespace("Book").getId()).isEqualTo(108);
    }
}
