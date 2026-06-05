package org.example.models;

public class UploadedFile {

    private String filename;
    private byte[] content;

    public UploadedFile(
            String filename,
            byte[] content
    ) {
        this.filename = filename;
        this.content = content;
    }

    public String getFilename() {
        return filename;
    }

    public byte[] getContent() {
        return content;
    }
}
