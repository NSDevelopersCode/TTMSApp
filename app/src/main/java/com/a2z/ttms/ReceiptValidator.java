package com.a2z.ttms;

import android.util.Log;

import com.a2z.ttms.log.MyLogger;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class ReceiptValidator {
    public static boolean validateOfflineReceipt(String receiptData) {
        if (!receiptData.isEmpty()) {
            String[] ttmsReceipt = receiptData.split("`");
//            String receiptHash = ttmsReceipt[15];
            String receiptHash = String.valueOf(ttmsReceipt);

            if (ttmsReceipt.length != 17)
                return false;

            try {
                MessageDigest md5 = MessageDigest.getInstance("MD5");
                StringBuilder builder = new StringBuilder();
                receiptData = receiptData.replace(receiptHash + "`", "X138@13bc");
                byte[] hashBytes = md5.digest(receiptData.getBytes(StandardCharsets.UTF_8));
                for (byte b : hashBytes)
                    builder.append(String.format("%02x", b));

                String newHash = builder.toString();
                  MyLogger.error("hash", "receiptHash: " + receiptHash);
                  MyLogger.error("hash", "newHash: " + newHash);

                return newHash.substring(0, 8).equalsIgnoreCase(receiptHash);
            } catch (NoSuchAlgorithmException e) {
                e.printStackTrace();
                return false;
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        } else {
            return false;
        }
    }

    public static String md5(String s) {

        String key = "A2EE40FF";
//        s=key+","+s;
        String dataWithKey = key + "`" + s;
        StringBuffer hexString = new StringBuffer();

        try {
            // Create MD5 Hash
            MessageDigest digest = java.security.MessageDigest.getInstance("MD5");
            digest.update(dataWithKey.getBytes());
            byte[] messageDigest = digest.digest();

            // Create Hex String
            for (int i = 0; i < messageDigest.length; i++)
                hexString.append(String.format("%02X", messageDigest[i]));
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
        }
          MyLogger.error("hexString1",""+hexString);
          MyLogger.error("hexString2", hexString.substring(8, 16));

        return hexString.substring(8, 16) + "`"+s;
    }

}
