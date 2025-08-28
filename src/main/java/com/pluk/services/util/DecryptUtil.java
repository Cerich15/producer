package com.pluk.services.util;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.Security;
import java.util.Arrays;
import java.util.Base64;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.stereotype.Component;

import com.pluk.services.config.EncryptionConfig;
import org.springframework.beans.factory.annotation.Autowired;

@Component
public class DecryptUtil {
    private EncryptionConfig encryptionConfig;
    // private final String CYPHER_ALGO = "AES/CBC/PKCS5Padding";
    private final String CYPHER_ALGO;
    private final String HASH_ALGO;
    private final String BUFFER_ENCODING;
    private final String FILE_ENCODING;

    @Autowired
    public DecryptUtil(EncryptionConfig encryptionConfig){
        this.encryptionConfig = encryptionConfig;
        this.HASH_ALGO = encryptionConfig.getHashAlgo();
        this.CYPHER_ALGO = encryptionConfig.getCypherAlgo();
        this.BUFFER_ENCODING = encryptionConfig.getBufferEncoding();
        this.FILE_ENCODING = encryptionConfig.getFileEncoding();
        Security.addProvider(new BouncyCastleProvider());
    }

    public String decryptText(String keyStr, String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance(HASH_ALGO);
            byte[] hash = digest.digest(keyStr.getBytes(StandardCharsets.UTF_8));
    
            byte[] contents;
            try {
                contents = Base64.getUrlDecoder().decode(text);
            } catch (IllegalArgumentException e) {
                System.err.println("Invalid base64 input: " + e);
                return null;
            }
    
            if (contents.length < 16) {
                throw new IllegalArgumentException("Input data is too short");
            }
    
            byte[] iv = Arrays.copyOfRange(contents, 0, 16);
            byte[] textBytes = Arrays.copyOfRange(contents, 16, contents.length);
    
            SecretKeySpec key = new SecretKeySpec(hash, "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(iv);
    
            Cipher cipher = Cipher.getInstance(CYPHER_ALGO, "BC");
            cipher.init(Cipher.DECRYPT_MODE, key, ivSpec);
    
            byte[] decrypted = cipher.doFinal(textBytes);
    
            return new String(decrypted, StandardCharsets.UTF_8);
    
        } catch (Exception e) {
            System.err.println("An error occurred: " + e);
            return null;
        }
    }

}
