package org.example.utils;

import org.example.models.HttpRequest;

import java.io.*;
import java.net.Socket;
import java.net.http.HttpResponse;
import java.util.Arrays;
import java.util.HashMap;

public class HttpRequestParser {

    public HttpRequest parse(Socket clientSocket) throws IOException {

        InputStream inputStream = clientSocket.getInputStream();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        byte[] buffer = new byte[1024];

        int headerEnd = -1;

        while(headerEnd == -1) {

            int bytesRead = inputStream.read(buffer);

            if(bytesRead == -1) {
                break;
            }

            baos.write(
                    buffer,
                    0,
                    bytesRead
            );

            byte[] data = baos.toByteArray();

            headerEnd = findHeaderEnd(data);
        }

        if(headerEnd == -1){
            throw new IOException("Invalid HTTP request: header terminator not found");
        }

        byte[] headerBytes =
                Arrays.copyOfRange(
                        baos.toByteArray(),
                        0,
                        headerEnd
                );

        String headerText = new String(headerBytes);

        System.out.println("------ HTTP REQUEST ------");
        System.out.println(headerEnd);

        String[] lines = headerText.split("\r\n");
        String[] parts = lines[0].split(" ");

        String method = parts[0];
        String path = parts[1];

        StringBuffer tempPath = new StringBuffer();
        for(int i=1;i<parts.length;i++){
            if(parts[i].startsWith("HTTP")){
                break;
            }
            if(tempPath.length() > 0) {
                tempPath.append(" ");
            }

            tempPath.append(parts[i]);
        }

        path = tempPath.toString();

        System.out.println("Method: " + method);
        System.out.println("Path: " + path);

        HashMap<String, String> headers = new HashMap<>();

        for(int i = 1;i < lines.length;i++){
            int separatorIndex = lines[i].indexOf(":");

            if(separatorIndex > 0) {

                String key = lines[i].substring(0, separatorIndex).trim();
                String value = lines[i].substring(separatorIndex + 1).trim();
                headers.put(key, value);

            }
        }

        String contentLengthHeader = headers.get("Content-Length");
        String requestBody = "";
        int contentLength = 0;
        byte[] allData = baos.toByteArray();
        int bodyStart = headerEnd+4;


        if(contentLengthHeader != null) {

            contentLength = Integer.parseInt(contentLengthHeader);

            int bodyLeftToRead = contentLength-Math.max(allData.length-bodyStart,0);

            while(bodyLeftToRead>0){

                int bytesRead = inputStream.read(buffer,0,Math.min(bodyLeftToRead,1024));

                if(bytesRead == -1) {
                    break;
                }

                bodyLeftToRead-=bytesRead;

                baos.write(
                        buffer,
                        0,
                        bytesRead
                );

            }

        }

        allData = baos.toByteArray();

        byte[] bodyBytes = Arrays.copyOfRange(
                allData,
                bodyStart,
                allData.length
        );

        requestBody = new String(bodyBytes);

        System.out.println("Body Bytes = " + bodyBytes.length);
        System.out.println("Content length = " + contentLength);

        return new HttpRequest(
                method,
                path,
                headers,
                requestBody,
                bodyBytes
        );
    }

    public static int findHeaderEnd(byte[] data){
        for(int i=0;i<data.length-3;i++) {

            if(
                    data[i]   == '\r' &&
                            data[i+1] == '\n' &&
                            data[i+2] == '\r' &&
                            data[i+3] == '\n'
            ) {
                return i;
            }
        }
        return -1;
    }

}
