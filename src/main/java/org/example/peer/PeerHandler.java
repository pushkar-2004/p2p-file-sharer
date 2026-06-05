package org.example.peer;

import java.io.*;
import java.net.Socket;

public class PeerHandler implements Runnable {

    private final Socket socket;

    public PeerHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {

        try{

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

//            PrintWriter writer = new PrintWriter(
//                    socket.getOutputStream(),
//                    true
//            );
            OutputStream outputStream = socket.getOutputStream();

            String request = reader.readLine();

            String[] parts = request.split(" ");

            String filename = parts[1];

            File file =
                    new File(
                            "uploads",
                            filename
                    );
            long fileSize = file.length();

            System.out.println("Peer Request = " + request);

            //writer.println("ACK");
            String header =
                    "FILE_SIZE "
                            + fileSize
                            + "\n";

            outputStream.write(
                    header.getBytes()
            );
            FileInputStream fis = new FileInputStream(file);

            byte[] buffer = new byte[4096];

            int bytesRead;

            while((bytesRead = fis.read(buffer)) != -1){

                outputStream.write(
                        buffer,
                        0,
                        bytesRead
                );
            }

            outputStream.flush();
            fis.close();

        } catch (Exception e) {
            System.err.println("Error handling peer connection: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                socket.close();
            } catch (Exception e) {
                System.err.println("Failed to close socket");
            }
        }
    }
}