package org.example.models;

import org.example.handlers.DownloadHandler;
import org.example.handlers.HomeHandler;
import org.example.handlers.UploadHandler;
import org.example.peer.PeerClient;
import org.example.peer.PeerServer;
import org.example.services.FileStorageService;
import org.example.services.PeerRegistryService;
import org.example.tracker.TrackerClient;
import org.example.utils.MultipartParser;

import java.io.BufferedReader;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class Routing {

    FileStorageService fss = new FileStorageService();

    public  HttpResponse getRoutesResponse(HttpRequest request) throws Exception {

        StringBuffer html = new StringBuffer("");
        HttpResponse response = null;

        if (request.getPath().equals("/")) {

            html = new StringBuffer(HomeHandler.handle());
            response = new HttpResponse(200,"text/html",html.toString());

        }

        else if (request.getPath().equals("/upload")) {


            if(request.getMethod().equals("GET")){

                html = new StringBuffer(UploadHandler.handle());
                response = new HttpResponse(200,"text/html",html.toString());

            }

            else if(request.getMethod().equals("POST")){

                System.out.println("UPLOAD REQUEST RECEIVED");

                UploadedFile uploadedFile = MultipartParser.parse(
                        request.getBodyBytes(),
                        request.getHeaders()
                                .get("Content-Type")
                );

                System.out.println(uploadedFile.getFilename());
//                System.out.println(new String(uploadedFile.getContent()));

                File uploadDir = new File("uploads");

                if(!uploadDir.exists()){
                    uploadDir.mkdirs();
                }

                fss.save(uploadedFile);

                PeerRegistryService.registerFile(
                        uploadedFile.getFilename(),
                        "localhost",
                        PeerServer.getPeerPort()
                );

                html = new StringBuffer("<html><body><h1>Upload Received</h1></body></html>");
                response = new HttpResponse(
                        200,
                        "text/html",
                        html.toString()
                );
            }

        }

        else if (request.getPath().startsWith("/download")) {

            html = new StringBuffer(DownloadHandler.handle());
            String fullPath = request.getPath();

            if(fullPath.contains("?")){
                String[] pathParts = fullPath.split("\\?");
                String route = pathParts[0];
                String queryString = pathParts[1];
                String fileName = queryString.split("=")[1];
                System.out.println(
                        "Requested file = "
                                + fileName
                );
                String content = FileStorageService.readFile(fileName);
                System.out.println(content);
                Map<String,String> headers = new HashMap<>();

                headers.put(
                        "Content-Disposition",
                        "attachment; filename=\""
                                + fileName
                                + "\""
                );

                response =
                        new HttpResponse(
                                200,
                                "text/plain",
                                content,
                                headers
                        );

            }

        }

        else if (request.getPath().equals("/echo")){
            html = new StringBuffer("<h1>Echo Route</h1>");
            response = new HttpResponse(
                    200,
                    "text/html",
                    html.toString()
            );

        }

        else if(request.getPath().equals("/files")){
            String[] files = fss.getAllFiles();
//            StringBuilder html1 = new StringBuilder();

            html.append("<html><body>");
            html.append("<h1>Uploaded Files</h1>");
            html.append("<ul>");

            for(String file : files) {
                System.out.println(file);
                html.append("<li>")
                        .append("<a href=\"/download?file=")
                        .append(file)
                        .append("\">")
                        .append(file)
                        .append("</a>")
                        .append("</li>");
            }

            html.append("</ul>");
            html.append("</body></html>");
            response = new HttpResponse(
                    200,
                    "text/html",
                    html.toString()
            );

        }

        else if (request.getPath().equals("/api/files")){
            String[] files = FileStorageService.getAllFiles();
            StringBuilder json = new StringBuilder();

            json.append("[");
            for(int i = 0; i < files.length; i++) {

                json.append("\"")
                        .append(files[i])
                        .append("\"");

                if(i < files.length - 1) {
                    json.append(",");
                }
            }
            json.append("]");
            response =
                    new HttpResponse(
                            200,
                            "application/json",
                            json.toString()
                    );
        }

        else if(request.getPath().equals("/peer-download")){

            String filename = request.getBody().trim();
            //PeerInfo peer = PeerRegistryService.getPeerForFile(filename);
            PeerInfo peer = new TrackerClient()
                    .getPeerForFile(
                            filename
                    );

            System.out.println(
                    "Tracker returned: "
                            + peer
            );

            System.out.println(filename);

            if(peer == null){

                response =
                        new HttpResponse(
                                404,
                                "application/json",
                                "{\"success\":false}"
                        );

                return response;
            }
            System.out.println("to enter peer client from routes");
            System.out.println(peer.getHost());
            System.out.println(peer.getPort());
            new PeerClient()
                    .downloadFile(
                            peer.getHost(),
                            peer.getPort(),
                            filename
                    );
            response =
                    new HttpResponse(
                            200,
                            "application/json",
                            "{\"success\":true}"
                    );
        }

        else if(request.getPath().startsWith("/peer")){

            String fullPath = request.getPath();

            String fileName = "";

            if(fullPath.contains("?")) {

                String[] pathParts = fullPath.split("\\?");
                String queryString = pathParts[1];
                fileName = queryString.split("=")[1];

                PeerInfo peer = PeerRegistryService.getPeerForFile(fileName);

                if(peer == null) {

                    response =
                            new HttpResponse(
                                    404,
                                    "application/json",
                                    "{\"error\":\"File not found\"}"
                            );

                    return response;
                }

                String json =
                        "{"
                                + "\"host\":\""
                                + peer.getHost()
                                + "\","
                                + "\"port\":"
                                + peer.getPort()
                                + "}";
                response =
                        new HttpResponse(
                                200,
                                "application/json",
                                json
                        );
            }
        }

        else {

            html = new StringBuffer("<html><body>" +
                    "<h1>404 Not Found</h1>" +
                    "</body></html>");
            response = new HttpResponse(
                    404,
                    "text/html",
                    html.toString()
            );
        }

        return response;
    }
}
