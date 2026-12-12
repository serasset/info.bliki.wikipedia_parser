package info.bliki.api;

import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsServer;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.KeyStore;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Runs the connector against a local HTTPS server that answers every request with a canned
 * MediaWiki API response from src/test/resources/api (recorded from the live API in 2015).
 */
public class ConnectorTest {
    private static final char[] KEYSTORE_PASSWORD = "changeit".toCharArray();

    private Connector subject;
    private HttpsServer server;
    private String apiUrl;
    private volatile byte[] responseBody = new byte[0];

    @Before public void before() throws Exception {
        subject = new TestUser.TestConnector();
        server = HttpsServer.create(new InetSocketAddress("localhost", 0), 0);
        server.setHttpsConfigurator(new HttpsConfigurator(sslContext()));
        server.createContext("/", exchange -> {
            try (InputStream in = exchange.getRequestBody()) {
                while (in.read() != -1) { /* drain the request */ }
            }
            exchange.getResponseHeaders().set("Content-Type", "text/xml; charset=utf-8");
            exchange.sendResponseHeaders(200, responseBody.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(responseBody);
            }
        });
        server.start();
        apiUrl = "https://localhost:" + server.getAddress().getPort() + "/w/api.php";
    }

    @After public void after() {
        server.stop(0);
    }

    private static SSLContext sslContext() throws Exception {
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        try (InputStream in = ConnectorTest.class.getResourceAsStream("/api/localhost.p12")) {
            keyStore.load(in, KEYSTORE_PASSWORD);
        }
        KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        kmf.init(keyStore, KEYSTORE_PASSWORD);
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(kmf.getKeyManagers(), null, null);
        return context;
    }

    private void respondWith(String resource) throws Exception {
        responseBody = Files.readAllBytes(Paths.get(getClass().getResource("/api/" + resource).toURI()));
    }

    @Test public void testLoginAsAnonymous() {
        User user = new User(null, null, null);
        User result = subject.login(user);
        assertThat(result).isSameAs(user);
    }

    @Test public void testLoginWithUsernameFailure() throws Exception {
        respondWith("loginWithUsernameFailed.xml");
        User user = new User("someUser", "somePassword", apiUrl);
        User result = subject.login(user);
        assertThat(result).isNull();
    }

    @Test public void testLoginWithUsernameSuccess() throws Exception {
        respondWith("loginWithUsernameSuccess.xml");
        User user = new User("jberkel", "testing", apiUrl);
        User result = subject.login(user);

        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("jberkel");
        assertThat(result.getNormalizedUsername()).isEqualTo("Jberkel");
        assertThat(result.getUserid()).isEqualTo("1580588");
    }

    @Test public void testQueryContent() throws Exception {
        respondWith("queryContentFoo.xml");
        User anonUser = new User(null, null, apiUrl);
        List<Page> pages = subject.queryContent(anonUser, Collections.singletonList("foo"));
        assertThat(pages).hasSize(1);

        Page page = pages.get(0);

        assertThat(page.getTitle()).isEqualTo("foo");
        assertThat(page.getCurrentContent()).isNotEmpty();
        assertThat(page.sizeOfCategoryList()).isZero();
        assertThat(page.getPageid()).isEqualTo("39480");
    }
}
