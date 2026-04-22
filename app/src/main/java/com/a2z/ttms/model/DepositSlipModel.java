package com.a2z.ttms.model;

public class DepositSlipModel {
    public int getDepositSlip_ID() {
        return DepositSlip_ID;
    }

    public void setDepositSlip_ID(int depositSlip_ID) {
        DepositSlip_ID = depositSlip_ID;
    }

    public long getTicketNo() {
        return TicketNo;
    }

    public void setTicketNo(long ticketNo) {
        TicketNo = ticketNo;
    }

    public int getAmount() {
        return Amount;
    }

    public void setAmount(int amount) {
        Amount = amount;
    }

    public double getServiceCharges() {
        return ServiceCharges;
    }

    public void setServiceCharges(int serviceCharges) {
        ServiceCharges = serviceCharges;
    }

    public int getChallanAmount() {
        return ChallanAmount;
    }

    public void setChallanAmount(int challanAmount) {
        ChallanAmount = challanAmount;
    }

    public int getTotalServiceCharges() {
        return TotalServiceCharges;
    }

    public void setTotalServiceCharges(int totalServiceCharges) {
        TotalServiceCharges = totalServiceCharges;
    }

    public int getNoOfTickets() {
        return NoOfTickets;
    }

    public void setNoOfTickets(int noOfTickets) {
        NoOfTickets = noOfTickets;
    }

    public int getTotalAmount() {
        return TotalAmount;
    }

    public void setTotalAmount(int totalAmount) {
        TotalAmount = totalAmount;
    }

    public String getOfflineChallan() {
        return offlineChallan;
    }

    public void setOfflineChallan(String offlineChallan) {
        this.offlineChallan = offlineChallan;
    }

    public void setServiceCharges(double serviceCharges) {
        ServiceCharges = serviceCharges;
    }

    String offlineChallan  ;
    int DepositSlip_ID  ;
    long TicketNo ;
    int Amount ;
    double ServiceCharges ;
    int ChallanAmount ;
    int TotalServiceCharges ;
    int NoOfTickets ;
    int TotalAmount ;
}
