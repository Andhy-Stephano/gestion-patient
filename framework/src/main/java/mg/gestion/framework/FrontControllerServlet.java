package mg.gestion.framework;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;

/**
 * Controleur frontal : routage, securite (@Authentified), reponses JSON (@APIREST)
 * et rendu des vues JSP (ModelAndView).
 */
@MultipartConfig
public class FrontControllerServlet extends HttpServlet {

    private MappingRegistry registry;
    private SpringContext springContext;
    private String viewPrefix;
    private String viewSuffix;
    private String loginUrl;
    private String sessionUserAttribute;

    @Override
    public void init() throws ServletException {
        super.init();
        viewPrefix = getConfiguredValue("viewPrefix", "/");
        viewSuffix = getConfiguredValue("viewSuffix", ".jsp");
        loginUrl = getConfiguredValue("loginUrl", "/login");
        sessionUserAttribute = getConfiguredValue("sessionUserAttribute", "user");

        Object value = getServletContext().getAttribute(FrameworkContextListener.REGISTRY_ATTRIBUTE);
        if (value instanceof MappingRegistry) {
            registry = (MappingRegistry) value;
        } else {
            registry = new FrameworkInitializer(getServletContext()).init();
            getServletContext().setAttribute(FrameworkContextListener.REGISTRY_ATTRIBUTE, registry);
        }

        Object springValue = getServletContext().getAttribute(FrameworkContextListener.SPRING_CONTEXT_ATTRIBUTE);
        if (springValue instanceof SpringContext) {
            springContext = (SpringContext) springValue;
        } else {
            springContext = SpringContext.fromServletContext(getServletContext());
            getServletContext().setAttribute(FrameworkContextListener.SPRING_CONTEXT_ATTRIBUTE, springContext);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        processRequest(req, res, HttpMethod.GET);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        processRequest(req, res, HttpMethod.POST);
    }

    private void processRequest(HttpServletRequest req, HttpServletResponse res, HttpMethod httpMethod)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String url = getRequestedUrl(req);

        if (url.isEmpty() || "/".equals(url)) {
            res.sendRedirect(req.getContextPath() + "/patients");
            return;
        }

        RouteMatch match = registry.findRoute(url, httpMethod);
        if (match == null) {
            writeNotFound(req, res, url, httpMethod);
            return;
        }

        RouteMapping route = match.getRoute();

        if (!checkAuthorization(req, res, url, route)) {
            return;
        }

        try {
            if (route.getMethod().isAnnotationPresent(APIREST.class)) {
                writeRestResponse(res, route, req, match.getPathVariables());
            } else {
                dispatchModelAndView(req, res, route, match.getPathVariables());
            }
        } catch (BindingException e) {
            writeError(res, isApi(url), 400, e.getMessage());
        }
    }

    private boolean checkAuthorization(HttpServletRequest req, HttpServletResponse res,
            String url, RouteMapping route) throws IOException {
        Authentified annotation = route.getMethod().getAnnotation(Authentified.class);
        if (annotation == null) {
            return true;
        }

        HttpSession session = req.getSession(false);
        Object user = session == null ? null : session.getAttribute(sessionUserAttribute);

        if (user == null) {
            if (isApi(url)) {
                writeError(res, true, 401, "Authentification requise.");
            } else {
                res.sendRedirect(req.getContextPath() + loginUrl);
            }
            return false;
        }

        String[] requiredRoles = annotation.roles();
        if (requiredRoles.length > 0) {
            String role = extractRole(user);
            boolean allowed = false;
            for (String required : requiredRoles) {
                if (required.equalsIgnoreCase(role)) {
                    allowed = true;
                    break;
                }
            }
            if (!allowed) {
                if (isApi(url)) {
                    writeError(res, true, 403, "Acces refuse pour ce role.");
                } else {
                    res.sendError(HttpServletResponse.SC_FORBIDDEN, "Acces refuse pour ce role.");
                }
                return false;
            }
        }
        return true;
    }

