package ai.unifiedprocess.petclinic.acceptance;

import com.vaadin.browserless.BrowserlessApplicationContext;
import com.vaadin.browserless.SpringBrowserlessApplicationContext;
import jakarta.annotation.PreDestroy;
import org.springframework.context.ApplicationContext;

/**
 * The application as one or more users have it open. Their screens run on the server without a browser, with the real
 * views, repositories, and database.
 */
class Desk {

    private static final String VIEWS = "ai.unifiedprocess.petclinic";

    private final BrowserlessApplicationContext application;
    private Window window;

    Desk(ApplicationContext context) {
        application = SpringBrowserlessApplicationContext.create(context, VIEWS);
    }

    /** The window of the user who acts in the scenario. */
    Window window() {
        if (window == null) {
            window = newUser();
        }
        return window;
    }

    Window newUser() {
        return new Window(application.newUser().newWindow());
    }

    @PreDestroy
    void close() {
        application.close();
    }
}
