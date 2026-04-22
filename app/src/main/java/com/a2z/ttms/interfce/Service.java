package com.a2z.ttms.interfce;

import com.a2z.ttms.controller.ProgressResponseBody;
import com.a2z.ttms.model.request.Req3;
import com.a2z.ttms.model.request.Req4;
import com.a2z.ttms.model.request.Req5;
import com.a2z.ttms.model.request.RequestObject1;
import com.a2z.ttms.model.request.RequestObjectTicketIssuance;
import com.a2z.ttms.model.response.Response3;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;
import retrofit2.http.Url;

public interface Service {
    @Headers("Content-Type: application/json")
    @POST("api/process")
    Call<Response3> Login( @Body Req3 requestObject);

    @Headers("Content-Type: application/json")
    @POST("api/process")
    Call<Response3> IssueChallan(@Body RequestObjectTicketIssuance requestObject);

    @Headers("Content-Type: application/json")
    @POST("api/process")
    Call<Response3> DepositSlip(@Body RequestObject1 requestObject);

    @Headers("Content-Type: application/json")
    @POST("api/process")
    Call<Response3> OfflineTicket(@Body Req4 requestObject);

    @Headers("Content-Type: application/json")
    @POST("api/process")
    Call<Response3> CancelRequest(@Body RequestObjectTicketIssuance requestObject);

    @Headers("Content-Type: application/json")
    @POST("api/process")
    Call<Response3> CheckUpdates(@Body Req3 requestObject);

    @Headers("Content-Type: application/json")
    @POST("api/process")
    Call<Response3> DownloadUpdates(@Body Req3 requestObject);

    @Headers("Content-Type: application/json")
    @POST("api/process")
    Call<Response3> AckUpdate(@Body Req3 requestObject);

    @Headers("Content-Type: application/json")
    @POST("api/process")
    Call<Response3> ForgotPassword(@Body Req3 requestObject);

    @Headers("Content-Type: application/json")
    @POST("api/process")
    Call<Response3> TOTicketPayment(@Body Req5 requestObject);

    @Headers("Content-Type: application/json")
    @POST("api/process")
    Call<Response3> TicketDetail(@Body Req5 requestObject);

    @Headers("Content-Type: application/json")
    @POST("api/process")
    Call<Response3> TodaySummaryReport(@Body Req5 requestObject);

}
