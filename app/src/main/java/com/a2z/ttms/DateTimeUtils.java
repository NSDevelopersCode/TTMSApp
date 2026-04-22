package com.a2z.ttms;

import java.text.DateFormat;
import java.util.Date;

public class DateTimeUtils {

    public static boolean isDeviceTimeIncorrect() {
        long currentTimeMillis = System.currentTimeMillis();

// Create a Date object using the current time
        Date currentDate = new Date(currentTimeMillis);

// Create a DateFormat instance to format the date and time
        DateFormat dateFormat = DateFormat.getDateTimeInstance();
        String formattedDateTime = dateFormat.format(currentDate);

// Use the formatted date and time as needed
        System.out.println("isTimeIncorrect " + formattedDateTime);
        // Get the current system time
        long systemTime = System.currentTimeMillis();

        // Define a threshold for acceptable time difference (in milliseconds)
        long threshold = 5000; // 5 seconds

        // Compare the device time with the system time
        long timeDifference = Math.abs(systemTime - System.currentTimeMillis());

        // Return true if the time difference exceeds the threshold, indicating an incorrect device time
        return timeDifference > threshold;
    }
}
