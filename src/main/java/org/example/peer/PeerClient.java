package org.example.peer;

import java.io.*;
import java.net.Socket;

public class PeerClient {

    public void downloadFile(
            String host,
            int port,
            String filename
    ) {

        try {

            System.out.println("inside downlaod file");

            Socket socket =
                    new Socket(
                            host,
                            port
                    );

            PrintWriter writer =
                    new PrintWriter(
                            socket.getOutputStream(),
                            true
                    );

            InputStream inputStream =
                    socket.getInputStream();

            writer.println(
                    "GET_FILE "
                            + filename
            );

            ByteArrayOutputStream headerBuffer =
                    new ByteArrayOutputStream();

            int b;

            while((b = inputStream.read()) != -1){

                if(b == '\n'){
                    break;
                }

                headerBuffer.write(b);
            }

            String header = headerBuffer.toString();

            System.out.println(header);

            long fileSize =
                    Long.parseLong(
                            header.split(" ")[1]
                    );

            File downloadDir =
                    new File("downloads");

            if(!downloadDir.exists()){
                downloadDir.mkdirs();
            }

            FileOutputStream fos =
                    new FileOutputStream(
                            "downloads/"
                                    + filename
                    );

            byte[] buffer =
                    new byte[4096];

            long bytesRemaining =
                    fileSize;

            while(bytesRemaining > 0){

                int bytesRead =
                        inputStream.read(
                                buffer,
                                0,
                                (int)Math.min(
                                        buffer.length,
                                        bytesRemaining
                                )
                        );

                if(bytesRead == -1){
                    break;
                }

                fos.write(
                        buffer,
                        0,
                        bytesRead
                );

                bytesRemaining -= bytesRead;
            }

            fos.close();
            socket.close();

            System.out.println(
                    "Downloaded: "
                            + filename
            );

        } catch(Exception e){
            e.printStackTrace();
        }
    }
}