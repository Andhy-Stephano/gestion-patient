package mg.gestion.framework;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Conserve les controleurs detectes et la table de routage construite au demarrage.
 */
public class MappingRegistry {

    private final List<Class<?>> controllers;
    private final Map<UrlMethode, RouteMapping> exactRoutes;
    private final List<RouteMapping> patternRoutes;

    public MappingRegistry(List<Class<?>> controllers,
            Map<UrlMethode, RouteMapping> exactRoutes,
            List<RouteMapping> patternRoutes) {
        this.controllers = controllers;
        this.exactRoutes = exactRoutes;
        this.patternRoutes = patternRoutes;
    }

    public List<Class<?>> getControllers() {
        return Collections.unmodifiableList(controllers);
    }

    public List<RouteMapping> getRoutes() {
        List<RouteMapping> all = new ArrayList<>(exactRoutes.values());
        all.addAll(patternRoutes);
        return Collections.unmodifiableList(all);
    }

    /**
     * Cherche une route exacte, puis une route a motif ({id}).
     */
    public RouteMatch findRoute(String url, HttpMethod httpMethod) {
        RouteMapping exact = exactRoutes.get(new UrlMethode(url, httpMethod));
        if (exact != null) {
            return new RouteMatch(exact, new LinkedHashMap<>());
        }

        for (RouteMapping route : patternRoutes) {
            if (route.getHttpMethod() != httpMethod) {
                continue;
            }
            Map<String, String> variables = route.matchPath(url);
            if (variables != null) {
                return new RouteMatch(route, variables);
            }
        }
        return null;
    }

    public String getExistingUrls() {
        List<RouteMapping> all = getRoutes();
        if (all.isEmpty()) {
            return "aucune URL disponible";
        }
        StringBuilder builder = new StringBuilder();
        for (RouteMapping route : all) {
            if (builder.length() > 0) {
                builder.append(", ");
            }
            builder.append(route.getHttpMethod()).append(' ').append(route.getUrl());
        }
        return builder.toString();
    }
}
