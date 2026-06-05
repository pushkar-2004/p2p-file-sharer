package org.example.models;

import java.util.Map;

public class HttpRequest {

    private String method;
    private String path;
    private Map<String, String> headers;
    private String body;
    private byte[] bodyBytes;

    public HttpRequest(
            String method,
            String path,
            Map<String, String> headers,
            String body,
            byte[] bodyBytes
    ) {
        this.method = method;
        this.path = path;
        this.headers = headers;
        this.body = body;
        this.bodyBytes = bodyBytes;
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public String getBody() {
        return body;
    }

    public byte[] getBodyBytes(){
        return bodyBytes;
    }
}
