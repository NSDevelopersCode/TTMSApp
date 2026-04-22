package com.a2z.ttms.model;


import com.google.gson.annotations.SerializedName;

public class KeyValuePair {
    @SerializedName("Key")
    private String key;

    @SerializedName("Value")
    private String value;

    public String getKey() {
        return key;
    }

    public String getValue() {
        return value;
    }
}