/*
package com.a2z.ttms.fragments;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.ValueCallback;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;

import com.a2z.ttms.MainActivity;
import com.a2z.ttms.R;
import com.a2z.ttms.controller.Constants;
import com.a2z.ttms.sp.SP;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Objects;


public class FragmentWebView extends Fragment {
    View view;
    private ProgressBar progressBar;
    ImageView backButton;
    Button btnPrint;
    ImageView imageviewMenu;
    public String userName = "";
    public String password = "";
    Context context;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainActivity.isWebView = true;

        context = getActivity();
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
      */
/*  view = inflater.inflate(R.layout.fragment_web_view, container, false);

        btnPrint = (Button) view.findViewById(R.id.btnPrint);
        backButton = (ImageView) view.findViewById(R.id.iv_back_icon);
        imageviewMenu = (ImageView) view.findViewById(R.id.imageviewMenu);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                getActivity().getSupportFragmentManager().popBackStack();

            }
        });

        imageviewMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!MainActivity.drawer.isDrawerOpen(GravityCompat.END)) {
                    ((MainActivity) getActivity()).updateSwitch();
                    MainActivity.drawer.openDrawer(GravityCompat.END);
                }

            }
        });
        String deviceSerial = Constants.getDeviceId(getActivity());

        MainActivity.webView = view.findViewById(R.id.webView);
        progressBar = view.findViewById(R.id.progressBar);

        // Load a web page
        MainActivity.webView.loadUrl("https://ttmswebview.a2z.care/");

        MainActivity.webView.getSettings().setJavaScriptEnabled(true);

        String AuthUserArray = new SP().loadPreferences(getActivity(), "AuthUserArray");

        try {
            JSONArray jsonArray = new JSONArray(AuthUserArray);
            JSONObject tableObject = jsonArray.getJSONObject(0);
            int u = tableObject.getInt("POSUserID");
            userName = String.valueOf(u);
            password = tableObject.getString("POSPassword");
        } catch (JSONException e) {
            e.printStackTrace();
              MyLogger.error("JSONException", "" + e.getMessage());
        }
        progressBar.setVisibility(ProgressBar.VISIBLE);
        btnPrint.setVisibility(View.GONE);
        // Load a web page

        // Wait for the page to finish loading, then call the JavaScript function
        MainActivity.webView.setWebViewClient(new WebViewClient() {

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                progressBar.setVisibility(ProgressBar.VISIBLE);
                super.onPageStarted(view, url, favicon);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                  MyLogger.error("onReceivedError00 : ", "onReceivedError: " + error);
                super.onReceivedError(view, request, error);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                JSONObject authenticationObject = new JSONObject();
                JSONObject jsonObject = new JSONObject();

                try {
                    // Populate the nested JSONObject with the required fields
                    authenticationObject.put("UserName", userName);
                    authenticationObject.put("Password", password);
                    authenticationObject.put("TokenNumber", Constants.WEB_TOKEN_NUMBER);

                    authenticationObject.put("DeviceSerial", deviceSerial);
                    authenticationObject.put("ApplicationVersion", Constants.APPLICATION_VERSION);
                    authenticationObject.put("ApplicationName", context.getString(R.string.app_name));
                    authenticationObject.put("APIVersion", Constants.API_VERSION);
                    authenticationObject.put("UserTypeID", 1);

                    // Add the nested JSONObject to the main JSONObject
                    jsonObject.put("AuthenticationObject", authenticationObject);

                    // Print the JSON object
                    System.out.println(jsonObject.toString());
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                String jsonData = jsonObject.toString();
                String javascriptFunctionCall = "AuthenticateUser('" + jsonData + "')";
                MainActivity.webView.evaluateJavascript(javascriptFunctionCall, null);
                progressBar.setVisibility(ProgressBar.GONE);

                MainActivity.webView.evaluateJavascript("(function() { return document.getElementById('printSlip').innerText; })();", new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String text) {
                        // 'text' contains the inner text of the 'printSlip' div
                          MyLogger.error("MyWebViewActivity ", ":  Text from #printSlip div: " + text);
                        System.out.println("MyWebViewActivity : Text from #printSlip div: " + text);
//                        btnPrint.setVisibility(View.VISIBLE);
                        if (Objects.equals(text, new String("null"))) {
                            btnPrint.setVisibility(View.GONE);
                        } else {
                            btnPrint.setVisibility(View.VISIBLE);
                        }

                    }
                });
            }

        });*//*



        return view;
    }
}
*/
