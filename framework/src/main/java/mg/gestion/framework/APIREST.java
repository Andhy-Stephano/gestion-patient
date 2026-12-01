package mg.gestion.framework;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Indique qu'une methode de controleur produit une reponse JSON au lieu d'une vue.
 * alreadyJson=true : la chaine retournee est deja du JSON valide.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface APIREST {
    boolean alreadyJson() default false;
}
