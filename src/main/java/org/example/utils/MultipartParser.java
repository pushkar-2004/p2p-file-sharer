package org.example.utils;

import org.example.models.UploadedFile;

import java.util.Arrays;

public class MultipartParser {

    public static UploadedFile parse(byte[] requestBodyByte, String contentType) {

        String requestBody = new String(requestBodyByte);


//        System.out.println(requestBody);
        String filename = null;
        String[] lines = requestBody.split("\r\n");

        for(String line : lines) {

            if(line.contains("filename=\"")) {
                int start = line.indexOf("filename=\"") + "filename=\"".length();
                int end = line.indexOf("\"", start);
                filename = line.substring(start, end);
                break;
            }

        }

        String boundary = contentType.split("boundary=")[1];
        String separator = "\r\n\r\n";

        int contentStart = requestBody.indexOf(separator);
        contentStart += separator.length();

        String endingBoundary = "\r\n--" + boundary;

        int contentEnd = requestBody.indexOf(endingBoundary, contentStart);


        contentStart = indexInBodyByte(requestBodyByte,"\r\n\r\n")+4;
        contentEnd = indexInBodyByte(requestBodyByte,endingBoundary);


        byte[] fileBytes =
                Arrays.copyOfRange(
                        requestBodyByte,
                        contentStart,
                        contentEnd
                );

        return new UploadedFile(filename, fileBytes);
    }

    public static int indexInBodyByte(byte[] requestBodyByte,String pattern){
        byte[] target = pattern.getBytes();
        int n = requestBodyByte.length;
        int m = target.length;
        for(int i=0;i<=n-m;i++){
            boolean flag = true;
            for(int j=0;j<m;j++){

                if(i+j<n && requestBodyByte[i+j]!=target[j]){
                    flag=false;
                    break;
                }

            }
            if(flag){
                return i;
            }
        }
        return -1;
    }

}