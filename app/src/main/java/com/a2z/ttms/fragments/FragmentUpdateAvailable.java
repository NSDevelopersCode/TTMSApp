package com.a2z.ttms.fragments;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.Drawable;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;

import androidx.fragment.app.Fragment;
import androidx.vectordrawable.graphics.drawable.Animatable2Compat;

import com.a2z.ttms.MainActivity;
import com.a2z.ttms.R;
import com.a2z.ttms.controller.ApiController;
import com.a2z.ttms.controller.AppConstants;
import com.a2z.ttms.controller.AppController;
import com.a2z.ttms.db.ConnectivityReceiver;
import com.a2z.ttms.db.DBHelper;

public class FragmentUpdateAvailable extends Fragment {
    View view;
    Context context;
    ProgressBar progressBar;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MainActivity.isDashboard = false;
        MainActivity.isWebView = false;

        context = getActivity();
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_update, container, false);
        progressBar = view.findViewById(R.id.progressBar);
        Button button = view.findViewById(R.id.button);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onButtonClick(view);
            }
        });
        return view;
    }

    public void onButtonClick(View view) {
        Button button = (Button) view;
        button.setEnabled(false);
        button.setText("Downloading...");
        button.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.button_progress_bar, 0);
//        Animation animation = AnimationUtils.loadAnimation(getActivity(), R.anim.progress_bar_animation);

/*        Animation animation = AnimationUtils.loadAnimation(getContext(), R.anim.progress_bar_animation);
        Drawable drawable = button.getCompoundDrawables()[2];
        if (drawable instanceof Animatable2Compat) {
            Animatable2Compat animatable = (Animatable2Compat) drawable;
            animatable.registerAnimationCallback(new Animatable2Compat.AnimationCallback() {

                @Override
                public void onAnimationEnd(Drawable drawable) {
                    // Animation ended, enable the button
                    button.setEnabled(true);
                    button.setText("Downloaded");
                    button.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.bus, 0);
                }
            });
            animatable.start();
        } else if (drawable instanceof Animatable) {
            Animatable animatable = (Animatable) drawable;
            animatable.start();
        }*/
//        In this code, we first retrieve the Drawable instance from the button and check if it is an instance of Animatable2Compat. If it is, we cast it to an Animatable2Compat and register an animation callback that will be called when the animation ends. In the callback, we enable the button, change its text and icon






//        Drawable drawable = button.getCompoundDrawables()[2];
//        if (drawable != null && drawable instanceof Animatable) {
//            // Start the animation
//            Animatable animatable = (Animatable) drawable;
//            animatable.start();
//        }
//        button.getCompoundDrawables()[2].setAnimation(animation);
//        animation.start();
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                button.setEnabled(true);
                button.setText("Downloaded");
                button.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.button_progress_bar, 0);
                progressBar.setVisibility(View.INVISIBLE);
            }
        }, 3000);
    }
//        new Thread(new Runnable() {
//            @Override
//            public void run() {
//                // Perform task here
//                getActivity().runOnUiThread(new Runnable() {
//                    @Override
//                    public void run() {
//
//
//                    }
//                });
//            }
//        }).start();


//        new Handler().postDelayed(new Runnable() {
//                                      @Override
//                                      public void run() {
//                                          // Your code for downloading the file goes here
//
//                                          // After the download is complete, update the UI to reflect the new state
//                                          button.setEnabled(true);
//                                          button.setText("Download");
//                                          button.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
//                                      }
//
//
//                                  }
  /*  public void onButtonClick(View view) {
        Button button = (Button) view;

        button.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);
        new Thread(new Runnable() {
            @Override
            public void run() {
                // Perform task here
                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        button.setVisibility(View.VISIBLE);
                        progressBar.setVisibility(View.GONE);
                    }
                });
            }
        }).start();
    }*/

    }
