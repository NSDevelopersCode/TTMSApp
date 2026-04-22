package com.a2z.ttms.blue;


import android.os.Bundle;
import android.os.Environment;
import android.os.RemoteException;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;


import com.a2z.ttms.R;
import com.a2z.ttms.SlipModelUtils;
import com.a2z.ttms.controller.AppController;
import com.a2z.ttms.utils.DataUtil;
import com.pos.sdk.DeviceManager;
import com.pos.sdk.DevicesFactory;
import com.pos.sdk.callback.ResultCallback;
import com.pos.sdk.printer.IPrinterResultListener;
import com.pos.sdk.printer.PrinterDevice;
import com.pos.sdk.printer.PrinterState;
import com.pos.sdk.printer.param.BarCodePrintItemParam;
import com.pos.sdk.printer.param.BaseTextPrintItemParam;
import com.pos.sdk.printer.param.BitmapPrintItemParam;
import com.pos.sdk.printer.param.MultipleTextPrintItemParam;
import com.pos.sdk.printer.param.PrintItemAlign;
import com.pos.sdk.printer.param.QrPrintItemParam;
import com.pos.sdk.printer.param.TextPrintItemParam;



public class PrintFragment2 extends Fragment {
    private static final String TAG = "PrintFragment";
    private PrinterDevice mPrinter;
    View view;
    public static Button btn1;
    public static Button btn2;
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        DevicesFactory.create(requireContext(), new ResultCallback<DeviceManager>() {
            @Override
            public void onFinish(DeviceManager deviceManager) {
                Log.d(TAG, "onFinish: ");
                mPrinter = deviceManager.getPrintDevice();
            }

            @Override
            public void onError(int i, String s) {
                Log.d(TAG, "onError: " + i + "," + s);
            }
        });
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.frag_print, container, false);

        btn1 = view.findViewById(R.id.btn1);
        btn2 = view.findViewById(R.id.btn002);
        btn1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                addQRCode("", 200, PrintItemAlign.LEFT);
            }

        });


//        appController = new AppController();
    return  view;
    }



long begin;

    public void addQRCode(String data, int width, PrintItemAlign itemAlign) {
        QrPrintItemParam qrPrintItemParam = new QrPrintItemParam();
        qrPrintItemParam.setQRCode(data);
        qrPrintItemParam.setItemAlign(itemAlign);
        qrPrintItemParam.setQrWidth(width);

        try {
            mPrinter.addQrPrintItemParam(qrPrintItemParam);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void printSync() {
        try {
            addTestData("rtetet\n");
            begin = System.currentTimeMillis();
            Bundle bundle = new Bundle();
            //you can also set grayscale here
            //bundle.putInt(PrinterParamTag.TAG_PRINT_GRAY, 0x18);
            PrinterState printerState = mPrinter.printSync(bundle);
//            showNormalMessage(String.format("result is %d,msg is %s", printerState.getStateCode(), printerState.getStateMsg()));
//            showNormalMessage("spend time:" + (System.currentTimeMillis() - begin));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void addTestData(String str) {
        long begin = System.currentTimeMillis();
        SlipModelUtils slip = new SlipModelUtils();
        try {
            mPrinter.addTextPrintItem(slip.addTextOnePrint(str, true, 32, PrintItemAlign.CENTER));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
