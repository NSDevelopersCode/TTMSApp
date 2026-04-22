package com.a2z.ttms.controller;

import android.content.Context;

import com.a2z.ttms.interfce.Service;

public class AppUtils {
    public static Service getAPIService(Context context) {
        return RetrofitClient.getClient(context, Constants.isDemo ? Constants.base_url_demo : Constants.base_url_live).create(Service.class);
    }
}