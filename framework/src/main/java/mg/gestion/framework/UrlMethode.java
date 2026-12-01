package mg.gestion.framework;

import java.util.Objects;

/**
 * Sprint 3 : cle composite URL + methode HTTP utilisee pour identifier une route.
 */
public class UrlMethode {

    private final String url;
    private final HttpMethod methode;

    public UrlMethode(String url, HttpMethod methode) {
        this.url = url;
        this.methode = methode;
    }

    public String getUrl() {
        return url;
    }

    public HttpMethod getMethode() {
        return methode;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof UrlMethode)) {
            return false;
        }
        UrlMethode other = (UrlMethode) obj;
        return Objects.equals(this.url, other.url) && this.methode == other.methode;
    }

    @Override
    public int hashCode() {
        return Objects.hash(url, methode);
    }

    @Override
    public String toString() {
        return methode + " " + url;
    }
}
