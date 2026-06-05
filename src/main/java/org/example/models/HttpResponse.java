package org.example.models;

import java.util.Map;

public class HttpResponse {

    private int statusCode;
    private String contentType;
    private String body;
    private Map<String,String> headers;

    public HttpResponse(
            int statusCode,
            String contentType,
            String body
    ) {
        this.statusCode = statusCode;
        this.contentType = contentType;
        this.body = body;
    }

    public HttpResponse(
            int statusCode,
            String contentType,
            String body,
            Map<String,String> headers
    ) {
        this.statusCode = statusCode;
        this.contentType = contentType;
        this.body = body;
        this.headers=headers;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getContentType() {
        return contentType;
    }

    public String getBody() {
        return body;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

}