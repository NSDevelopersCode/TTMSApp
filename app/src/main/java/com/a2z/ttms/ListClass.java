package com.a2z.ttms;

import com.a2z.ttms.model.BillModel;
import com.a2z.ttms.model.DepositSlipModel;
import com.a2z.ttms.model.DocumentTypeModel;
import com.a2z.ttms.model.FragmentModel1;
import com.a2z.ttms.model.FragmentModel2;
import com.a2z.ttms.model.InvalidViolationModel;
import com.a2z.ttms.model.LogModel;
import com.a2z.ttms.model.OffenderTypeModel;
import com.a2z.ttms.model.OfflineModel;
import com.a2z.ttms.model.PrintingObject;
import com.a2z.ttms.model.SubViolationModel;
import com.a2z.ttms.model.TerminalModel;
import com.a2z.ttms.model.TicketDetailObject;
import com.a2z.ttms.model.TicketObject;
import com.a2z.ttms.model.TicketViolationsObject;
import com.a2z.ttms.model.VehicleCategoryModal;
import com.a2z.ttms.model.VehicleDistrictModel;
import com.a2z.ttms.model.VehicleModel;
import com.a2z.ttms.model.VehicleViolationMappingModel;
import com.a2z.ttms.model.ViolationModel;

import java.util.ArrayList;
import java.util.List;


public class ListClass {
    public static final ArrayList<String> testList = new ArrayList<String>();
    public static final ArrayList<BillModel> billList = new ArrayList<BillModel>();

    public static final ArrayList<UploadResponse> uploadResponseList = new ArrayList<UploadResponse>();
    public static final ArrayList<FragmentModel1> fragment1 = new ArrayList<FragmentModel1>();
    public static final ArrayList<FragmentModel2> fragment2 = new ArrayList<FragmentModel2>();
    public static final ArrayList<BillModel> fragment3 = new ArrayList<BillModel>();
    public static final ArrayList<ViolationModel> fragment4 = new ArrayList<ViolationModel>();

    public static final ArrayList<StringBuilder> qrCodeData = new ArrayList<StringBuilder>();
    public static final ArrayList<TicketViolationsObject> violationsObjectsList = new ArrayList<TicketViolationsObject>();
    public static final ArrayList<TicketViolationsObject> violationsObjectsListOffline = new ArrayList<TicketViolationsObject>();
    public static final ArrayList<TicketViolationsObject> violationsObjectsListCancel = new ArrayList<TicketViolationsObject>();
    public static final ArrayList<TicketObject> ticketObjectList = new ArrayList<TicketObject>();
    public static final ArrayList<TicketObject> ticketObjectListOffline = new ArrayList<TicketObject>();
    public static final ArrayList<TicketObject> ticketObjectCancelTickets = new ArrayList<TicketObject>();
    public static final ArrayList<Integer> totalListOffline = new ArrayList<Integer>();
    public static final ArrayList<Integer> dbIds = new ArrayList<Integer>();

    public static final ArrayList<TicketDetailObject> ticketDetailObject = new ArrayList<TicketDetailObject>();
    public static final ArrayList<PrintingObject> printingList = new ArrayList<PrintingObject>();
    public static final ArrayList<PrintingObject> printingList0 = new ArrayList<PrintingObject>();
    public static final ArrayList<PrintingObject> printingListRePrint = new ArrayList<PrintingObject>();
    public static final ArrayList<PrintingObject> printingListQR = new ArrayList<PrintingObject>();
    public static final ArrayList<PrintingObject> printingWebView = new ArrayList<PrintingObject>();
    public static final ArrayList<PrintingObject> printingDepositList = new ArrayList<PrintingObject>();
    public static final ArrayList<DepositSlipModel> depositSlipList = new ArrayList<DepositSlipModel>();
    public static final ArrayList<PrintingObject> printingList2 = new ArrayList<PrintingObject>();
    public static final ArrayList<PrintingObject> printingListOffline = new ArrayList<PrintingObject>();
    public static final ArrayList<PrintingObject> printingListPrintOnly = new ArrayList<PrintingObject>();
    public static final ArrayList<VehicleCategoryModal> categoryList = new ArrayList<VehicleCategoryModal>();
    public static final ArrayList<ViolationModel> violationList = new ArrayList<ViolationModel>();
    public static final ArrayList<SubViolationModel> subViolationList = new ArrayList<SubViolationModel>();
    public static final ArrayList<VehicleViolationMappingModel> mappingList = new ArrayList<VehicleViolationMappingModel>();
    public static final ArrayList<OfflineModel> OfflineModelList = new ArrayList<OfflineModel>();
    public static final ArrayList<OfflineModel> OfflineModelListCancel = new ArrayList<OfflineModel>();
    public static final ArrayList<VehicleModel> vehicleList = new ArrayList<VehicleModel>();
    public static final ArrayList<LogModel> logList = new ArrayList<LogModel>();


    public static final ArrayList<OffenderTypeModel> offenderList = new ArrayList<OffenderTypeModel>();
    public static final ArrayList<DocumentTypeModel> documentList = new ArrayList<DocumentTypeModel>();
    public static final ArrayList<TerminalModel> terminalList = new ArrayList<TerminalModel>();
    public static final ArrayList<VehicleDistrictModel> vehicleDistrictList = new ArrayList<VehicleDistrictModel>();
    public static final ArrayList<InvalidViolationModel> InvalidViolationList = new ArrayList<InvalidViolationModel>();


    public static final ArrayList<String> codes = new ArrayList<String>();
    public static final ArrayList<Float> GrandTotal = new ArrayList<Float>();
    public static final ArrayList<String> offlineTicketNoList = new ArrayList<String>();
//    public static final ArrayList<String> offlineTicketNoList = new ArrayList<String>();



}