package com.pluk.services.config;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.IOException;
import org.springframework.stereotype.Component;

@Component
public class HashicorpVaultService {

    public String getSecretValue(String path, String key) {
        String secretPath = "/etc/secrets/" + path;
        String secretFile = secretPath + "/" + key;

        try {
            if (Files.exists(Paths.get(secretFile))) {
                return new String(Files.readAllBytes(Paths.get(secretFile))).trim();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }

        return null;
    }
}