package org.example.peer;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class PeerServer implements Runnable {

    private static int peerPort ;

    @Override
    public void run() {
        ServerSocket serverSocket =
                null;
        try {
            serverSocket = new ServerSocket(0);
            peerPort = serverSocket.getLocalPort();
            System.out.println(
                    "Peer Server running on port "
                            + serverSocket.getLocalPort()
            );
            while(true){

                Socket peerSocket = serverSocket.accept();

                new Thread(
                        new PeerHandler(
                                peerSocket
                        )
                ).start();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }

    public static int getPeerPort(){
        return peerPort;
    }

}
