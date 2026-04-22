package com.a2z.ttms.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteException;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import android.widget.Toast;

import com.a2z.ttms.model.InvalidViolationModel;
import com.google.gson.Gson;
import com.a2z.ttms.ListClass;
import com.a2z.ttms.fragments.FragmentVehicleType;
import com.a2z.ttms.log.AppLog;
import com.a2z.ttms.log.MyLogger;
import com.a2z.ttms.model.DepositSlipModel;
import com.a2z.ttms.model.DocumentTypeModel;
import com.a2z.ttms.model.LogModel;
import com.a2z.ttms.model.OffenderTypeModel;
import com.a2z.ttms.model.OfflineModel;
import com.a2z.ttms.model.SubViolationModel;
import com.a2z.ttms.model.TerminalModel;
import com.a2z.ttms.model.TicketObject;
import com.a2z.ttms.model.TicketViolationsObject;
import com.a2z.ttms.model.VehicleCategoryModal;
import com.a2z.ttms.model.VehicleDistrictModel;
import com.a2z.ttms.model.VehicleModel;
import com.a2z.ttms.model.VehicleViolationMappingModel;
import com.a2z.ttms.model.ViolationModel;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;


public class DBHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "TTMS-KP-1.db";
    public static final Integer DATABASE_VERSION = 9;

    public static final String Table1 = "VehicleCategory";
    public static final String VehicleCategoryID = "VehicleCategoryID";
    public static final String VehicleCategory = "VehicleCategory";

    public static final String Table2 = "Vehicle";
    public static final String VehicleTypeID = "VehicleTypeID";
    public static final String VehicleCategory_ID = "VehicleCategory_ID";
    public static final String VehicleType = "VehicleType";
    public static final String VehicleTypeUrdu = "VehicleTypeUrdu";

    public static final String Table3 = "Violation";
    public static final String ViolationID = "ViolationID";
    public static final String ViolationDetails = "ViolationDetails";
    public static final String ViolationDetailsUrdu = "ViolationDetailsUrdu";


    public static final String Table4 = "SubViolation";
    public static final String SubViolationID = "SubViolationID";
    public static final String Violation_ID = "Violation_ID";
    public static final String SubViolationCode = "SubViolationCode";
    public static final String SubViolation = "SubViolation";
    public static final String SubViolationUrdu = "SubViolationUrdu";

    public static final String Table5 = "VehicleViolationMapping";
    public static final String id = "id";
    public static final String ViolationMappingID = "ViolationMappingID";
    public static final String VehicleCategory_ID_Table5 = "VehicleCategory_ID";
    public static final String Violation_ID_Table5 = "Violation_ID";
    public static final String SubViolation_ID = "SubViolation_ID";
    public static final String Amount = "Amount";
    public static final String EffectedDatetime = "OfflineTransactionTime";
    public static final String statusUpdateTime = "statusUpdateTime";
    public static final String status = "MappingId";
    public static final String UploadedDateTime = "UploadedDateTime";
    public static final String TicketNo = "TicketNo";
    public static final String IsActive = "IsActive";

    public static final String Table6 = "OfflineData";
    public static final String Table11 = "UploadedChallans";


    public static final String Table7 = "Offender";
    public static final String OffenderTypeId = "OffenderTypeId";
    public static final String OffenderType = "OffenderType";

    public static final String Table8 = "Document";
    public static final String Table9 = "DistrictTerminals";

    public static final String districtTerminalId = "districtTerminalId";
    public static final String districtId = "district_Id";
    public static final String terminalName = "terminalName";

    public static final String Table10 = "VehicleDistricts";

    public static final String vehicleDistrictId = "vehicleDistrictId";
    public static final String districtName = "districtName";


    public static final String DocumentTypeId = "DocumentTypeId";
    public static final String DocumentTypeName = "DocumentTypeName";

    public static final String OfflineDataArray = "OfflineDataArray";

    public static final String Table12 = "SMSTable";
    public static final String Table13 = "SentSMS";
    public static final String Table14 = "Generic1";
    public static final String Table15 = "Generic2";

    public static final String smsBody = "smsBody";
    public static final String insertionTime = "insertionTime";
    public static final String sentTime = "sentTime";

    public static final String column1 = "column1";
    public static final String column2 = "column2";
    public static final String column3 = "column3";
    public static final String column4 = "column4";
    public static final String column5 = "column5";


    public static int rowInserted1;

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // TODO Auto-generated method stub
        String table1 = "CREATE TABLE " + Table1 +
                " ( " + id + " INTEGER PRIMARY KEY, " +
                VehicleCategoryID + " INTEGER," +
                VehicleCategory + " TEXT );";

        String table2 = "CREATE TABLE " + Table2 +
                " ( " + id + " INTEGER PRIMARY KEY, " +
                VehicleTypeID + " INTEGER," +
                VehicleCategory_ID + " INTEGER," +
                VehicleType + " TEXT," +
                VehicleTypeUrdu + " TEXT );";

        String table3 = "CREATE TABLE " + Table3 +
                " ( " + id + " INTEGER PRIMARY KEY, " +
                ViolationID + " INTEGER," +
                ViolationDetails + " TEXT," +
                ViolationDetailsUrdu + " TEXT );";

        String table4 = "CREATE TABLE " + Table4 +
                " ( " + id + " INTEGER PRIMARY KEY, " +
                SubViolationID + " INTEGER," +
                Violation_ID + " INTEGER," +
                SubViolationCode + " INTEGER," +
                SubViolation + " TEXT," +
                SubViolationUrdu + " TEXT );";

        String table5 = "CREATE TABLE " + Table5 +
                " ( " + id + " INTEGER PRIMARY KEY, " +
                ViolationMappingID + " INTEGER," +
                VehicleCategory_ID_Table5 + " INTEGER," +
                Violation_ID_Table5 + " INTEGER," +
                SubViolation_ID + " INTEGER," +
                Amount + " TEXT," +
                EffectedDatetime + " TEXT," +
                IsActive + " TEXT );";

        String table6 = "CREATE TABLE " + Table6 +
                " ( " + id + " INTEGER PRIMARY KEY, " +
                OfflineDataArray + " TEXT," +
                TicketNo + " TEXT," +
                statusUpdateTime + " TEXT," +
                status + " TEXT," +
                EffectedDatetime + " TEXT );";
        String table11 = "CREATE TABLE " + Table11 +
                " ( " + id + " INTEGER PRIMARY KEY, " +
                OfflineDataArray + " TEXT," +
                TicketNo + " TEXT," +
                statusUpdateTime + " TEXT," +
                status + " TEXT," +
                UploadedDateTime + " TEXT );";

        String table7 = "CREATE TABLE " + Table7 +
                " ( " + id + " INTEGER PRIMARY KEY, " +
                OffenderTypeId + " TEXT," +
                OffenderType + " TEXT );";

        String table8 = "CREATE TABLE " + Table8 +
                " ( " + id + " INTEGER PRIMARY KEY, " +
                DocumentTypeId + " TEXT," +
                DocumentTypeName + " TEXT );";

        String table9 = "CREATE TABLE " + Table9 +
                " ( " + districtTerminalId + " INTEGER PRIMARY KEY, " +
                districtId + " TEXT," +
                terminalName + " TEXT );";
        String table10 = "CREATE TABLE " + Table10 +
                " ( " + vehicleDistrictId + " INTEGER PRIMARY KEY, " +
                districtName + " TEXT );";


        String table12 = "CREATE TABLE " + Table12 +
                " ( " + id + " INTEGER PRIMARY KEY, " +
                smsBody + " TEXT," +
                TicketNo + " TEXT," +
                insertionTime + " TEXT );";

        String table13 = "CREATE TABLE " + Table13 +
                " ( " + id + " INTEGER PRIMARY KEY, " +
                smsBody + " TEXT," +
                TicketNo + " TEXT," +
                sentTime + " TEXT );";

        String table14 = "CREATE TABLE " + Table14 +
                " ( " + id + " INTEGER PRIMARY KEY, " +
                column1 + " TEXT," +
                column2 + " TEXT," +
                column3 + " TEXT," +
                column4 + " TEXT," +
                column5 + " TEXT );";

        String table15 = "CREATE TABLE " + Table15 +
                " ( " + id + " INTEGER PRIMARY KEY, " +
                column1 + " TEXT," +
                column2 + " TEXT," +
                column3 + " TEXT," +
                column4 + " TEXT," +
                column5 + " TEXT );";


        db.execSQL(table1);
        db.execSQL(table2);
        db.execSQL(table3);
        db.execSQL(table4);
        db.execSQL(table5);
        db.execSQL(table6);
        db.execSQL(table7);
        db.execSQL(table8);
        db.execSQL(table9);
        db.execSQL(table10);
        db.execSQL(table11);
        db.execSQL(table12);
        db.execSQL(table13);
        db.execSQL(table14);
        db.execSQL(table15);

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // TODO Auto-generated method stub
        db.execSQL("DROP TABLE IF EXISTS " + Table1);
        db.execSQL("DROP TABLE IF EXISTS " + Table2);
        db.execSQL("DROP TABLE IF EXISTS " + Table3);
        db.execSQL("DROP TABLE IF EXISTS " + Table4);
        db.execSQL("DROP TABLE IF EXISTS " + Table5);
        db.execSQL("DROP TABLE IF EXISTS " + Table6);
        db.execSQL("DROP TABLE IF EXISTS " + Table7);
        db.execSQL("DROP TABLE IF EXISTS " + Table8);
        db.execSQL("DROP TABLE IF EXISTS " + Table9);
        db.execSQL("DROP TABLE IF EXISTS " + Table10);
        db.execSQL("DROP TABLE IF EXISTS " + Table11);
        db.execSQL("DROP TABLE IF EXISTS " + Table12);
        db.execSQL("DROP TABLE IF EXISTS " + Table13);
        db.execSQL("DROP TABLE IF EXISTS " + Table14);
        db.execSQL("DROP TABLE IF EXISTS " + Table15);
        onCreate(db);
    }

    public  void a(){
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("DELETE FROM " + Table15);
    }
    public boolean insertTable1(Context context, ArrayList<VehicleCategoryModal> list) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        boolean isUpdated = false;
        try {
            db.beginTransaction();
            db.execSQL("DELETE FROM " + Table1);
            for (int i = 0; i < list.size(); i++) {
                contentValues.put(VehicleCategoryID, list.get(i).getVehicleCategoryID());
                contentValues.put(VehicleCategory, list.get(i).getVehicleCategory());
                long rowInserted = db.insert(Table1, null, contentValues);
                if (rowInserted != -1) {
                    rowInserted1 = (int) rowInserted;
                } else {
                    db.endTransaction();
                    isUpdated = false;
                    MyLogger.error("InsertionError", "Failed to insert data into Table1");
                }
            }
            db.setTransactionSuccessful();
            isUpdated = true;
            AppLog.writeToLog(context, "DB=>sqlite=>DELETE FROM VehicleCategory");
            AppLog.writeToLog(context, "DB=>sqlite=>INSERT INTO VehicleCategory");
        } catch (Exception e) {
            AppLog.writeToLogException(context, "DB=>sqlite=>Exception=>VehicleCategory" + e.getMessage());
            isUpdated = false;
            db.endTransaction();
            MyLogger.error("ExceptionTable1", e.getMessage());
        } finally {
            db.endTransaction(); // End the transaction
        }
        db.close();
        return isUpdated;
    }

    public boolean insertTable2(Context context, ArrayList<VehicleModel> list) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        boolean isUpdated = false;
        try {
            db.beginTransaction();
            db.execSQL("DELETE FROM " + Table2);
            for (int i = 0; i < list.size(); i++) {
                contentValues.put(VehicleTypeID, list.get(i).getVehicleTypeID());
                contentValues.put(VehicleCategory_ID, list.get(i).getVehicleCategory_ID());
                contentValues.put(VehicleType, list.get(i).getVehicleType());
                contentValues.put(VehicleTypeUrdu, list.get(i).getVehicleTypeUrdu());
                long rowInserted = db.insert(Table2, null, contentValues);
                if (rowInserted != -1) {
                    rowInserted1 = (int) rowInserted;
                } else {
                    db.endTransaction();
                    isUpdated = false;
                    MyLogger.error("InsertionError", "Failed to insert data into Table2");
                }
            }
            db.setTransactionSuccessful();
            isUpdated = true;
            AppLog.writeToLog(context, "DB=>sqlite=>DELETE FROM Vehicle");
            AppLog.writeToLog(context, "DB=>sqlite=>INSERT INTO Vehicle");
        } catch (Exception e) {
            AppLog.writeToLogException(context, "DB=>sqlite=>Exception=>Vehicle" + e.getMessage());
            isUpdated = false;
            db.endTransaction();
            MyLogger.error("ExceptionTable2", e.getMessage());
        } finally {
            db.endTransaction(); // End the transaction
        }
        db.close();
        return isUpdated;
    }

    public boolean insertTable3(Context context, ArrayList<ViolationModel> list) {
        boolean isUpdated = false;
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        try {
            db.beginTransaction();
            db.execSQL("DELETE FROM " + Table3);
            long rowInserted = 0;
            for (int i = 0; i < list.size(); i++) {
                contentValues.put(ViolationID, list.get(i).getViolationID());
                contentValues.put(ViolationDetails, list.get(i).getViolationDetails());
                contentValues.put(ViolationDetailsUrdu, list.get(i).getViolationDetailsUrdu());
                rowInserted = db.insert(Table3, null, contentValues);
                if (rowInserted != -1) {
                    rowInserted1 = (int) rowInserted;
                } else {
                    db.endTransaction();
                    isUpdated = false;
                    MyLogger.error("InsertionError", "Failed to insert data into Table3");
                }
            }
            db.setTransactionSuccessful();
            isUpdated = true;
            AppLog.writeToLog(context, "DB=>sqlite=>DELETE FROM Violation");
            AppLog.writeToLog(context, "DB=>sqlite=>INSERT INTO Violation");
        } catch (Exception e) {
            AppLog.writeToLogException(context, "DB=>sqlite=>Exception=>Violation" + e.getMessage());
            isUpdated = false;
            db.endTransaction();
            MyLogger.error("ExceptionTable3", e.getMessage());
        } finally {
            db.endTransaction(); // End the transaction
        }
        db.close();
        return isUpdated;
    }

    public boolean insertTable4(Context context, ArrayList<SubViolationModel> list) {
        boolean isUpdated = false;
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        try {
            db.beginTransaction();
            db.execSQL("DELETE FROM " + Table4);
            long rowInserted = 0;
            for (int i = 0; i < list.size(); i++) {
                contentValues.put(SubViolationID, list.get(i).getSubViolationID());
                contentValues.put(Violation_ID, list.get(i).getViolation_ID());
                contentValues.put(SubViolationCode, list.get(i).getSubViolationCode());
                contentValues.put(SubViolation, list.get(i).getSubViolation());
                contentValues.put(SubViolationUrdu, list.get(i).getSubViolationUrdu());

                rowInserted = db.insert(Table4, null, contentValues);
                if (rowInserted != -1) {
                    rowInserted1 = (int) rowInserted;
                } else {
                    db.endTransaction();
                    isUpdated = false;
                    MyLogger.error("InsertionError", "Failed to insert data into Table4");
                }
            }
            db.setTransactionSuccessful();
            isUpdated = true;
            AppLog.writeToLog(context, "DB=>sqlite=>DELETE FROM SubViolation");
            AppLog.writeToLog(context, "DB=>sqlite=>INSERT INTO SubViolation");
        } catch (Exception e) {
            AppLog.writeToLogException(context, "DB=>sqlite=>Exception=>SubViolation" + e.getMessage());
            isUpdated = false;
            db.endTransaction();
            MyLogger.error("ExceptionTable4", e.getMessage());
        } finally {
            db.endTransaction(); // End the transaction
        }
        db.close();
        return isUpdated;
    }

    public boolean insertTable5(Context context, ArrayList<VehicleViolationMappingModel> list) {
        boolean isUpdated = false;

        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.beginTransaction();
            db.execSQL("delete from " + Table5);
            ContentValues contentValues = new ContentValues();
            long rowInserted = 0;
            for (int i = 0; i < list.size(); i++) {
                contentValues.put(ViolationMappingID, list.get(i).getViolationMappingID());
                contentValues.put(VehicleCategory_ID_Table5, list.get(i).getVehicleCategory_ID_Table5());
                contentValues.put(Violation_ID_Table5, list.get(i).getViolation_ID_Table5());
                contentValues.put(SubViolation_ID, list.get(i).getSubViolation_ID());
                contentValues.put(Amount, list.get(i).getAmount());
                contentValues.put(EffectedDatetime, list.get(i).getEffectedDatetime());
                contentValues.put(IsActive, list.get(i).getIsActive());

                rowInserted = db.insert(Table5, null, contentValues);
                if (rowInserted != -1) {
                    rowInserted1 = (int) rowInserted;
                } else {
                    db.endTransaction();
                    isUpdated = false;
                    MyLogger.error("InsertionError", "Failed to insert data into Table4");
                }
            }
            db.setTransactionSuccessful();
            isUpdated = true;
            AppLog.writeToLog(context, "DB=>sqlite=>DELETE FROM VehicleViolationMapping");
            AppLog.writeToLog(context, "DB=>sqlite=>INSERT INTO VehicleViolationMapping");
        } catch (Exception e) {
            AppLog.writeToLogException(context, "DB=>sqlite=>Exception=>VehicleViolationMapping" + e.getMessage());
            db.endTransaction();
            MyLogger.error("ExceptionTable5", e.getMessage());
            isUpdated = false;

        } finally {
            db.endTransaction(); // End the transaction
        }
        db.close();
        return isUpdated;
    }


    public boolean insertTable6(Context context, OfflineModel model) {
        boolean isUpdated = false;
        if (model.getOfflineDataArray() != "") {

            SQLiteDatabase db = this.getWritableDatabase();
            try {
                long currentTimeMillis = System.currentTimeMillis();
                Date currentDate = new Date(currentTimeMillis);
                DateFormat dateFormat = DateFormat.getDateTimeInstance();
                String formattedDateTime = dateFormat.format(currentDate);

                db.beginTransaction();
                ContentValues contentValues = new ContentValues();
                contentValues.put(OfflineDataArray, model.getOfflineDataArray());
                contentValues.put(EffectedDatetime, model.getOfflineDataArrayDateTime());
                contentValues.put(TicketNo, model.getTokenNumber());
                contentValues.put(status, model.getViolationCodes());
                contentValues.put(statusUpdateTime, "");
                long offlineDataInserted = db.insert(Table6, null, contentValues);

                if (offlineDataInserted != -1) {
                    ContentValues contentValues2 = new ContentValues();
                    contentValues2.put(TicketNo, model.getTicketNo());
                    contentValues2.put(smsBody, model.getSmsBody());
                    contentValues2.put(insertionTime, formattedDateTime);
                    long smsInserted = db.insert(Table12, null, contentValues2);
                } else {
                    db.endTransaction();
                    isUpdated = false;
                    MyLogger.error("InsertionError", "Failed to insert data into Table12");
                }
                db.setTransactionSuccessful();
                isUpdated = true;

                AppLog.writeToLog(context, "DB=>sqlite=>INSERT INTO OfflineData");
                AppLog.writeToLog(context, "DB=>sqlite=>INSERT INTO SMSTable");


            } catch (Exception e) {
                AppLog.writeToLogException(context, "DB=>sqlite=>Exception=>OfflineData" + e.getMessage());
                isUpdated = false;
                db.endTransaction();
                MyLogger.error("ExceptionTable7", e.getMessage());
            } finally {
                db.endTransaction(); // End the transaction
            }
            db.close();

        } else {
            Toast.makeText(context, "error in inserting data", Toast.LENGTH_SHORT).show();
        }
        return isUpdated;
    }

    public void deleteUploadedSMS(String ticketNo) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.execSQL("delete from SMSTable WHERE TicketNo = '" + ticketNo + "'");
        db.close();
    }

    public boolean deleteSMS(Context context, String Body, String ticketNo, String deleteSMSid) {
        boolean isUpdated = false;
        SQLiteDatabase db = this.getWritableDatabase();
        try {
            long currentTimeMillis = System.currentTimeMillis();
            Date currentDate = new Date(currentTimeMillis);
            DateFormat dateFormat = DateFormat.getDateTimeInstance();
            String formattedDateTime = dateFormat.format(currentDate);
            ContentValues contentValues = new ContentValues();
            contentValues.put(smsBody, Body);
            contentValues.put(TicketNo, ticketNo);
            contentValues.put(sentTime, formattedDateTime);
            db.beginTransaction();
            long ins = db.insert(Table13, null, contentValues);
            if (ins != -1) {
                db.execSQL("delete from SMSTable WHERE id = '" + deleteSMSid + "'");
            } else {
                db.endTransaction();
                isUpdated = false;
            }

            db.setTransactionSuccessful();
            isUpdated = true;
            AppLog.writeToLog(context, "DB=>sqlite=>INSERT INTO SentSMS");
            AppLog.writeToLog(context, "DB=>sqlite=>DELETE FROM SMSTable");
        } catch (Exception e) {
            AppLog.writeToLogException(context, "DB=>sqlite=>Exception=>deleteSMS" + e.getMessage());
            isUpdated = false;
            db.endTransaction();
            MyLogger.error("ExceptionTable7", e.getMessage());
        } finally {
            db.endTransaction(); // End the transaction
        }

        db.close();
        return isUpdated;
    }


    public boolean insertTable7(Context context, ArrayList<OffenderTypeModel> list) {
        boolean isUpdated = false;
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        try {
            db.beginTransaction();
            db.execSQL("DELETE FROM " + Table7);
            long rowInserted = 0;
            for (int i = 0; i < list.size(); i++) {
                contentValues.put(id, list.get(i).getOffenderTypeId());
                contentValues.put(OffenderTypeId, list.get(i).getOffenderTypeId());
                contentValues.put(OffenderType, list.get(i).getOffenderType());
                rowInserted = db.insert(Table7, null, contentValues);
                if (rowInserted != -1) {
                    rowInserted1 = (int) rowInserted;
                } else {
                    db.endTransaction();
                    isUpdated = false;
                    MyLogger.error("InsertionError", "Failed to insert data into Table7");
                }
            }
            db.setTransactionSuccessful();
            isUpdated = true;
            AppLog.writeToLog(context, "DB=>sqlite=>DELETE FROM Offender");
            AppLog.writeToLog(context, "DB=>sqlite=>INSERT INTO Offender");
        } catch (Exception e) {
            AppLog.writeToLogException(context, "DB=>sqlite=>Exception=>Offender" + e.getMessage());
            isUpdated = false;
            db.endTransaction();
            MyLogger.error("ExceptionTable7", e.getMessage());
        } finally {
            db.endTransaction(); // End the transaction
        }
        db.close();
        return isUpdated;
    }




    public boolean insertTable14(Context context, ArrayList<InvalidViolationModel> list) {
        boolean isUpdated = false;

        SQLiteDatabase db = this.getWritableDatabase();
        try {
            db.beginTransaction();
            db.execSQL("delete from " + Table14);
            ContentValues contentValues = new ContentValues();
            long rowInserted = 0;
            for (int i = 0; i < list.size(); i++) {
                contentValues.put(column1, list.get(i).getInvalidViolationID());
                contentValues.put(column2, list.get(i).getVehicleType_ID());
                contentValues.put(column3, list.get(i).getViolation_ID());
                contentValues.put(column4, list.get(i).getSubViolation_ID());


                //column1 is getInvalidViolationID
//                column2 is getVehicleType_ID
//                column3 is getViolation_ID
//                column4 is getSubViolation_ID

                rowInserted = db.insert(Table14, null, contentValues);
                if (rowInserted != -1) {
                    rowInserted1 = (int) rowInserted;
                } else {
                    db.endTransaction();
                    isUpdated = false;
                    MyLogger.error("InsertionError", "Failed to insert data into Table4");
                }
            }
            db.setTransactionSuccessful();
            isUpdated = true;
            AppLog.writeToLog(context, "DB=>sqlite=>DELETE FROM VehicleViolationMapping");
            AppLog.writeToLog(context, "DB=>sqlite=>INSERT INTO VehicleViolationMapping");
        } catch (Exception e) {
            AppLog.writeToLogException(context, "DB=>sqlite=>Exception=>VehicleViolationMapping" + e.getMessage());
            db.endTransaction();
            MyLogger.error("ExceptionTable5", e.getMessage());
            isUpdated = false;

        } finally {
            db.endTransaction(); // End the transaction
        }
        db.close();
        return isUpdated;
    }



