package mg.gestion.framework;

import jakarta.servlet.ServletContext;
import java.io.File;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Sprint 5 bis : encapsule un contexte Spring de maniere optionnelle.
 * Si Spring n'est pas present dans WEB-INF/lib, le framework continue de
 * fonctionner (aucun bean Spring disponible) au lieu de planter au demarrage.
 */
public class SpringContext {
    public static final String SPRING_WEB_CONTEXT_ATTRIBUTE = "org.springframework.web.context.WebApplicationContext.ROOT";
    private static final String DEFAULT_CONFIG_LOCATION = "/WEB-INF/applicationContext.xml";

    private final Object applicationContext;

    public SpringContext(Object applicationContext) {
        this.applicationContext = applicationContext;
    }

    public static SpringContext fromServletContext(ServletContext servletContext) {
        Object applicationContext = servletContext.getAttribute(SPRING_WEB_CONTEXT_ATTRIBUTE);
        if (applicationContext == null) {
            try {
                applicationContext = createApplicationContext(servletContext);
            } catch (RuntimeException e) {
                System.out.println("[Framework] Spring non disponible (optionnel) : " + e.getMessage());
                applicationContext = null;
            }
        }
        return new SpringContext(applicationContext);
    }

    private static Object createApplicationContext(ServletContext servletContext) {
        String configLocation = servletContext.getInitParameter("contextConfigLocation");
        if (configLocation == null || configLocation.trim().isEmpty()) {
            configLocation = DEFAULT_CONFIG_LOCATION;
        }

        String realPath = servletContext.getRealPath(configLocation.trim());
        if (realPath == null) {
            throw new IllegalStateException("Impossible de localiser le fichier Spring : " + configLocation);
        }

        File configFile = new File(realPath);
        if (!configFile.exists()) {
            throw new IllegalStateException("Fichier Spring introuvable : " + realPath);
        }

        try {
            Class<?> contextClass = Class.forName("org.springframework.context.support.FileSystemXmlApplicationContext");
            Constructor<?> constructor = contextClass.getConstructor(String.class);
            return constructor.newInstance(configFile.getAbsolutePath());
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Spring n'est pas disponible dans WEB-INF/lib.", e);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Impossible de demarrer le contexte Spring : "
                    + configFile.getAbsolutePath(), e);
        }
    }

    public boolean isAvailable() {
        return applicationContext != null;
    }

    public Object getBean(String beanName) {
        ensureAvailable();
        try {
            Method getBean = applicationContext.getClass().getMethod("getBean", String.class);
            return getBean.invoke(applicationContext, beanName);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Impossible de recuperer le bean Spring : " + beanName, e);
        }
    }

    public <T> T getBean(String beanName, Class<T> expectedType) {
        return expectedType.cast(getBean(beanName));
    }

    public <T> T getBean(Class<T> expectedType) {
        ensureAvailable();
        try {
            Method getBean = applicationContext.getClass().getMethod("getBean", Class.class);
            return expectedType.cast(getBean.invoke(applicationContext, expectedType));
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Impossible de recuperer le bean Spring : " + expectedType.getName(), e);
        }
    }

    private void ensureAvailable() {
        if (!isAvailable()) {
            throw new IllegalStateException("Aucun contexte Spring disponible. Utilisez un DAO directement "
                    + "ou ajoutez les JAR Spring et WEB-INF/applicationContext.xml.");
        }
    }
}
