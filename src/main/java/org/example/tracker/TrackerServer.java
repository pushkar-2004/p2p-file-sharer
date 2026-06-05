package org.example.tracker;

import org.example.models.HttpRequest;
import org.example.models.HttpResponse;
import org.example.models.PeerInfo;
import org.example.utils.HttpRequestParser;

import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

import static org.example.Main.buildHttpResponse;

public class TrackerServer implements Runnable {

    @Override
    public void run() {

        try {

            ServerSocket trackerSocket =
                    new ServerSocket(7000);

            System.out.println(
                    "Tracker Server running on port 7000"
            );



            while(true){

                Socket clientSocket =
                        trackerSocket.accept();

                System.out.println(
                        "Tracker connection accepted"
                );

                Thread thread =
                        new Thread(
                                () -> handleClient(clientSocket)
                        );

                thread.start();
            }

        } catch(Exception e){
            e.printStackTrace();
        }
    }

    private void handleClient(
            Socket clientSocket
    ) {

        try {

            System.out.println(
                    "Connected: "
                            + clientSocket.getRemoteSocketAddress()
            );

            OutputStream outputStream = clientSocket.getOutputStream();

            HttpRequest request = new HttpRequestParser().parse(clientSocket);

            HttpResponse response = new TrackerRouting().getTrackerRouteResponse(request);

            String httpResponse =
                    buildHttpResponse(response);

            outputStream.write(
                    httpResponse.getBytes()
            );

            outputStream.flush();

            clientSocket.close();

        } catch(Exception e){
            e.printStackTrace();
        }
    }
}