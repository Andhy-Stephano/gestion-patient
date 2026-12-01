package mg.gestion.framework;

import jakarta.servlet.http.HttpSession;

/**
 * Sprint 9 : enveloppe de session pour eviter l'usage direct de HttpSession
 * dans les controleurs. Ecrit directement dans la session HTTP reelle.
 */
public class MySession {

    private final HttpSession session;

    public MySession(HttpSession session) {
        this.session = session;
    }

    public void setAttribute(String name, Object value) {
        session.setAttribute(name, value);
    }

    public Object getAttribute(String name) {
        return session.getAttribute(name);
    }

    public <T> T getAttribute(String name, Class<T> type) {
        Object value = session.getAttribute(name);
        return value == null ? null : type.cast(value);
    }

    public void removeAttribute(String name) {
        session.removeAttribute(name);
    }

    public void invalidate() {
        session.invalidate();
    }

    public String getId() {
        return session.getId();
    }

    public boolean isNew() {
        return session.isNew();
    }
}
