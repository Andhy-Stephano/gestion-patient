package mg.gestion.framework;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Lien entre une URL (+ methode HTTP) et une methode de controleur.
 * Gere aussi les variables de chemin de type {id}.
 */
public class RouteMapping {

    private final UrlMethode urlMethode;
    private final Class<?> controllerClass;
    private final Method method;

    public RouteMapping(UrlMethode urlMethode, Class<?> controllerClass, Method method) {
        this.urlMethode = urlMethode;
        this.controllerClass = controllerClass;
        this.method = method;
    }

    public UrlMethode getUrlMethode() {
        return urlMethode;
    }

    public String getUrl() {
        return urlMethode.getUrl();
    }

    public HttpMethod getHttpMethod() {
        return urlMethode.getMethode();
    }

    public Class<?> getControllerClass() {
        return controllerClass;
    }

    public Method getMethod() {
        return method;
    }

    public boolean isPattern() {
        return urlMethode.getUrl().contains("{");
    }

    /**
     * Retourne les variables de chemin si l'URL correspond au motif, sinon null.
     */
    public Map<String, String> matchPath(String path) {
        String pattern = urlMethode.getUrl();
        if (!isPattern()) {
            return pattern.equals(path) ? new LinkedHashMap<>() : null;
        }

        String[] patternSegments = split(pattern);
        String[] pathSegments = split(path);
        if (patternSegments.length != pathSegments.length) {
            return null;
        }

        Map<String, String> variables = new LinkedHashMap<>();
        for (int index = 0; index < patternSegments.length; index++) {
            String segment = patternSegments[index];
            if (segment.startsWith("{") && segment.endsWith("}")) {
                String name = segment.substring(1, segment.length() - 1);
                if (pathSegments[index].isEmpty()) {
                    return null;
                }
                variables.put(name, pathSegments[index]);
            } else if (!segment.equals(pathSegments[index])) {
                return null;
            }
        }
        return variables;
    }

    private static String[] split(String path) {
        String value = path;
        if (value.startsWith("/")) {
            value = value.substring(1);
        }
        if (value.endsWith("/")) {
            value = value.substring(0, value.length() - 1);
        }
        if (value.isEmpty()) {
            return new String[0];
        }
        return value.split("/");
    }

    /**
     * Instancie le controleur et invoque la methode en resolvant ses arguments.
     */
    public Object invoke(HttpServletRequest req, HttpServletResponse res,
            SpringContext springContext, Map<String, String> pathVariables) throws ReflectiveOperationException {
        Object controller = controllerClass.getDeclaredConstructor().newInstance();
        method.setAccessible(true);
        Object[] args = ArgumentBinder.resolve(method, req, res, springContext, pathVariables);
        return method.invoke(controller, args);
    }
}
