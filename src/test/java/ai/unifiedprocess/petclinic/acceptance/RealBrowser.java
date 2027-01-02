package ai.unifiedprocess.petclinic.acceptance;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import jakarta.annotation.PreDestroy;
import org.springframework.core.env.Environment;

/** A real browser, for what only a browser can show: scrolling, typing, and what the server sends. */
class RealBrowser {

    private static Browser browser;

    private final Environment environment;
    private BrowserContext context;
    private Page page;

    RealBrowser(Environment environment) {
        this.environment = environment;
    }

    /** One browser process for all scenarios. It ends with the JVM. */
    private static synchronized Browser browser() {
        if (browser == null) {
            browser = Playwright.create().chromium().launch();
        }
        return browser;
    }

    /** A page of a person who has never used the application before. */
    Page page() {
        if (page == null) {
            context = browser().newContext();
            page = context.newPage();
        }
        return page;
    }

    boolean isUsed() {
        return page != null;
    }

    String url(String address) {
        return "http://localhost:" + environment.getRequiredProperty("local.server.port") + address;
    }

    /** Opens the address and waits for the heading of the screen. */
    void open(String address) {
        page().navigate(url(address));
        page().locator("h1").first().waitFor();
    }

    @PreDestroy
    void close() {
        if (context != null) {
            context.close();
        }
    }
}
