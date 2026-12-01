package mg.gestion.framework;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Sprint 7 : indique le nom du parametre HTTP a lier a un argument de methode
 * ou a un champ d'objet. Sans cette annotation, le nom Java du parametre/champ
 * est utilise (compilation avec l'option -parameters).
 */
@Target({ElementType.PARAMETER, ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequestParam {
    String value() default "";
}
