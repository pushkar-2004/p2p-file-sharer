package org.example.services;

import org.example.models.PeerInfo;

import java.util.HashMap;
import java.util.Map;

public class PeerRegistryService {

    private static final Map<String, PeerInfo> registry = new HashMap<>();

    public static void registerFile(
            String filename,
            String host,
            int port
    ) {

        System.out.println(
                filename
                        + " -> "
                        + host
                        + ":"
                        + port
        );

        registry.put(
                filename,
                new PeerInfo(host, port)
        );
    }

    public static PeerInfo getPeerForFile(String filename) {
//        registry.put(
//                "fruits.txt",
//                new PeerInfo(host,port)
//        );
        return registry.get(filename);
    }
}