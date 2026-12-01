package mg.gestion.framework;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Sprint 10 / 10 bis : exige que l'utilisateur soit authentifie.
 * Si roles() est vide, etre connecte suffit.
 * Sinon, l'utilisateur doit posseder au moins un des roles indiques.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Authentified {
    String[] roles() default {};
}
