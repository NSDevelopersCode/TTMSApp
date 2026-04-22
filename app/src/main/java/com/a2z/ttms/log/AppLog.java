package com.a2z.ttms.log;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.a2z.ttms.ListClass;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.db.DBHelper;
import com.a2z.ttms.model.LogModel;
import com.a2z.ttms.model.OffenderTypeModel;
import com.a2z.ttms.sp.SP;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class AppLog {

//    private static final String LOG_FILE_NAME = "ttms_log.txt";
//    private static SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MMM-yyyy hh:mm:ss aa", Locale.getDefault());
//    static String stars = "\n******************************************\n";

    /*    public static void writeToLog(Context context, String message) {
            try {
                String timestamp = dateFormat.format(new Date());
                String logMessage = "\u2022 "+message  + ": " + timestamp + "\n\n";

                FileOutputStream outputStream = context.openFileOutput(LOG_FILE_NAME, Context.MODE_APPEND);
                outputStream.write(logMessage.getBytes());
                outputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }*/
    public static void writeToLogException(Context context, String message) {

        //writeToLogException is for directly save the exception in db not to wait for isLogAllowed
        DBHelper dbHelper = new DBHelper(context);
//        dbHelper.insertTable14(context, message);
    }

    public static void writeToLog(Context context, String message) {
        SP sp = new SP();
        try {
            boolean b1 = sp.loadPreferences(context, "isLogAllowed") != Constants.empty;
            boolean b2 = Boolean.parseBoolean(sp.loadPreferences(context, "isLogAllowed"));
            if (b1 && b2) {
                MyLogger.error("LogAllowed001", "LogAllowed");
                DBHelper dbHelper = new DBHelper(context);
//                dbHelper.insertTable14(context, message);
            } else {
                MyLogger.error("LogAllowed001", "Log Not Allowed");
            }
        } catch (Exception e) {
            AppLog.writeToLogException(context, "Exception in  writeToLog : " + e.getMessage());

        }

//        boolean b = Boolean.parseBoolean( sp.loadPreferences(context, "isLogAllowed"));
//        if (b) {
//
//        }

//        try {
//            String timestamp = dateFormat.format(new Date());
//            String stars = "******************************************\n";
//            String logMessage = stars+ message+ " : " + timestamp+"\n";
//            File logFile = new File(context.getFilesDir(), LOG_FILE_NAME);
//            if (!logFile.exists()) {
//                logFile.createNewFile();
//            }
//            // Read existing content
//            FileInputStream inputStream = context.openFileInput(LOG_FILE_NAME);
//            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
//            StringBuilder content = new StringBuilder();
//            String line;
//
//            while ((line = reader.readLine()) != null) {
//                content.append(line).append("\n");
//            }
//
//            // Prepend the new log message to the existing content
//            String updatedContent = logMessage + content.toString();
//
//            // Write the updated content back to the log file
//            FileOutputStream outputStream = context.openFileOutput(LOG_FILE_NAME, Context.MODE_PRIVATE);
//            outputStream.write(updatedContent.getBytes());
//            outputStream.close();
//
//            inputStream.close();
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
    }


//    public static String readLog(Context context) {
        String stars1 = "*********";
//        ArrayList<LogModel> appLog = new DBHelper(context).getTable14();
//        String[] stringArray = new String[appLog.size()];
//        StringBuilder stringBuilder = new StringBuilder();
//        for (int i = 0; i < appLog.size(); i++) {
//            stringArray[i] = appLog.get(i).getMessage();
//            stringBuilder.append("\n" + stars1 + appLog.get(i).getDateTime() + stars1 + "\n" + stringArray[i]);
//        }
//        return stringBuilder.toString();
//    }
//        try {
//            FileInputStream inputStream = context.openFileInput(LOG_FILE_NAME);
//            byte[] buffer = new byte[1024];
//            int bytesRead;
//            StringBuilder stringBuilder = new StringBuilder();
//
//            while ((bytesRead = inputStream.read(buffer)) != -1) {
//                stringBuilder.append(new String(buffer, 0, bytesRead)+"\n");
//            }
//
//            inputStream.close();
//            MyLogger.info("read Log : "+stringBuilder.toString());
//            return stringBuilder.toString();
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//        return "";
//    }
}
