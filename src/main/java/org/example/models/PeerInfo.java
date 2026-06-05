package org.example.models;

public class PeerInfo {

    private String host;
    private int port;

    public PeerInfo(
            String host,
            int port
    ) {
        this.host = host;
        this.port = port;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }
    @Override
    public String toString() {
        return "PeerInfo{" +
                "host='" + host + '\'' +
                ", port=" + port +
                '}';
    }
}