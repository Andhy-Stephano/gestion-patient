package mg.gestion.framework;

import jakarta.servlet.ServletContext;
import java.io.File;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Sprint 1 / 2 / 3 : scanne les controleurs et construit les routes.
 */
public class FrameworkInitializer {

    private final ServletContext servletContext;

    public FrameworkInitializer(ServletContext servletContext) {
        this.servletContext = servletContext;
    }

    public MappingRegistry init() {
        List<Class<?>> controllers = scanControllers();
        Map<UrlMethode, RouteMapping> exactRoutes = new HashMap<>();
        List<RouteMapping> patternRoutes = new ArrayList<>();

        for (Class<?> clazz : controllers) {
            System.out.println("[Framework] Controleur detecte : " + clazz.getName());
            for (Method method : clazz.getDeclaredMethods()) {
                if (!method.isAnnotationPresent(UrlMapping.class)) {
                    continue;
                }
                UrlMapping annotation = method.getAnnotation(UrlMapping.class);
                UrlMethode key = new UrlMethode(annotation.value(), annotation.methode());
                RouteMapping route = new RouteMapping(key, clazz, method);

                if (annotation.value().contains("{")) {
                    patternRoutes.add(route);
                } else {
                    if (exactRoutes.containsKey(key)) {
                        RouteMapping existing = exactRoutes.get(key);
                        throw new RuntimeException("Conflit de routing : " + key + " deja mappe sur "
                                + existing.getControllerClass().getSimpleName() + "."
                                + existing.getMethod().getName() + "()");
                    }
                    exactRoutes.put(key, route);
                }
                System.out.println("[Framework] Route " + key + " -> "
                        + clazz.getSimpleName() + "." + method.getName() + "()");
            }
        }

        return new MappingRegistry(controllers, exactRoutes, patternRoutes);
    }

    private List<Class<?>> scanControllers() {
        List<Class<?>> result = new ArrayList<>();
        File classesDir = getClassesDirectory();
        if (classesDir == null || !classesDir.exists()) {
            return result;
        }
        scanDirectory(classesDir, classesDir, result);
        return result;
    }

    private File getClassesDirectory() {
        String realPath = servletContext.getRealPath("/WEB-INF/classes");
        if (realPath != null) {
            return new File(realPath);
        }
        try {
            URL classesUrl = Thread.currentThread().getContextClassLoader().getResource("");
            if (classesUrl != null) {
                return new File(classesUrl.toURI());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private void scanDirectory(File rootDir, File currentDir, List<Class<?>> result) {
        File[] files = currentDir.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (file.isDirectory()) {
                scanDirectory(rootDir, file, result);
            } else if (file.getName().endsWith(".class") && !file.getName().contains("$")) {
                addControllerClass(rootDir, file, result);
            }
        }
    }

    private void addControllerClass(File rootDir, File classFile, List<Class<?>> result) {
        String className = toClassName(rootDir, classFile);
        try {
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            Class<?> clazz = Class.forName(className, false, classLoader);
            if (clazz.isAnnotationPresent(Controller.class)) {
                result.add(clazz);
            }
        } catch (ClassNotFoundException | NoClassDefFoundError e) {
            // Classe non chargeable : ignoree.
        }
    }

    private String toClassName(File rootDir, File classFile) {
        String rootPath = rootDir.getAbsolutePath();
        String classPath = classFile.getAbsolutePath();
        String relativePath = classPath.substring(rootPath.length() + 1);
        return relativePath.replace(File.separatorChar, '.').replace(".class", "");
    }
}
