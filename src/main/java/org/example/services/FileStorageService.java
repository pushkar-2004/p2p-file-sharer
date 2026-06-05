package org.example.services;

import org.example.models.UploadedFile;
import org.example.peer.PeerServer;
import org.example.tracker.TrackerClient;

import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.nio.file.Files;

public class FileStorageService {

    public static void save(UploadedFile uploadedFile) throws Exception {

        File uploadDir = new File("uploads");

        if(!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        File file = new File(uploadDir, uploadedFile.getFilename());

        FileOutputStream fos = new FileOutputStream(file);

        fos.write(uploadedFile.getContent());

        fos.close();

        System.out.println(
                "Saved: "
                        + file.getAbsolutePath()
        );
        try {

            new TrackerClient()
                    .registerFile(
                            uploadedFile.getFilename(),
                            "localhost",
                            PeerServer.getPeerPort()
                    );

        } catch(Exception e) {

            System.out.println(
                    "Tracker registration failed"
            );

            e.printStackTrace();
        }
    }

    public static String[] getAllFiles() {

        File uploadDir = new File("uploads");

        if(!uploadDir.exists()) {
            return new String[0];
        }

        return uploadDir.list();
    }

    public static String readFile(String fileName) throws Exception {

        File file =
                new File(
                        "uploads",
                        fileName
                );

        if(!file.exists()) {
            return null;
        }

        return Files.readString(
                file.toPath()
        );
    }

}