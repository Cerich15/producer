package com.pluk.services.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Data
@Component
public class EncryptionConfig {

    @Autowired
    private HashicorpVaultService vaultService;
    private String KEK;
    private String EDEK;

    
    @Value("${KEK.PATH:dqm}")
    private String kekPath;

    @Value("${EDEK.PATH:dqm}")
    private String edekPath;

    @PostConstruct
    public void retrieveSecretsFromVault() {
        KEK = vaultService.getSecretValue(kekPath, "KEK");
        EDEK = vaultService.getSecretValue(edekPath, "EDEK");

    }


    @Value("${KEY.LEN:64}")
    private String KeyLen;

    @Value("${IV.LEN:16}")
    private String IVLen;

    @Value("${HASH.ALGO:**}")
    private String HashAlgo;

    @Value("${CYPHER.ALGO:**}")
    private String CypherAlgo;
    
    @Value("${BUFFER.ENCODING:**}")
    private String BufferEncoding;

    @Value("${FILE.ENCODING:**}")
    private String FileEncoding;

    // @Value("${EDEK:**}")
    // private String EDEK;

    // @Value("${KEK:**}")
    // private String KEK;

}
