package mg.gestion.framework;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

/**
 * Sprint 4 : au demarrage, prepare Spring (optionnel) et le registre des routes.
 */
public class FrameworkContextListener implements ServletContextListener {

    public static final String REGISTRY_ATTRIBUTE = "mg.gestion.framework.mappingRegistry";
    public static final String SPRING_CONTEXT_ATTRIBUTE = "mg.gestion.framework.springContext";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();
        SpringContext springContext = SpringContext.fromServletContext(context);
        MappingRegistry registry = new FrameworkInitializer(context).init();

        context.setAttribute(SPRING_CONTEXT_ATTRIBUTE, springContext);
        context.setAttribute(REGISTRY_ATTRIBUTE, registry);
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        sce.getServletContext().removeAttribute(REGISTRY_ATTRIBUTE);
        sce.getServletContext().removeAttribute(SPRING_CONTEXT_ATTRIBUTE);
    }
}
