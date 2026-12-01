package mg.gestion.framework;

import java.util.HashMap;
import java.util.Map;

/**
 * Sprint 5 : modele de reponse qui associe un nom logique de vue a des donnees.
 * Les donnees sont placees dans la requete avant le forward vers la JSP.
 */
public class ModelAndView {
    private String view;
    private final Map<String, Object> data;

    public ModelAndView(String view) {
        this.view = view;
        this.data = new HashMap<>();
    }

    public String getView() {
        return view;
    }

    public void setView(String view) {
        this.view = view;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public ModelAndView addAttribute(String key, Object value) {
        data.put(key, value);
        return this;
    }

    public ModelAndView addAttribut(String key, Object value) {
        return addAttribute(key, value);
    }
}
