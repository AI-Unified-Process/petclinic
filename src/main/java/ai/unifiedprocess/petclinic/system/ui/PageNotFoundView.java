package ai.unifiedprocess.petclinic.system.ui;

import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.ErrorParameter;
import com.vaadin.flow.router.NotFoundException;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.ParentLayout;
import jakarta.servlet.http.HttpServletResponse;

/** UC-010 A1: an address that matches no view. The framework's own message is never shown (BR-003). */
@ParentLayout(MainLayout.class)
@PageTitle("Error")
public class PageNotFoundView extends ErrorPage<NotFoundException> {

    @Override
    public int setErrorParameter(BeforeEnterEvent event, ErrorParameter<NotFoundException> parameter) {
        show("Page not found");
        return HttpServletResponse.SC_NOT_FOUND;
    }
}
