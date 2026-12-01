package mg.gestion.framework;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Associe une URL (et une methode HTTP) a une methode de controleur.
 * L'URL peut contenir des variables de chemin, par exemple "/api/patient/{id}".
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface UrlMapping {
    String value();

    HttpMethod methode() default HttpMethod.GET;
}
