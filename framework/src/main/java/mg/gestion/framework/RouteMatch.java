package mg.gestion.framework;

import java.util.Map;

/**
 * Resultat de la recherche d'une route : la route et les variables de chemin
 * extraites (par exemple id=7 pour "/api/patient/{id}").
 */
public class RouteMatch {

    private final RouteMapping route;
    private final Map<String, String> pathVariables;

    public RouteMatch(RouteMapping route, Map<String, String> pathVariables) {
        this.route = route;
        this.pathVariables = pathVariables;
    }

    public RouteMapping getRoute() {
        return route;
    }

    public Map<String, String> getPathVariables() {
        return pathVariables;
    }
}
