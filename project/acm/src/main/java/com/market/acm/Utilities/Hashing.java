package com.market.acm.Utilities;

import java.security.MessageDigest;

public class Hashing {
    public static String hashPassword(String password) {
        StringBuilder hexString = new StringBuilder();
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedhash = digest.digest(password.getBytes());
            for (byte b : encodedhash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
        } catch (Exception exception) {
            System.out.println(exception.getMessage());
        }
        return hexString.toString();
    }













}