    private String extractRole(Object user) {
        if (user instanceof Map<?, ?>) {
            Object role = ((Map<?, ?>) user).get("role");
            return role == null ? null : String.valueOf(role);
        }
        try {
            Method getter = user.getClass().getMethod("getRole");
            Object role = getter.invoke(user);
            return role == null ? null : String.valueOf(role);
        } catch (ReflectiveOperationException ignored) {
            // on tente un acces direct au champ
        }
        try {
            Field field = user.getClass().getDeclaredField("role");
            field.setAccessible(true);
            Object role = field.get(user);
            return role == null ? null : String.valueOf(role);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private void writeRestResponse(HttpServletResponse res, RouteMapping route, HttpServletRequest req,
            Map<String, String> pathVariables) throws ServletException, IOException {
        APIREST apiRest = route.getMethod().getAnnotation(APIREST.class);
        Object result = invokeRoute(route, req, res, pathVariables);
        String json;

        if (apiRest.alreadyJson() && result instanceof String) {
            json = (String) result;
        } else {
            json = JsonSerializer.toJson(result);
        }

        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write(json);
    }

    private void dispatchModelAndView(HttpServletRequest req, HttpServletResponse res,
            RouteMapping route, Map<String, String> pathVariables) throws ServletException, IOException {
        Object result = invokeRoute(route, req, res, pathVariables);

        if (result == null) {
            return;
        }
        if (!(result instanceof ModelAndView)) {
            throw new ServletException("Type de retour invalide pour "
                    + route.getControllerClass().getSimpleName() + "." + route.getMethod().getName()
                    + "() : ModelAndView attendu.");
        }

        ModelAndView modelAndView = (ModelAndView) result;
        addArgToRequest(req, modelAndView.getData());

        RequestDispatcher dispatcher = req.getRequestDispatcher(getViewPath(modelAndView.getView()));
        dispatcher.forward(req, res);
    }

    private Object invokeRoute(RouteMapping route, HttpServletRequest req,
            HttpServletResponse res, Map<String, String> pathVariables) throws ServletException {
        try {
            return route.invoke(req, res, springContext, pathVariables);
        } catch (BindingException e) {
            throw e;
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new ServletException("Erreur pendant l'invocation de "
                    + route.getMethod().getName() + "()", e);
        }
    }

    private void addArgToRequest(HttpServletRequest req, Map<String, Object> data) {
        if (data == null) {
            return;
        }
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            req.setAttribute(entry.getKey(), entry.getValue());
        }
    }

    private String getViewPath(String view) throws ServletException {
        if (view == null || view.trim().isEmpty()) {
            throw new ServletException("La vue du ModelAndView est vide.");
        }
        String viewName = view.trim();
        String path = viewName.startsWith("/") ? viewName : viewPrefix + viewName;
        if (!viewSuffix.isEmpty() && !path.endsWith(viewSuffix)) {
            path += viewSuffix;
        }
        return path;
    }

    private void writeNotFound(HttpServletRequest req, HttpServletResponse res,
            String url, HttpMethod httpMethod) throws IOException {
        if (isApi(url)) {
            writeError(res, true, 404, "Route inconnue : " + httpMethod + " " + url);
            return;
        }

        res.setStatus(HttpServletResponse.SC_NOT_FOUND);
        res.setContentType("text/html;charset=UTF-8");
        PrintWriter out = res.getWriter();
        out.println("<!DOCTYPE html><html lang=\"fr\"><head><meta charset=\"UTF-8\">"
                + "<title>404</title></head><body>");
        out.println("<h2>URL non reconnue : " + httpMethod + " " + url + "</h2>");
        out.println("<h3>Controleurs detectes</h3><ul>");
        List<Class<?>> controllers = registry.getControllers();
        if (controllers.isEmpty()) {
            out.println("<li>Aucun controleur trouve.</li>");
        }
        for (Class<?> clazz : controllers) {
            out.println("<li><b>" + clazz.getSimpleName() + "</b><ul>");
            for (RouteMapping route : registry.getRoutes()) {
                if (route.getControllerClass().equals(clazz)) {
                    out.println("<li>[" + route.getHttpMethod() + "] " + route.getUrl()
                            + " -&gt; " + route.getMethod().getName() + "()</li>");
                }
            }
            out.println("</ul></li>");
        }
        out.println("</ul></body></html>");
    }

    private void writeError(HttpServletResponse res, boolean api, int status, String message)
            throws IOException {
        if (res.isCommitted()) {
            return;
        }
        res.setStatus(status);
        if (api) {
            res.setContentType("application/json;charset=UTF-8");
            res.getWriter().write("{\"error\":" + JsonSerializer.toJson(message)
                    + ",\"status\":" + status + "}");
        } else {
            res.setContentType("text/html;charset=UTF-8");
            res.getWriter().write("<!DOCTYPE html><html lang=\"fr\"><head><meta charset=\"UTF-8\">"
                    + "<title>Erreur</title></head><body><h2>Erreur " + status + "</h2><p>"
                    + escapeHtml(message) + "</p></body></html>");
        }
    }

    private String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private boolean isApi(String url) {
        return url.startsWith("/api/");
    }

    private String getRequestedUrl(HttpServletRequest req) {
        String uri = req.getRequestURI();
        String contextPath = req.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && uri.startsWith(contextPath)) {
            uri = uri.substring(contextPath.length());
        }
        int sessionIndex = uri.indexOf(";jsessionid");
        if (sessionIndex >= 0) {
            uri = uri.substring(0, sessionIndex);
        }
        return uri.isEmpty() ? "/" : uri;
    }

    private String getConfiguredValue(String name, String defaultValue) {
        String value = getServletConfig().getInitParameter(name);
        return value == null ? defaultValue : value;
    }
}
