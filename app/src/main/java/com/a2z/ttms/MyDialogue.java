package com.a2z.ttms;

import android.app.Dialog;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.FragmentActivity;

import com.a2z.ttms.R;
import com.a2z.ttms.controller.ApiController;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.controller.InternetCheck;
import com.a2z.ttms.fragments.FragmentDashboard;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.sp.SP;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class MyDialogue {
    private CheckBox checkBox;
    private Button actionButton;
    boolean dialogIsDisplayed = false;
    public static AlertDialog.Builder dialogBuilder = null;
    public static View dialogView = null;
    WebView webView = null;

    public void showCustomDialog(Context context, FragmentActivity getActivity, String htmlContent, int DeviceMessageId, boolean enableOkButton, Boolean IsShowFromLogin) {

          MyLogger.error("BatchProcessor", "dialogBuilder 1 " + dialogBuilder);
        dialogIsDisplayed = true;

//        if (dialogBuilder == null) {
        dialogBuilder = new AlertDialog.Builder(context);
          MyLogger.error("BatchProcessor", "dialogBuilder 2 " + dialogBuilder);
//        }
        LayoutInflater inflater = null;
        try {
            if (IsShowFromLogin) {
                inflater = getActivity.getLayoutInflater();
            } else {
                if (FragmentDashboard.getActivity != null) {
                    inflater = FragmentDashboard.getActivity.getLayoutInflater();
                }
            }
        } catch (Exception e) {
              MyLogger.error("", e.getMessage());

        }
        dialogView = inflater.inflate(R.layout.dialog_custom, null);
        dialogBuilder.setView(dialogView);
        actionButton = dialogView.findViewById(R.id.actionButton);
        checkBox = dialogView.findViewById(R.id.checkBox);
        webView = dialogView.findViewById(R.id.webView);
        actionButton.setEnabled(false);
        if (enableOkButton) {
            actionButton.setEnabled(true);
            checkBox.setVisibility(View.GONE);
            actionButton.setText("OK");
        } else {
            actionButton.setText("Close");
            checkBox.setVisibility(View.VISIBLE);
        }


        checkBox.setOnCheckedChangeListener((compoundButton, isChecked) -> {
            actionButton.setEnabled(isChecked);
        });
        Dialog dialog = dialogBuilder.create();
//        if (!dialog.isShowing()) {
//
//            dialog.show();
//        }
        if (dialogIsDisplayed) {
            dialogIsDisplayed = false;
            if (dialog != null && !dialog.isShowing()) {
                dialog.show();
            }
        }


        actionButton.setOnClickListener(view -> {
            if (InternetCheck.isInternetAvailable(context)) {
                if (enableOkButton) {
                    dialog.dismiss();
                } else {
                    new ApiController().acknowledgeUpdate(context, Constants.GetShowMessageToTrafficOfficer, DeviceMessageId + "", "");
                }

//                if (!isStatusTrue) {
//                    Toast.makeText(context, "Acknowledge Error", Toast.LENGTH_SHORT).show();
//                }
            } else {
//                Toast.makeText(context, "No Internet", Toast.LENGTH_SHORT).show();
            }
            dialog.dismiss();
            // Handle the Button click here
//            dialogView.dism();
        });


        webView.getSettings().setJavaScriptEnabled(true);
        if (htmlContent.contains("http")) {
            webView.loadUrl(htmlContent);
        } else {
//            String t1 = "<html><style type='text/css'>@font-face { font-family: spqr; src: url('fonts/nb.ttf'); } body p {font-family: spqr;}</style>"
//                    + "<body >" + "<p align=\"justify\" style=\"font-size: 22px; font-family: spqr;\">" + "آپکا خیر مقدم ہے" + "</p> " + "</body></html>";
//
            webView.loadDataWithBaseURL("file:///android_asset/", htmlContent, "text/html", "utf-8", null);
//            webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null);
        }
    }


}
