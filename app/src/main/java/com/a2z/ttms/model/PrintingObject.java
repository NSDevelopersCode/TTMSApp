package com.a2z.ttms.model;

import com.pos.sdk.printer.param.PrintItemAlign;

public class PrintingObject {
    int DeviceType; //1,2,3,
    //DataType = 1 = Text, 2= BarCode , 3= Image
    int DataType;
    int FontSize; //16,24,32
    boolean IsBold;
    int TextAlignment; //1=Left,2=Center,3=Right
    int DelayInMilli;//this field will wait
    boolean Beep;
    String Data; // incase of DataType =1 then Printable text in case of 3 , then imageName.
    int barCodeWidth =384;

    public int getBitmapWidth() {
        return bitmapWidth;
    }

    public void setBitmapWidth(int bitmapWidth) {
        this.bitmapWidth = bitmapWidth;
    }

    public int getBitmapHeight() {
        return bitmapHeight;
    }

    public void setBitmapHeight(int bitmapHeight) {
        this.bitmapHeight = bitmapHeight;
    }

    int bitmapWidth =384;
    int bitmapHeight=400;
    int barCodeHeight=50;

    PrintItemAlign barCodeAlign;

    public int getBarCodeWidth() {
        return barCodeWidth;
    }

    public void setBarCodeWidth(int barCodeWidth) {
        this.barCodeWidth = barCodeWidth;
    }

    public int getBarCodeHeight() {
        return barCodeHeight;
    }

    public void setBarCodeHeight(int barCodeHeight) {
        this.barCodeHeight = barCodeHeight;
    }

    public PrintItemAlign getBarCodeAlign() {
        return barCodeAlign;
    }

    public void setBarCodeAlign(PrintItemAlign barCodeAlign) {
        this.barCodeAlign = barCodeAlign;
    }


    public int getDeviceType() {
        return DeviceType;
    }

    public void setDeviceType(int deviceType) {
        DeviceType = deviceType;
    }

    public int getDataType() {
        return DataType;
    }

    public void setDataType(int dataType) {
        DataType = dataType;
    }

    public int getFontSize() {
        return FontSize;
    }

    public void setFontSize(int fontSize) {
        FontSize = fontSize;
    }

    public boolean isBold() {
        return IsBold;
    }

    public void setBold(boolean bold) {
        IsBold = bold;
    }

    public int getTextAlignment() {
        return TextAlignment;
    }

    public void setTextAlignment(int textAlignment) {
        TextAlignment = textAlignment;
    }

    public int getDelayInMilli() {
        return DelayInMilli;
    }

    public void setDelayInMilli(int delayInMilli) {
        DelayInMilli = delayInMilli;
    }

    public boolean isBeep() {
        return Beep;
    }

    public void setBeep(boolean beep) {
        Beep = beep;
    }

    public String getData() {
        return Data;
    }

    public void setData(String data) {
        Data = data;
    }


}