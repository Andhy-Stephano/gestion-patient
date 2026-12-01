package mg.gestion.framework;

/**
 * Sprint 8 : representation d'un fichier envoye par un formulaire multipart.
 */
public class MapFile {

    private final String fileName;
    private final String contentType;
    private final byte[] content;

    public MapFile(String fileName, String contentType, byte[] content) {
        this.fileName = fileName;
        this.contentType = contentType;
        this.content = content == null ? new byte[0] : content;
    }

    public String getFileName() {
        return fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public byte[] getContent() {
        return content;
    }

    public long getSize() {
        return content.length;
    }

    public boolean isEmpty() {
        return content.length == 0;
    }
}
