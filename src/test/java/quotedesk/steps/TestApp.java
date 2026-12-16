package quotedesk.steps;

import io.cucumber.java.AfterAll;
import io.cucumber.java.BeforeAll;
import java.io.IOException;
import quotedesk.QuoteServer;

/** Starts the demo app once for the whole run. */
public class TestApp {
    private static QuoteServer server;

    @BeforeAll
    public static void start() throws IOException {
        server = new QuoteServer(0);
    }

    @AfterAll
    public static void stop() {
        server.stop();
    }

    static String url() {
        return server.url();
    }
}
