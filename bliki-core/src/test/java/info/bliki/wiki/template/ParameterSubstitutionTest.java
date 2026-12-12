package info.bliki.wiki.template;

import info.bliki.wiki.filter.ParsedPageName;
import info.bliki.wiki.model.Configuration;
import info.bliki.wiki.model.WikiModel;
import info.bliki.wiki.model.WikiModelContentException;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Parameter values substituted into a template body must not introduce argument separators
 * (as in MediaWiki), and #invoke module/function names must be expanded.
 */
public class ParameterSubstitutionTest {
    private static final Map<String, String> PAGES = new HashMap<>();
    static {
        PAGES.put("Template:inner", "[{{{1|}}}]");
        PAGES.put("Template:outer", "{{inner|{{{1}}}}}");
        PAGES.put("Template:fwd", "{{#invoke:echo|show|{{{1|}}}|{{{2|}}}}}");
        PAGES.put("Template:sw", "{{#invoke:echo|{{#switch:x<!--c-->|x=show}}|a}}");
        PAGES.put("Module:echo", "return { show = function(f) return (f.args[1] or '') .. ',' .. (f.args[2] or '') end }");
    }

    private WikiModel model;

    @Before public void setUp() {
        model = new WikiModel(new Configuration(), Locale.ENGLISH, "${image}", "${title}") {
            @Override
            public String getRawWikiContent(ParsedPageName parsedPagename, Map<String, String> map) throws WikiModelContentException {
                String result = super.getRawWikiContent(parsedPagename, map);
                return result != null ? result : PAGES.get(parsedPagename.fullPagename());
            }
        };
        model.setUp();
    }

    private String expand(String wikitext) throws Exception {
        return model.parseTemplates(wikitext).trim();
    }

    @Test public void equalSignInForwardedValueIsNotASeparator() throws Exception {
        assertThat(expand("{{outer|1=a=b}}")).isEqualTo("[a=b]");
        assertThat(expand("{{outer|x}}")).isEqualTo("[x]");
    }

    @Test public void equalSignInValueForwardedToInvoke() throws Exception {
        assertThat(expand("{{fwd|1=a?b=c|2=d}}")).isEqualTo("a?b=c,d");
    }

    @Test public void invokeFunctionNameIsExpanded() throws Exception {
        assertThat(expand("{{fwd|x}}")).isEqualTo("x,");
        assertThat(expand("{{sw}}")).isEqualTo("a,");
    }
}
