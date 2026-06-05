package org.example.tracker;

import org.example.models.HttpRequest;
import org.example.models.HttpResponse;
import org.example.models.PeerInfo;

import java.util.List;

public class TrackerRouting {
    public HttpResponse getTrackerRouteResponse(HttpRequest trackerRequest){

        HttpResponse response = null;

        if(trackerRequest.getPath().equals("/register-file")){
            System.out.println("inside register-file route");
            String[] parts = trackerRequest.getBody().split("\\|");

            PeerInfo peer =
                    new PeerInfo(
                            parts[1],
                            Integer.parseInt(parts[2])
                    );

            TrackerRegistryService
                    .registerFile(
                            parts[0],
                            peer
                    );
            response = new HttpResponse(
                    200,
                    "text/plain",
                    "REGISTERED"
            );
        }
        else if(trackerRequest.getPath().startsWith("/peer")){
            System.out.println("inside peer route");
            String path = trackerRequest.getPath();
            String filename =
                    path.substring(
                            path.indexOf("=") + 1
                    );

            List<PeerInfo> peers = TrackerRegistryService.getPeersForFile(filename);

            if(peers == null || peers.isEmpty()){
                return new HttpResponse(
                        404,
                        "text/plain",
                        "NOT_FOUND"
                );
            }

            PeerInfo peer =
                    peers.get(0);

            String body =
                    "{\"host\":\""
                            + peer.getHost()
                            + "\",\"port\":"
                            + peer.getPort()
                            + "}";

            response = new HttpResponse(
                    200,
                    "application/json",
                    body
            );

        }
        return response;
    }
}
