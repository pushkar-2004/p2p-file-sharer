package org.example.tracker;

import org.example.models.PeerInfo;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class TrackerClient {

    public PeerInfo getPeerForFile(String filename) {

        try {

            Socket socket =
                    new Socket(
                            "localhost",
                            7000
                    );

            PrintWriter writer =
                    new PrintWriter(
                            socket.getOutputStream(),
                            true
                    );

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(
                                    socket.getInputStream()
                            )
                    );

            writer.print(
                    "GET /peer?file="
                            + filename
                            + " HTTP/1.1\r\n"
                            + "Host: localhost\r\n"
                            + "\r\n"
            );

            writer.flush();

            String line;
            String body = null;

            while((line = reader.readLine()) != null){

                if(!line.isBlank()){
                    body = line;
                }
            }

            socket.close();

            if(body == null){
                return null;
            }

            String host =
                    body.split("\"host\":\"")[1]
                            .split("\"")[0];

            String portText =
                    body.split("\"port\":")[1]
                            .replace("}", "");

            int port =
                    Integer.parseInt(
                            portText.trim()
                    );

            return new PeerInfo(
                    host,
                    port
            );

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    public void registerFile(
            String filename,
            String host,
            int port
    ) {

        try {

            Socket socket =
                    new Socket(
                            "localhost",
                            7000
                    );

            PrintWriter writer =
                    new PrintWriter(
                            socket.getOutputStream(),
                            true
                    );

            String body =
                    filename
                            + "|"
                            + host
                            + "|"
                            + port;

            writer.print(
                    "POST /register-file HTTP/1.1\r\n"
                            + "Host: localhost\r\n"
                            + "Content-Length: "
                            + body.length()
                            + "\r\n"
                            + "\r\n"
                            + body
            );

            writer.flush();

            BufferedReader reader =
                    new BufferedReader(
                            new InputStreamReader(
                                    socket.getInputStream()
                            )
                    );

            String line;

            while((line = reader.readLine()) != null){

                System.out.println(line);

            }

            socket.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}