package com.a2z.ttms;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.widget.Toast;

import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.sp.SP;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ApplicationUtils {


    public static boolean isHHU(Context context) {
        boolean isHHUDevice = false;
        try {
            String DeviceTypeID = new SP().loadPreferences(context, "DeviceTypeID");
            if (DeviceTypeID.equals(Constants.empty)) {
                DeviceTypeID = Constants.DEVICE_TYPE_HHU + "";
            }
            isHHUDevice = Integer.parseInt(DeviceTypeID) == Constants.DEVICE_TYPE_HHU;
        } catch (Exception e) {
            Toast.makeText(context, "Error in Printer Type : " + e.getMessage(), Toast.LENGTH_SHORT).show();

        }
        return isHHUDevice;
    }


    public static boolean isConnected(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context
                .getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netinfo = cm.getActiveNetworkInfo();

        if (netinfo != null && netinfo.isConnectedOrConnecting()) {
            NetworkInfo wifi = cm
                    .getNetworkInfo(ConnectivityManager.TYPE_WIFI);
            NetworkInfo mobile = cm
                    .getNetworkInfo(ConnectivityManager.TYPE_MOBILE);

            return (mobile != null && mobile.isConnectedOrConnecting())
                    || (wifi != null && wifi.isConnectedOrConnecting());
        } else
            return false;
    }

    public static void buildDialog(Context c) {
        Toast.makeText(c, "No Internet connection.", Toast.LENGTH_LONG).show();
    }

    public static AlertDialog.Builder buildDialog2(Context c) {
        AlertDialog.Builder builder = new AlertDialog.Builder(c);
        builder.setTitle("No Internet connection.");
        builder.setMessage("You have no internet connection");
        builder.setPositiveButton("Ok", new DialogInterface.OnClickListener() {

            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        return builder;
    }
/*
	public static AlertDialog.Builder buildDialogDelete(Context c) {
		AlertDialog.Builder builder = new AlertDialog.Builder(c);
		builder.setTitle("Deleting Item!");
		builder.setMessage("Do you want to remove this item from bag?");
		builder.setPositiveButton("Remove", new DialogInterface.OnClickListener() {

			@Override
			public void onClick(DialogInterface dialog, int which) {

			}
		});
		builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {

			@Override
			public void onClick(DialogInterface dialog, int which) {
				dialog.dismiss();
			}
		});
		return builder;
	}
*/

    public final static boolean isValidPhoneNumber(CharSequence target) {
        if (target == null) {
            return false;
        } else {
            if (target.length() < 6 || target.length() > 13) {
                return false;
            } else {
                return android.util.Patterns.PHONE.matcher(target).matches();
            }
        }
    }

    public static boolean isEmailValid(String email) {
        String regExpn =
                "^(([\\w-]+\\.)+[\\w-]+|([a-zA-Z]{1}|[\\w-]{2,}))@"
                        + "((([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\.([0-1]?"
                        + "[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\."
                        + "([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\.([0-1]?"
                        + "[0-9]{1,2}|25[0-5]|2[0-4][0-9])){1}|"
                        + "([a-zA-Z]+[\\w-]+\\.)+[a-zA-Z]{2,4})$";

        CharSequence inputStr = email;

        Pattern pattern = Pattern.compile(regExpn, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(inputStr);

        return matcher.matches();
    }


}
