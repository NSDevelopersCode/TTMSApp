package com.a2z.ttms.utils;

import android.app.usage.NetworkStats;
import android.app.usage.NetworkStatsManager;
import android.content.Context;
import android.net.ConnectivityManager;
import android.os.RemoteException;
import android.util.Log;

import com.a2z.ttms.log.MyLogger;

public class DataUsageUtils {

    public static long getDataUsage(Context context) {
        NetworkStatsManager networkStatsManager = null;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            networkStatsManager = (NetworkStatsManager) context.getSystemService(Context.NETWORK_STATS_SERVICE);
        }

        try {
            NetworkStats networkStats = networkStatsManager.querySummary(
                    ConnectivityManager.TYPE_MOBILE,
                    null,
                    0,
                    System.currentTimeMillis()
            );
              MyLogger.error("networkStats001",""+networkStats.hasNextBucket());

            if (networkStats != null) {
                while (networkStats.hasNextBucket()) {
                    NetworkStats.Bucket bucket = new NetworkStats.Bucket();
                    networkStats.getNextBucket(bucket);
                    long rxBytes = bucket.getRxBytes();
                    long txBytes = bucket.getTxBytes();

                    // Do something with rxBytes and txBytes
                }
            }
        } catch (RemoteException e) {
            e.printStackTrace();
        }

        return 0; // Return the data usage in bytes
    }
}
