package org.example;


import org.example.models.HttpRequest;
import org.example.models.HttpResponse;
import org.example.models.PeerInfo;
import org.example.models.Routing;
import org.example.peer.PeerServer;
import org.example.tracker.TrackerClient;
import org.example.tracker.TrackerServer;
import org.example.utils.HttpRequestParser;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

import java.util.Map;

public class Main {

    public static void main(String[] args) {

        try {

            int httpPort = Integer.parseInt(args[0]);
            System.out.println(httpPort);

            new Thread(
                    new TrackerServer()
            ).start();

            new Thread(
                    new PeerServer()
            ).start();

            Thread.sleep(1000);

            registerExistingFiles();

            ServerSocket serverSocket = new ServerSocket(httpPort);
            System.out.println("HTTP Server running on port "+httpPort);


            while (true) {

                Socket clientSocket = serverSocket.accept();
                Thread thread = new Thread(() -> handleClient(clientSocket));
                thread.start();

            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void handleClient(Socket clientSocket) {

        try {

            OutputStream outputStream = clientSocket.getOutputStream();

            HttpRequest request = new HttpRequestParser().parse(clientSocket);
            HttpResponse responseRoute = new Routing().getRoutesResponse(request);
            String response = buildHttpResponse(responseRoute);

            outputStream.write(response.getBytes());
            outputStream.flush();
            clientSocket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String buildHttpResponse(HttpResponse response) {

        String statusText;

        switch(response.getStatusCode()) {

            case 200:
                statusText = "OK";
                break;

            case 404:
                statusText = "Not Found";
                break;

            case 500:
                statusText = "Internal Server Error";
                break;

            default:
                statusText = "";
        }

        String body = response.getBody();

        StringBuilder builder = new StringBuilder();

        builder.append("HTTP/1.1 ")
                .append(response.getStatusCode())
                .append(" ")
                .append(statusText)
                .append("\r\n");

        builder.append("Content-Type: ")
                .append(response.getContentType())
                .append("\r\n");

        builder.append("Content-Length: ")
                .append(body.length())
                .append("\r\n");

        builder.append(
                "Access-Control-Allow-Origin: *\r\n"
        );

        builder.append(
                "Access-Control-Allow-Methods: GET, POST, OPTIONS\r\n"
        );

        builder.append(
                "Access-Control-Allow-Headers: Content-Type\r\n"
        );

        // Add custom headers
        if(response.getHeaders() != null) {

            for(Map.Entry<String,String> entry :
                    response.getHeaders().entrySet()) {

                builder.append(entry.getKey())
                        .append(": ")
                        .append(entry.getValue())
                        .append("\r\n");
            }
        }

        builder.append("\r\n");

        builder.append(body);

        return builder.toString();
    }

    public static void registerExistingFiles() {

        File uploadDir =
                new File("uploads");

        if(!uploadDir.exists()) {
            return;
        }

        File[] files =
                uploadDir.listFiles();

        if(files == null) {
            return;
        }

        for(File file : files) {

            if(file.isFile()) {

                System.out.println(
                        "Registering: "
                                + file.getName()
                );

                new TrackerClient()
                        .registerFile(
                                file.getName(),
                                "localhost",
                                PeerServer.getPeerPort()
                        );
            }
        }
    }

}

