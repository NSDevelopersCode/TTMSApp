package com.a2z.ttms.utils;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.sp.SP;

import java.io.IOException;
import java.net.InetAddress;

public class NetworkUtils {
    public static boolean executeCommand(String ipAddress) {
        System.out.println("executeCommand");
        Runtime runtime = Runtime.getRuntime();
        try {
            Process mIpAddrProcess = runtime.exec("/system/bin/ping -c 1 " + ipAddress);
            int mExitValue = mIpAddrProcess.waitFor();
            System.out.println(" mExitValue " + mExitValue);
            return mExitValue == 0;
        } catch (InterruptedException ignore) {
            ignore.printStackTrace();
            System.out.println(" Exception:" + ignore);
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println(" Exception:" + e);
        }
        return false;
    }

    public static boolean ping(Context context) {
        boolean isPingSuccess = true;
//        SP sp = new SP();
//
//        String IP1 = sp.loadPreferences(context, Constants.spIP1);
//        String IP2 = sp.loadPreferences(context, Constants.spIP2);
//        String IP3 = sp.loadPreferences(context, Constants.spIP3);
//
//
////        String IP1  ="1";
////        String IP2  ="2";
////        String IP3  ="3";
//        if (!(IP1.equals(Constants.empty) || IP2.equals(Constants.empty) || IP3.equals(Constants.empty))) {
//            boolean firstIpPing = NetworkUtils.executeCommand(IP1);
//              MyLogger.error("isConnectedToThisServer", "firstIpPing: res : => " + firstIpPing);
//            if (!firstIpPing) {
//                isPingSuccess = false;
//                boolean secondIpPing = NetworkUtils.executeCommand(IP2);
//                  MyLogger.error("isConnectedToThisServer", "secondIpPing: res : => " + secondIpPing);
//                if (!secondIpPing) {
//                    isPingSuccess = false;
//                    boolean thirdIpPing = NetworkUtils.executeCommand(IP3);
//                      MyLogger.error("isConnectedToThisServer", "thirdIpPing: res : => " + thirdIpPing);
//                    if (!thirdIpPing) {
//                        isPingSuccess = false;
//                        Toast.makeText(context, "Ping: Server Error ", Toast.LENGTH_SHORT).show();
//                    } else {
//                        isPingSuccess = true;
//                    }
//                } else {
//                    isPingSuccess = true;
//                }
//            } else {
//                isPingSuccess = true;
//            }
//        } else {
//            Toast.makeText(context, "no ip address found", Toast.LENGTH_SHORT).show();
//        }
        return isPingSuccess;
    }
}
