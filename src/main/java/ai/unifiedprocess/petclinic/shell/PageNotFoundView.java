package ai.unifiedprocess.petclinic.shell;

import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.ErrorParameter;
import com.vaadin.flow.router.HasErrorParameter;
import com.vaadin.flow.router.NotFoundException;
import com.vaadin.flow.router.ParentLayout;
import jakarta.servlet.http.HttpServletResponse;

/** UC-010 A1: an address that matches no view. The framework's own message is not shown (BR-003). */
@ParentLayout(MainLayout.class)
public class PageNotFoundView extends AbstractErrorView implements HasErrorParameter<NotFoundException> {

    @Override
    public int setErrorParameter(BeforeEnterEvent event, ErrorParameter<NotFoundException> parameter) {
        showMessage("Page not found");
        return HttpServletResponse.SC_NOT_FOUND;
    }
}
