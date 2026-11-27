package com.jobintel.processor.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;

public final class JobFingerprint {

    private JobFingerprint() {

    }

    public static String of(String company, String title, String location){
        String input = normalize(company) + "|" + normalize(title) + "|" + normalize(location);
        try{
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(input.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex){
            throw new IllegalStateException("SHA-256 algorithm is not available", ex);
        }
    }

    //This method converts text into lower case and strips all non letter, non-numeric
    //characters for consistent fingerprinting
    private static String normalize(String value){
        if(value == null){
            return "";
        }
        return value.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]", "");
    }

}
