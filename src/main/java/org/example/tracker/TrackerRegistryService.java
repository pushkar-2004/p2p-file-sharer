package org.example.tracker;

import org.example.models.PeerInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TrackerRegistryService {

    private static final
    Map<String, List<PeerInfo>> registry =
            new HashMap<>();



    public static void registerFile(
            String filename,
            PeerInfo peer
    ) {
        System.out.println("inside tracker registry service registerfile");
        System.out.println(filename);
        System.out.println(peer.toString());

        registry
                .computeIfAbsent(
                        filename,
                        k -> new ArrayList<>()
                )
                .add(peer);

        System.out.println(
                filename
                        + " -> "
                        + peer.getHost()
                        + ":"
                        + peer.getPort()
        );
    }

    public static List<PeerInfo> getPeersForFile(
            String filename
    ) {
        return registry.get(filename);
    }
}