//    public boolean insertTable144(Context context, ArrayList<InvalidViolationModel> list) {
//        boolean isUpdated = false;
//        SQLiteDatabase db = this.getWritableDatabase();
//        ContentValues contentValues = new ContentValues();
//
//        long currentTimeMillis = System.currentTimeMillis();
//        Date currentDate = new Date(currentTimeMillis);
//        DateFormat dateFormat = DateFormat.getDateTimeInstance();
//        String formattedDateTime = dateFormat.format(currentDate);
//
//        long rowInserted = 0;
//        contentValues.put(column1, list.get());
//        contentValues.put(column2, formattedDateTime);
//        rowInserted = db.insert(Table14, null, contentValues);
//        if (rowInserted != -1) {
//            rowInserted1 = (int) rowInserted;
//        } else {
//            db.endTransaction();
//            isUpdated = false;
//            MyLogger.error("InsertionError", "Failed to insert data into Table14");
//        }
//
//        db.close();
//        return isUpdated;
//    }
//

    public boolean insertTable14OldLog(Context context, String message) {
        boolean isUpdated = false;
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        long currentTimeMillis = System.currentTimeMillis();
        Date currentDate = new Date(currentTimeMillis);
        DateFormat dateFormat = DateFormat.getDateTimeInstance();
        String formattedDateTime = dateFormat.format(currentDate);

        long rowInserted = 0;
        contentValues.put(column1, message);
        contentValues.put(column2, formattedDateTime);
        rowInserted = db.insert(Table14, null, contentValues);
        if (rowInserted != -1) {
            rowInserted1 = (int) rowInserted;
        } else {
            db.endTransaction();
            isUpdated = false;
            MyLogger.error("InsertionError", "Failed to insert data into Table14");
        }

        db.close();
        return isUpdated;
    }

    public void insertTable7FaisalSb(ArrayList<OffenderTypeModel> list) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();

        long rowInserted = 0;
        for (int i = 0; i < list.size(); i++) {
            contentValues.put(id, list.get(i).getOffenderTypeId());
            contentValues.put(OffenderTypeId, list.get(i).getOffenderTypeId());
            contentValues.put(OffenderType, list.get(i).getOffenderType());
            rowInserted = db.insert(Table7, null, contentValues);
            if (rowInserted != -1) {
                rowInserted1 = (int) rowInserted;
            } else {
                db.update(Table7, contentValues, "OffenderTypeId = ?", new String[]{list.get(i).getOffenderTypeId()});
                MyLogger.error("InsertionError", "Failed to insert data into Table7");
            }
        }
        String sqlQuery = "SELECT * FROM " + Table7;
        SQLiteDatabase db2 = this.getReadableDatabase();

        Cursor cursor = db2.rawQuery(sqlQuery, null);
        while (cursor.moveToNext()) {
            int ID = cursor.getInt(cursor.getColumnIndex(OffenderTypeId));
            boolean isFound = false;
            MyLogger.error("abc", ID + "");
            for (int j = 0; j < list.size(); j++) {
                String ID2 = list.get(j).getOffenderTypeId();
                if (ID == Integer.parseInt(ID2)) {
                    isFound = true;
                    break;
                }
            }
            if (!isFound) {
                db.execSQL("delete from " + Table7 + " WHERE  OffenderTypeId = " + ID);
            }
        }
        cursor.close();
        db.close();
    }


    public boolean updateJsonObject(Context context, String strTicketNo) {
        boolean isUpdated = false;
        SQLiteDatabase db = this.getReadableDatabase();
        long currentTimeMillis = System.currentTimeMillis();
        Date currentDate = new Date(currentTimeMillis);
        DateFormat dateFormat = DateFormat.getDateTimeInstance();
        String formattedDateTime = dateFormat.format(currentDate);

        String query = "SELECT * FROM OfflineData WHERE TicketNo = " + strTicketNo;
        Cursor cursor = db.rawQuery(query, null);
        String jsonString = "";
        if (cursor.moveToFirst()) {
            jsonString = cursor.getString(cursor.getColumnIndex(OfflineDataArray));
        }
        try {
            // Step 1: Parse the JSON string into a JSON object
            JSONObject jObj = new JSONObject(jsonString);
            // Step 2: Find the "TicketObject" array within the JSON
            JSONArray ticketObjectArray = jObj.getJSONArray("TicketObject");
            // Step 3: Update the "TicketAction_ID" value for each ticket object in the array
            for (int i = 0; i < ticketObjectArray.length(); i++) {
                JSONObject ticketObject = ticketObjectArray.getJSONObject(i);
                ticketObject.put("TicketAction_ID", "1");
                ticketObject.put("payTime", formattedDateTime);
            }
            // Step 4: Convert the modified JSON object back to a JSON string
            String updatedJsonString = jObj.toString();
            ContentValues values = new ContentValues();
            values.put(OfflineDataArray, updatedJsonString);
            db.update(Table6, values, "TicketNo = ?", new String[]{strTicketNo});

            isUpdated = true;
            AppLog.writeToLog(context, "DB=>sqlite=>SELECT * FROM OfflineData");
            AppLog.writeToLog(context, "DB=>sqlite=>UPDATE INTO OfflineData");
        } catch (JSONException e) {
            AppLog.writeToLogException(context, "DB=>sqlite=>Exception=>updateJsonObject" + e.getMessage());
            isUpdated = false;
            Toast.makeText(context, e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
        cursor.close();
        db.close();
        return isUpdated;
    }


    public boolean updateJsonObjectIsReprint(Context context, String strTicketNo) {
        boolean isUpdated = false;
        SQLiteDatabase db = this.getReadableDatabase();
        long currentTimeMillis = System.currentTimeMillis();
        Date currentDate = new Date(currentTimeMillis);
        DateFormat dateFormat = DateFormat.getDateTimeInstance();
        String formattedDateTime = dateFormat.format(currentDate);

        String query = "SELECT * FROM OfflineData WHERE TicketNo = " + strTicketNo;
        Cursor cursor = db.rawQuery(query, null);
        String jsonString = "";
        if (cursor.moveToFirst()) {
            jsonString = cursor.getString(cursor.getColumnIndex(OfflineDataArray));
        }
        try {
            // Step 1: Parse the JSON string into a JSON object
            JSONObject jObj = new JSONObject(jsonString);
            // Step 2: Find the "TicketObject" array within the JSON
            JSONArray ticketObjectArray = jObj.getJSONArray("TicketObject");
            // Step 3: Update the "TicketAction_ID" value for each ticket object in the array
            for (int i = 0; i < ticketObjectArray.length(); i++) {
                JSONObject ticketObject = ticketObjectArray.getJSONObject(i);
                ticketObject.put("isReprint", true);
            }
            // Step 4: Convert the modified JSON object back to a JSON string
            String updatedJsonString = jObj.toString();
            ContentValues values = new ContentValues();
            values.put(OfflineDataArray, updatedJsonString);
            db.update(Table6, values, "TicketNo = ?", new String[]{strTicketNo});

            isUpdated = true;
            AppLog.writeToLog(context, "DB=>sqlite=>SELECT * FROM OfflineData");
            AppLog.writeToLog(context, "DB=>sqlite=>UPDATE INTO OfflineData");
        } catch (JSONException e) {
            Log.e("JSONException001", e.getMessage());
            AppLog.writeToLogException(context, "DB=>sqlite=>Exception=>updateJsonObject" + e.getMessage());
            isUpdated = false;
            Toast.makeText(context, "JSONException : " + e.getMessage(), Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
        cursor.close();
        db.close();
        return isUpdated;
    }


    public boolean insertTable8(Context context, ArrayList<DocumentTypeModel> list) {
        boolean isUpdated = false;
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        try {
            db.beginTransaction();
            db.execSQL("DELETE FROM " + Table8);
            long rowInserted = 0;
            for (int i = 0; i < list.size(); i++) {
                contentValues.put(id, list.get(i).getDocumentTypeId());
                contentValues.put(DocumentTypeId, list.get(i).getDocumentTypeId());
                contentValues.put(DocumentTypeName, list.get(i).getDocumentTypeName().trim());

                rowInserted = db.insert(Table8, null, contentValues);
                if (rowInserted != -1) {
                    rowInserted1 = (int) rowInserted;
                } else {
                    db.endTransaction();
                    isUpdated = false;
                    MyLogger.error("InsertionError", "Failed to insert data into Table8");
                }
            }
            db.setTransactionSuccessful();
            isUpdated = true;
            AppLog.writeToLog(context, "DB=>sqlite=>DELETE FROM Document");
            AppLog.writeToLog(context, "DB=>sqlite=>INSERT INTO Document");
        } catch (Exception e) {
            AppLog.writeToLogException(context, "DB=>sqlite=>Exception=>Document" + e.getMessage());
            isUpdated = false;
            db.endTransaction();
            MyLogger.error("ExceptionTable8", e.getMessage());
        } finally {
            db.endTransaction(); // End the transaction
        }
        db.close();
        return isUpdated;
    }

    public boolean insertTable9(Context context, ArrayList<TerminalModel> list) {
        boolean isUpdated = false;
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        try {
            db.beginTransaction();
            db.execSQL("DELETE FROM " + Table9);
            long rowInserted = 0;
            for (int i = 0; i < list.size(); i++) {
                contentValues.put(districtTerminalId, list.get(i).getDistrictTerminalId());
                contentValues.put(districtId, list.get(i).getDistrictId());
                contentValues.put(terminalName, list.get(i).getTerminalName().trim());

                rowInserted = db.insert(Table9, null, contentValues);
                if (rowInserted != -1) {
                    rowInserted1 = (int) rowInserted;
                } else {
                    db.endTransaction();
                    isUpdated = false;
                    MyLogger.error("InsertionError", "Failed to insert data into Table9");
                }
            }
            db.setTransactionSuccessful();
            isUpdated = true;
            AppLog.writeToLog(context, "DB=>sqlite=>DELETE FROM DistrictTerminals");
            AppLog.writeToLog(context, "DB=>sqlite=>INSERT INTO DistrictTerminals");
        } catch (Exception e) {
            AppLog.writeToLogException(context, "DB=>sqlite=>Exception=>DistrictTerminals" + e.getMessage());
            isUpdated = false;
            db.endTransaction();
            MyLogger.error("ExceptionTable9", e.getMessage());
        } finally {
            db.endTransaction(); // End the transaction
        }
        db.close();
        return isUpdated;


    }

    public boolean insertTable10(Context context, ArrayList<VehicleDistrictModel> list) {
        boolean isUpdated = false;
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        try {
            db.beginTransaction();
            db.execSQL("DELETE FROM " + Table10);
            long rowInserted = 0;
            for (int i = 0; i < list.size(); i++) {
                contentValues.put(vehicleDistrictId, list.get(i).getDistrictId());
                contentValues.put(districtName, list.get(i).getTerminalName());
                rowInserted = db.insert(Table10, null, contentValues);
                if (rowInserted != -1) {
                    rowInserted1 = (int) rowInserted;
                } else {
                    db.endTransaction();
                    isUpdated = false;
                    MyLogger.error("InsertionError", "Failed to insert data into Table10");
                }
            }
            db.setTransactionSuccessful();
            isUpdated = true;
            AppLog.writeToLog(context, "DB=>sqlite=>DELETE FROM VehicleDistricts");
            AppLog.writeToLog(context, "DB=>sqlite=>INSERT INTO VehicleDistricts");
        } catch (Exception e) {
            AppLog.writeToLogException(context, "DB=>sqlite=>Exception=>VehicleDistricts" + e.getMessage());
            isUpdated = false;
            db.endTransaction();
            MyLogger.error("ExceptionTable10", e.getMessage());
        } finally {
            db.endTransaction(); // End the transaction
        }
        db.close();
        return isUpdated;
    }

    public boolean insertTable15(Context context, OfflineModel model) {
        boolean isUpdated = false;
        if (model.getOfflineDataArray() != "") {

            SQLiteDatabase db = this.getWritableDatabase();
//            db.execSQL("delete from " + Table15);

            try {
                long currentTimeMillis = System.currentTimeMillis();
                Date currentDate = new Date(currentTimeMillis);
                DateFormat dateFormat = DateFormat.getDateTimeInstance();
                String formattedDateTime = dateFormat.format(currentDate);

                db.beginTransaction();
                ContentValues contentValues = new ContentValues();
                contentValues.put(column1, model.getOfflineDataArray());
                contentValues.put(column2, formattedDateTime);
                long offlineDataInserted = db.insert(Table15, null, contentValues);

                if (offlineDataInserted != -1) {
//                    ContentValues contentValues2 = new ContentValues();
//                    contentValues2.put(TicketNo, model.getTicketNo());
//                    contentValues2.put(smsBody, model.getSmsBody());
//                    contentValues2.put(insertionTime, formattedDateTime);
//                    long smsInserted = db.insert(Table12, null, contentValues2);
                } else {
                    db.endTransaction();
                    isUpdated = false;
                    MyLogger.error("InsertionError", "Failed to insert data into Table12");
                }
                db.setTransactionSuccessful();
                isUpdated = true;

                AppLog.writeToLog(context, "DB=>sqlite=>INSERT INTO OfflineData");
                AppLog.writeToLog(context, "DB=>sqlite=>INSERT INTO SMSTable");


            } catch (Exception e) {
                AppLog.writeToLogException(context, "DB=>sqlite=>Exception=>OfflineData" + e.getMessage());
                isUpdated = false;
                db.endTransaction();
                MyLogger.error("ExceptionTable7", e.getMessage());
            } finally {
                db.endTransaction(); // End the transaction
            }
            db.close();

        } else {
            Toast.makeText(context, "error in inserting data", Toast.LENGTH_SHORT).show();
        }
        return isUpdated;
    }

    public void getTable1() {
        SQLiteDatabase db = this.getReadableDatabase();
        String sqlQuery = "SELECT * FROM " + Table1;
        Cursor cursor = db.rawQuery(sqlQuery, null);
        ListClass.categoryList.clear();
        while (cursor.moveToNext()) {
            VehicleCategoryModal modal = new VehicleCategoryModal();
            int column1Value = cursor.getInt(cursor.getColumnIndex(VehicleCategoryID));
            String column2Value = cursor.getString(cursor.getColumnIndex(VehicleCategory));
            MyLogger.error("abc", column2Value);
            modal.setVehicleCategory(column1Value + "");
            modal.setVehicleCategoryID(column2Value);
            ListClass.categoryList.add(modal);
        }
        cursor.close();
        db.close();
    }

    public ArrayList<OfflineModel> getOfflineData(String ticketNo) {

        Date date = new Date(); // get the current date
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy"); // specify the date format you want
        String dateString = dateFormat.format(date); // convert the date to a string in the specified format
        MyLogger.error("date", dateString);
        MyLogger.error("date", dateString + " 23:59:59");
        String d1 = dateString + " 00:00:00";
        String d2 = dateString + " 23:59:59";

        SQLiteDatabase db = this.getReadableDatabase();
        String sqlQuery = "SELECT * from OfflineData WHERE TicketNo = " + ticketNo + " ORDER BY OfflineTransactionTime DESC";
//        String sqlQuery = "SELECT * from OfflineData WHERE TicketNo = " + ticketNo + " AND OfflineTransactionTime BETWEEN '" + d1 + "' AND '" + d2 + "'";
        Cursor cursor = db.rawQuery(sqlQuery, null);
        ListClass.OfflineModelList.clear();
        while (cursor.moveToNext()) {
            OfflineModel modal = new OfflineModel();

//            int column1Value = cursor.getInt(cursor.getColumnIndex(OfflineDataArray));
            String column1Value = cursor.getString(cursor.getColumnIndex(OfflineDataArray));
            String column2Value = cursor.getString(cursor.getColumnIndex(EffectedDatetime));
            String column3Value = cursor.getString(cursor.getColumnIndex(TicketNo));
            String column4Value = cursor.getString(cursor.getColumnIndex(status));

            MyLogger.error("abc123321", column1Value);
            MyLogger.error("abc123321", column2Value);
            modal.setOfflineDataArray(column1Value);
            modal.setOfflineDataArrayDateTime(column2Value);
            modal.setTokenNumber(column3Value);
            modal.setViolationCodes(column4Value);

            ListClass.OfflineModelList.add(modal);
        }
        cursor.close();
        db.close();
        return ListClass.OfflineModelList;
    }

    public ArrayList<OfflineModel> todaySummary() {

        Date date = new Date(); // get the current date
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy"); // specify the date format you want
        String dateString = dateFormat.format(date); // convert the date to a string in the specified format
        MyLogger.error("date", dateString);
        MyLogger.error("date", dateString + " 23:59:59");
        String d1 = dateString + " 00:00:00";
        String d2 = dateString + " 23:59:59";


        SQLiteDatabase db = this.getReadableDatabase();
        String sqlQuery = "SELECT * from OfflineData WHERE  OfflineTransactionTime BETWEEN '" + d1 + "' AND '" + d2 + "' ORDER by OfflineTransactionTime DESC";
        Cursor cursor = db.rawQuery(sqlQuery, null);
        ListClass.OfflineModelList.clear();
        while (cursor.moveToNext()) {
            OfflineModel modal = new OfflineModel();

//            int column1Value = cursor.getInt(cursor.getColumnIndex(OfflineDataArray));
            String column1Value = cursor.getString(cursor.getColumnIndex(OfflineDataArray));
            String column2Value = cursor.getString(cursor.getColumnIndex(EffectedDatetime));
            String column3Value = cursor.getString(cursor.getColumnIndex(TicketNo));
            MyLogger.error("abc123321", column1Value);
            MyLogger.error("abc123321", column2Value);
            modal.setOfflineDataArray(column1Value);
            modal.setOfflineDataArrayDateTime(column2Value);
            modal.setTokenNumber(column3Value);

            ListClass.OfflineModelList.add(modal);
        }
        cursor.close();
        db.close();
        return ListClass.OfflineModelList;
    }


    public ArrayList<VehicleModel> getTable2() {
        SQLiteDatabase db = this.getReadableDatabase();
        String sqlQuery = "SELECT * FROM " + Table2;
        Cursor cursor = db.rawQuery(sqlQuery, null);
        ListClass.vehicleList.clear();
        while (cursor.moveToNext()) {

            VehicleModel modal = new VehicleModel();
            int column1Value = cursor.getInt(cursor.getColumnIndex(VehicleTypeID));
            String column2Value = cursor.getString(cursor.getColumnIndex(VehicleCategory_ID));
            String column3Value = cursor.getString(cursor.getColumnIndex(VehicleType));
            String column4Value = cursor.getString(cursor.getColumnIndex(VehicleTypeUrdu));

            modal.setVehicleTypeID(column1Value + "");
            modal.setVehicleCategory_ID(column2Value);
            modal.setVehicleType(column3Value);
            modal.setVehicleTypeUrdu(column4Value);
            ListClass.vehicleList.add(modal);
        }
        cursor.close();
        db.close();
        return ListClass.vehicleList;
    }

    public void getTable3() {
        SQLiteDatabase db = this.getReadableDatabase();
        String sqlQuery = "SELECT t1.ViolationMappingID,t2.ViolationID,t2.ViolationDetails,t2.ViolationDetailsUrdu,t1.SubViolation_ID," +
                "t1.Amount,t3.SubViolationUrdu,t3.SubViolation,t3.SubViolationCode " +
                "FROM VehicleViolationMapping t1 " +
                "INNER JOIN Violation t2 on t1.Violation_ID = t2.ViolationID " +
                "LEFT JOIN SubViolation t3 on t3.SubViolationID=t1.SubViolation_ID " +
                "WHERE t1.VehicleCategory_ID=" + FragmentVehicleType.VehicleCategory_ID +
                " AND t1.Violation_ID NOT IN (SELECT column3  From Generic1  WHERE column2 ="+ FragmentVehicleType.VehicleType_ID +")";
//                " AND t1.Violation_ID NOT IN (SELECT column3  From Generic1  WHERE column2 = 11)";
        Cursor cursor = db.rawQuery(sqlQuery, null);

        ListClass.violationList.clear();

        while (cursor.moveToNext()) {
            ViolationModel modal = new ViolationModel();

            int column0Value = cursor.getInt(cursor.getColumnIndex(ViolationMappingID));
            int column1Value = cursor.getInt(cursor.getColumnIndex(ViolationID));
            String columnValue = cursor.getString(cursor.getColumnIndex(ViolationDetails));
            String column2Value = cursor.getString(cursor.getColumnIndex(ViolationDetailsUrdu));
            String column3Value = cursor.getString(cursor.getColumnIndex(SubViolation_ID));
            String column4Value = cursor.getString(cursor.getColumnIndex(Amount));

            String column5Value = cursor.getString(cursor.getColumnIndex(SubViolationUrdu));
            String column6Value = cursor.getString(cursor.getColumnIndex(SubViolation));
            String column7Value = cursor.getString(cursor.getColumnIndex(SubViolationCode));

            modal.setViolationID(column1Value + "");
            modal.setViolationMappingID(column0Value);
            modal.setViolationDetailsUrdu(column2Value);
            modal.setSubViolation_ID(column3Value);
            modal.setAmount(column4Value);
            modal.setSubViolationUrdu(column5Value);
            modal.setSubViolation(column6Value);
            modal.setSubViolationCode(column7Value);
            modal.setViolationDetails(columnValue);

            ListClass.violationList.add(modal);

        }
//        Log.e("getSubViolationCode123",""+ ListClass.violationList.get(0).getSubViolationCode());

        cursor.close();
        db.close();

    }

    public void getTable4() {
        SQLiteDatabase db = this.getReadableDatabase();
        String sqlQuery = "SELECT * FROM " + Table4;
        Cursor cursor = db.rawQuery(sqlQuery, null);
        ListClass.subViolationList.clear();
        while (cursor.moveToNext()) {
            SubViolationModel modal = new SubViolationModel();
            int column1Value = cursor.getInt(cursor.getColumnIndex(SubViolationID));
            String column2Value = cursor.getString(cursor.getColumnIndex(Violation_ID));
            String column3Value = cursor.getString(cursor.getColumnIndex(SubViolationCode));
            String column4Value = cursor.getString(cursor.getColumnIndex(SubViolation));
            String column5Value = cursor.getString(cursor.getColumnIndex(SubViolationUrdu));
            MyLogger.error("abc", column2Value);

            modal.setSubViolationID(column1Value + "");
            modal.setViolation_ID(column2Value);
            modal.setSubViolationCode(column3Value);
            modal.setSubViolation(column4Value);
            modal.setSubViolationUrdu(column5Value);

            ListClass.subViolationList.add(modal);
        }
        cursor.close();
        db.close();
    }

    public void getTable5(String id) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sqlQuery = "SELECT * FROM " + Table5 + " WHERE ViolationMappingID = " + id;
        Cursor cursor = db.rawQuery(sqlQuery, null);
        ListClass.mappingList.clear();
        while (cursor.moveToNext()) {

            VehicleViolationMappingModel modal = new VehicleViolationMappingModel();
            String column1Value = cursor.getString(cursor.getColumnIndex(ViolationMappingID));
            String column3Value = cursor.getString(cursor.getColumnIndex(VehicleCategory_ID_Table5));
            String column4Value = cursor.getString(cursor.getColumnIndex(Violation_ID_Table5));
            String column5Value = cursor.getString(cursor.getColumnIndex(SubViolation_ID));
            String column6Value = cursor.getString(cursor.getColumnIndex(Amount));
            String column7Value = cursor.getString(cursor.getColumnIndex(EffectedDatetime));
            String column8Value = cursor.getString(cursor.getColumnIndex(IsActive));
            modal.setViolationMappingID(column1Value);
            modal.setVehicleCategory_ID_Table5(column3Value);
            modal.setViolation_ID_Table5(column4Value);
            modal.setSubViolation_ID(column5Value);
            modal.setAmount(column6Value);
            modal.setEffectedDatetime(column7Value);
            modal.setIsActive(column8Value);

            ListClass.mappingList.add(modal);
        }
        cursor.close();
        db.close();
    }

    public ArrayList<OfflineModel> getTable6(int limit, int offset) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sqlQuery = "SELECT * FROM " + Table6 + " ORDER BY id LIMIT " + limit + " offset " + offset;
        Cursor cursor = db.rawQuery(sqlQuery, null);
        ListClass.mappingList.clear();
        ListClass.OfflineModelList.clear();
        ListClass.dbIds.clear();
        ListClass.ticketObjectListOffline.clear();
        ListClass.violationsObjectsListOffline.clear();
        ListClass.totalListOffline.clear();

        while (cursor.moveToNext()) {
            OfflineModel offlineModel = new OfflineModel();
            String column0Value = cursor.getString(cursor.getColumnIndex(id));
            String column1Value = cursor.getString(cursor.getColumnIndex(OfflineDataArray));
            String column2Value = cursor.getString(cursor.getColumnIndex(EffectedDatetime));
            String column3Value = cursor.getString(cursor.getColumnIndex(TicketNo));
            offlineModel.setId(column0Value);
            offlineModel.setTokenNumber(column3Value);
            offlineModel.setOfflineDataArray(column1Value);
            offlineModel.setOfflineDataArrayDateTime(column2Value);
            String offlineArray = "";
            offlineArray = column1Value;
            try {
                JSONObject offlineDataObject = new JSONObject(column1Value);

                JSONArray TicketObjectArray = offlineDataObject.getJSONArray("TicketObject");

                String ticketNo1 = "";

                for (int l = 0; l < TicketObjectArray.length(); l++) {
                    TicketObject c = new Gson().fromJson(TicketObjectArray.get(l).toString(), TicketObject.class);
                    ticketNo1= c.TicketNo;
                    ListClass.ticketObjectListOffline.add(c);
                }
                JSONArray TicketViolationsObjectArray = offlineDataObject.getJSONArray("TicketViolationsObject");
                int Total = 0;
                String ticketNo = "";

                for (int l = 0; l < TicketViolationsObjectArray.length(); l++) {
                    TicketViolationsObject d = new Gson().fromJson(TicketViolationsObjectArray.get(l).toString(), TicketViolationsObject.class);
                    MyLogger.error("TicketNo 012: ", d.getViolationAmount());
                    MyLogger.error("TicketNo 012: ", "" + d.getTicketNo());
                    d.setTicketNo(Long.parseLong(ticketNo1));
                    Log.e("ticketNo1001",ticketNo1);
                    Total += Integer.parseInt(d.getViolationAmount());
                    ListClass.violationsObjectsListOffline.add(d);
                    ticketNo = String.valueOf(d.getTicketNo());


                }
                DepositSlipModel model = new DepositSlipModel();
                model.setTotalAmount(Total);
                model.setTicketNo(Long.parseLong(ticketNo));
//                model.setTicketNo(Long.parseLong(ticketNo));
                model.setOfflineChallan(offlineArray);
                ListClass.depositSlipList.add(model);
                ListClass.totalListOffline.add(Total);
                ListClass.dbIds.add(Integer.parseInt(column0Value));


            } catch (JSONException e) {
                e.printStackTrace();
            }

            ListClass.OfflineModelList.add(offlineModel);
        }
        cursor.close();
        db.close();
        return ListClass.OfflineModelList;
    }

    public ArrayList<OfflineModel> getTable15(int limit, int offset) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sqlQuery = "SELECT * FROM " + Table15 + " ORDER BY id LIMIT " + limit + " offset " + offset;
        Log.e("sqlQuery",sqlQuery);
        Cursor cursor = db.rawQuery(sqlQuery, null);

        ListClass.ticketObjectCancelTickets.clear();
        ListClass.violationsObjectsListCancel.clear();
        ListClass.OfflineModelListCancel.clear();

        while (cursor.moveToNext()) {
            OfflineModel offlineModel = new OfflineModel();
            String columnID = cursor.getString(cursor.getColumnIndex(id));
            String column0Value = cursor.getString(cursor.getColumnIndex(column1));
            offlineModel.setId(columnID);
            offlineModel.setOfflineDataArray(column0Value);
            String offlineArray = "";
            offlineArray = column0Value;
            try {
                JSONObject offlineDataObject = new JSONObject(column0Value);

                JSONArray TicketObjectArray = offlineDataObject.getJSONArray("TicketObject");

                String ticketNo1 = "";

                for (int l = 0; l < TicketObjectArray.length(); l++) {
                    TicketObject c = new Gson().fromJson(TicketObjectArray.get(l).toString(), TicketObject.class);
                    ticketNo1= c.TicketNo;
                    ListClass.ticketObjectCancelTickets.add(c);
                }
                JSONArray TicketViolationsObjectArray = offlineDataObject.getJSONArray("TicketViolationsObject");

                int Total = 0;
                String ticketNo = "";

                for (int l = 0; l < TicketViolationsObjectArray.length(); l++) {
                    TicketViolationsObject d = new Gson().fromJson(TicketViolationsObjectArray.get(l).toString(), TicketViolationsObject.class);
                    MyLogger.error("TicketNo 012: ", d.getViolationAmount());
                    MyLogger.error("TicketNo 012: ", "" + d.getTicketNo());
                    d.setTicketNo(Long.parseLong(ticketNo1));
                    Log.e("ticketNo1001",ticketNo1);
                    Total += Integer.parseInt(d.getViolationAmount());
                    ListClass.violationsObjectsListCancel.add(d);
                    ticketNo = String.valueOf(d.getTicketNo());


                }

//                DepositSlipModel model = new DepositSlipModel();
//                model.setOfflineChallan(offlineArray);
//                ListClass.depositSlipList.add(model);
//                ListClass.totalListOffline.add(Total);

            } catch (JSONException e) {
                Log.e("JSONException001",""+e.getMessage());
                e.printStackTrace();
            }


            ListClass.OfflineModelListCancel.add(offlineModel);
        }
        cursor.close();
        db.close();
        return ListClass.OfflineModelListCancel;
    }

    public ArrayList<OffenderTypeModel> getTable7() {
        SQLiteDatabase db = this.getReadableDatabase();
        String sqlQuery = "SELECT * FROM " + Table7;
        Cursor cursor = db.rawQuery(sqlQuery, null);
        ListClass.offenderList.clear();
        while (cursor.moveToNext()) {
            OffenderTypeModel offenderTypeModel = new OffenderTypeModel();
            String column1Value = cursor.getString(cursor.getColumnIndex(OffenderType));
            String column2Value = cursor.getString(cursor.getColumnIndex(OffenderTypeId));
            offenderTypeModel.setOffenderTypeId(column2Value);
            offenderTypeModel.setOffenderType(column1Value);

            ListClass.offenderList.add(offenderTypeModel);
        }
        cursor.close();
        db.close();
        return ListClass.offenderList;
    }

    public ArrayList<DocumentTypeModel> getTable8() {
        SQLiteDatabase db = this.getReadableDatabase();
        String sqlQuery = "SELECT * FROM " + Table8;
        Cursor cursor = db.rawQuery(sqlQuery, null);
        ListClass.documentList.clear();
        while (cursor.moveToNext()) {
            DocumentTypeModel documentTypeModel = new DocumentTypeModel();
            String column1Value = cursor.getString(cursor.getColumnIndex(DocumentTypeId));
            String column2Value = cursor.getString(cursor.getColumnIndex(DocumentTypeName));
            documentTypeModel.setDocumentTypeId(column1Value);
            documentTypeModel.setDocumentTypeName(column2Value);


            ListClass.documentList.add(documentTypeModel);
        }
        cursor.close();
        db.close();
        return ListClass.documentList;
    }

    public ArrayList<TerminalModel> getTable9(String id) {

        SQLiteDatabase db = this.getReadableDatabase();
        String sqlQuery = "SELECT * FROM " + Table9 + " WHERE district_Id = " + id;
        Cursor cursor = db.rawQuery(sqlQuery, null);
        ListClass.terminalList.clear();

        TerminalModel modal0 = new TerminalModel();
        modal0.setTerminalName("Select Terminal");
        modal0.setDistrictTerminalId("0");
        ListClass.terminalList.add(modal0);
        while (cursor.moveToNext()) {

            TerminalModel modal = new TerminalModel();
            String column0Value = cursor.getString(cursor.getColumnIndex(terminalName));
            String column1Value = cursor.getString(cursor.getColumnIndex(districtTerminalId));
            modal.setTerminalName(column0Value);
            modal.setDistrictTerminalId(column1Value);

            ListClass.terminalList.add(modal);
        }
        cursor.close();
        db.close();

        return ListClass.terminalList;

    }

    public ArrayList<VehicleDistrictModel> getTable10() {
        SQLiteDatabase db = this.getReadableDatabase();
        String sqlQuery = "SELECT * FROM " + Table10;
        Cursor cursor = db.rawQuery(sqlQuery, null);
        ListClass.vehicleDistrictList.clear();
        while (cursor.moveToNext()) {
            VehicleDistrictModel model = new VehicleDistrictModel();
            String column1Value = cursor.getString(cursor.getColumnIndex(vehicleDistrictId));
            String column2Value = cursor.getString(cursor.getColumnIndex(districtName));
            model.setDistrictId(column1Value);
            model.setTerminalName(column2Value);

            ListClass.vehicleDistrictList.add(model);
        }
        cursor.close();
        db.close();
        return ListClass.vehicleDistrictList;
    }

    public int getTable11(String dName) {
        SQLiteDatabase db = this.getReadableDatabase();
        String sqlQuery = "SELECT vehicleDistrictId FROM " + Table10 + " WHERE districtName= '" + dName + "'";
        Cursor cursor = db.rawQuery(sqlQuery, null);
        ListClass.vehicleDistrictList.clear();
        int column1Value = 0;
        while (cursor.moveToNext()) {
            column1Value = cursor.getInt(cursor.getColumnIndex(vehicleDistrictId));
        }
        cursor.close();
        db.close();
        return column1Value;
    }

    public String getTable12() {

        SQLiteDatabase db = this.getReadableDatabase();
//        String sqlQuery = "SELECT * FROM SMSTable ORDER BY insertionTime ASC LIMIT 1";
        String sqlQuery = "SELECT * FROM SMSTable ORDER BY insertionTime DESC LIMIT 1";
        Cursor cursor = db.rawQuery(sqlQuery, null);

        String sms_body = "";
        String ticketNo = "";
        String sms_id = "";
        while (cursor.moveToNext()) {
            sms_id = cursor.getString(cursor.getColumnIndex(id));
            sms_body = cursor.getString(cursor.getColumnIndex(smsBody));
            ticketNo = cursor.getString(cursor.getColumnIndex(TicketNo));
        }
//        AppLog.writeToLog(context, "DB=>sqlite=>SELECT * FROM OfflineData");
        cursor.close();
        db.close();
        MyLogger.error("sms_body001", sms_body);
        return sms_id + "," + sms_body + "," + ticketNo;

    }

    public ArrayList<LogModel> getTable14() {
        SQLiteDatabase db = this.getReadableDatabase();
        String sqlQuery = "SELECT * FROM " + Table14 + " ORDER BY column2 DESC";
        Cursor cursor = db.rawQuery(sqlQuery, null);
        ListClass.logList.clear();
        while (cursor.moveToNext()) {

            LogModel modal = new LogModel();
            String column1Value = cursor.getString(cursor.getColumnIndex(column1));
            String column2Value = cursor.getString(cursor.getColumnIndex(column2));

            modal.setMessage(column1Value);
            modal.setDateTime(column2Value);
            ListClass.logList.add(modal);
        }
        cursor.close();
        db.close();
        return ListClass.logList;
    }
    public ArrayList<LogModel> getTable15() {
        SQLiteDatabase db = this.getReadableDatabase();
//        String sqlQuery = "SELECT * FROM " + Table15;
        String sqlQuery = "SELECT * FROM " + Table15 + " ORDER BY column2 DESC";
        Cursor cursor = db.rawQuery(sqlQuery, null);
        ListClass.vehicleList.clear();



        while (cursor.moveToNext()) {

            LogModel modal = new LogModel();
            String column1Value = cursor.getString(cursor.getColumnIndex(column1));
            String column2Value = cursor.getString(cursor.getColumnIndex(column2));

            modal.setMessage(column1Value);
            modal.setDateTime(column2Value);
            ListClass.logList.add(modal);


        }

        cursor.close();
        db.close();
        return ListClass.logList;
    }


    public int countVehicleCategories() {
        SQLiteDatabase db = this.getReadableDatabase();
        int numRows = (int) DatabaseUtils.queryNumEntries(db, Table1);
        db.close();
        return numRows;
    }

    public int countVehicles() {
        SQLiteDatabase db = this.getReadableDatabase();
        int numRows = (int) DatabaseUtils.queryNumEntries(db, Table2);
        db.close();
        return numRows;
    }

    public int countViolations() {
        SQLiteDatabase db = this.getReadableDatabase();
        int numRows = (int) DatabaseUtils.queryNumEntries(db, Table3);
        db.close();
        return numRows;
    }

    public int countSubViolations() {
        SQLiteDatabase db = this.getReadableDatabase();
        int numRows = (int) DatabaseUtils.queryNumEntries(db, Table4);
        db.close();
        return numRows;
    }

    public int countVehicleViolationsMapping() {
        SQLiteDatabase db = this.getReadableDatabase();
        int numRows = (int) DatabaseUtils.queryNumEntries(db, Table5);
        db.close();
        return numRows;
    }

    public int getNoOfRows6() {
        SQLiteDatabase db = this.getReadableDatabase();
        int numRows = (int) DatabaseUtils.queryNumEntries(db, Table6);
        db.close();
        return numRows;
    }

    public int getNoOfRows15() {
        SQLiteDatabase db = this.getReadableDatabase();
        int numRows = (int) DatabaseUtils.queryNumEntries(db, Table15);
        db.close();
        return numRows;
    }

    public int getNoOfRows11() {
        SQLiteDatabase db = this.getReadableDatabase();
        int numRows = (int) DatabaseUtils.queryNumEntries(db, Table11);
        db.close();
        return numRows;
    }

    public int getNoOfRows12() {
        SQLiteDatabase db = this.getReadableDatabase();
        int numRows = (int) DatabaseUtils.queryNumEntries(db, Table12);
        db.close();
        return numRows;
    }

    public int getNoOfRows13() {
        SQLiteDatabase db = this.getReadableDatabase();
        int numRows = (int) DatabaseUtils.queryNumEntries(db, Table13);
        db.close();
        return numRows;
    }

    public int countOffenderType() {
        SQLiteDatabase db = this.getReadableDatabase();
        int numRows = (int) DatabaseUtils.queryNumEntries(db, Table7);
        db.close();
        return numRows;
    }

    public int countDocType() {
        SQLiteDatabase db = this.getReadableDatabase();
        int numRows = (int) DatabaseUtils.queryNumEntries(db, Table8);
        db.close();
        return numRows;
    }

    public int countTerminals() {
        SQLiteDatabase db = this.getReadableDatabase();
        int numRows = (int) DatabaseUtils.queryNumEntries(db, Table9);
        db.close();
        return numRows;
    }

    public int countVehicleDistricts() {
        SQLiteDatabase db = this.getReadableDatabase();
        int numRows = (int) DatabaseUtils.queryNumEntries(db, Table10);
        db.close();
        return numRows;
    }    public int countInvalidViolations() {
        SQLiteDatabase db = this.getReadableDatabase();
        int numRows = (int) DatabaseUtils.queryNumEntries(db, Table14);
        db.close();
        return numRows;
    }

    public boolean deleteTable6byId(Context context, String ticketNo, String dateTime) {
        SQLiteDatabase db = this.getWritableDatabase();
        String OfflineDataArra = "";
        boolean isUpdated = false;

        try {
            db.beginTransaction();
            Cursor cursor = db.rawQuery("SELECT * FROM " + Table6 + " WHERE " + TicketNo + " = " + ticketNo, null);
            while (cursor.moveToNext()) {
                OfflineDataArra = cursor.getString(cursor.getColumnIndex(OfflineDataArray));
            }

//            long currentTimeMillis = System.currentTimeMillis();
//            Date currentDate = new Date(currentTimeMillis);
//            DateFormat dateFormat = DateFormat.getDateTimeInstance();
//            String formattedDateTime = dateFormat.format(currentDate);
            ContentValues contentValues = new ContentValues();
//            ContentValues contentValues2 = new ContentValues();
            contentValues.put(OfflineDataArray, OfflineDataArra);
            contentValues.put(UploadedDateTime, dateTime);
            contentValues.put(TicketNo, ticketNo);
            if ((OfflineDataArra != "" && ticketNo != "")) {

//                long rowInserted = db.insert(Table11, null, contentValues);
//                if (rowInserted != -1) {
//                    rowInserted1 = (int) rowInserted;
                db.delete(Table6, TicketNo + "=" + ticketNo, null);
                db.execSQL("delete from SMSTable WHERE TicketNo = '" + ticketNo + "'");
//                contentValues2.put(smsBody, body);
//                contentValues2.put(sentTime, formattedDateTime);
//                long ins = db.insert(Table13, null, contentValues2);
//                } else {
//                    MyLogger.error("InsertionError", "Failed to insert data into Table11");
//                }
            }

            cursor.close();

            db.setTransactionSuccessful();
            isUpdated = true;

            AppLog.writeToLog(context, "DB=>sqlite=>SELECT * FROM OfflineData");
            AppLog.writeToLog(context, "DB=>sqlite=>INSERT INTO UploadedChallans");
            AppLog.writeToLog(context, "DB=>sqlite=>DELETE FROM OfflineData");
            AppLog.writeToLog(context, "DB=>sqlite=>INSERT INTO SMSTable");
        } catch (Exception e) {
            isUpdated = false;
            db.endTransaction();
            MyLogger.error("ExceptionTable10", e.getMessage());
        } finally {
            db.endTransaction(); // End the transaction
        }
        db.close();
        return isUpdated;
    }


    public boolean deleteTable15byId(Context context, String ID) {
        SQLiteDatabase db = this.getWritableDatabase();
        String OfflineDataArra = "";
        boolean isUpdated = false;

        try {
            db.beginTransaction();
            Cursor cursor = db.rawQuery("SELECT * FROM Generic2", null);
//            Cursor cursor = db.rawQuery("SELECT * FROM Generic2 WHERE id = '8' ", null);
//            Cursor cursor = db.rawQuery("SELECT * FROM " + Table15 + " WHERE " + id + " = " + ID, null);
            while (cursor.moveToNext()) {
                OfflineDataArra = cursor.getString(cursor.getColumnIndex(column1));
            }


            ContentValues contentValues = new ContentValues();
            contentValues.put(column1, OfflineDataArra);
//            contentValues.put(UploadedDateTime, dateTime);
            if ((OfflineDataArra != "" && id != "")) {
                db.delete(Table15, id + "=" + ID, null);
            }

            cursor.close();

            db.setTransactionSuccessful();
            isUpdated = true;
        } catch (Exception e) {
            isUpdated = false;
            db.endTransaction();
            MyLogger.error("ExceptionTable10", e.getMessage());
        } finally {
            db.endTransaction(); // End the transaction
        }
        db.close();
        return isUpdated;
    }

    public boolean checkTicketNo( String ticketNo) {
        SQLiteDatabase db = this.getWritableDatabase();
        String OfflineDataArra = "";
        String mTicketNo = "";
        boolean isUpdated = true;

        try {
            Cursor cursor = db.rawQuery("SELECT * FROM " + Table6 + " WHERE " + TicketNo + " = " + ticketNo, null);
            while (cursor.moveToNext()) {
                OfflineDataArra = cursor.getString(cursor.getColumnIndex(OfflineDataArray));
                mTicketNo = cursor.getString(cursor.getColumnIndex(TicketNo));
                cursor.close();
                db.close();
                isUpdated = false;
                return isUpdated;
            }
//            cursor.get
            cursor.close();
            db.close();
            isUpdated = true;
            return isUpdated;


        } catch (Exception e) {
            isUpdated = true;
            MyLogger.error("ExceptionTable10", e.getMessage());
            db.close();
            return isUpdated;
        }
    }

    public String getJsonDataFromQueries(Context context, String[] rawQueries) {
        SQLiteDatabase db = getReadableDatabase();
        JSONArray jsonArray = new JSONArray();
        String str;
        try {
            for (String rawQuery : rawQueries) {
                Cursor cursor = db.rawQuery(rawQuery, null);
                if (cursor.moveToFirst()) {
                    do {
                        int columns = cursor.getColumnCount();
                        JSONObject jsonObject = new JSONObject();
                        for (int i = 0; i < columns; i++) {
                            String columnName = cursor.getColumnName(i);
                            String columnValue = cursor.getString(i);
                            jsonObject.put(columnName, columnValue);
                        }
                        jsonArray.put(jsonObject);
                    } while (cursor.moveToNext());
                }
                cursor.close();
            }
            str = jsonArray.toString();
        } catch (JSONException | SQLiteException e) {
            str = e.getMessage();
            MyLogger.error("jsonArray336699", e.getMessage());
        } finally {
            db.close();
        }
        MyLogger.error("jsonArray336699", String.valueOf(jsonArray));

        return str;
    }

    public String executeQuery(String[] queryArray) {
        String str = "";
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            for (String query : queryArray) {
                if (!query.trim().isEmpty()) {
                    db.execSQL(query);
                    str += "|true";
                }
            }
            db.setTransactionSuccessful();
            return str;
        } catch (Exception e) {
            str += "|false";
            return str;
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    public boolean deleteData(String sqlQuery, String[] value) {
        SQLiteDatabase db = getWritableDatabase();

        Object[] args = new Object[]{value[0]};

        try {
            db.execSQL(sqlQuery, args);
            db.close();
            return true; // Successful deletion
        } catch (SQLiteException e) {
            e.printStackTrace();
            return false; // Deletion failed
        }
    }

    public boolean updateData(String sqlQuery, int id, String newValue) {
        SQLiteDatabase db = getWritableDatabase();

        Object[] args = new Object[]{newValue, id};

        try {
            db.execSQL(sqlQuery, args);
            db.close();
            return true; // Successful update
        } catch (SQLiteException e) {
            e.printStackTrace();
            return false; // Update failed
        }
    }

    public JSONArray getJsonDataFromQuery(String rawQuery) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(rawQuery, null);

        JSONArray jsonArray = new JSONArray();
        try {
            if (cursor.moveToFirst()) {
                do {
                    int columns = cursor.getColumnCount();
                    JSONObject jsonObject = new JSONObject();
                    for (int i = 0; i < columns; i++) {
                        String columnName = cursor.getColumnName(i);
                        String columnValue = cursor.getString(i);
                        jsonObject.put(columnName, columnValue);
                    }
                    jsonArray.put(jsonObject);
                } while (cursor.moveToNext());
            }
        } catch (JSONException e) {
            e.printStackTrace();
        } finally {
            cursor.close();
        }
        db.close();

        return jsonArray;
    }
}