package com.hospital.model;

/**
 * Bill - Model class for OPD billing data
 */
public class Bill {

    private int id;
    private int patientId;
    private int queueId;
    private double consultationFee;
    private double serviceCharge;
    private double medicineCharge;
    private double discount;
    private double totalAmount;
    private String paymentStatus;
    private String paymentMode;
    private String billDate;

    public Bill() {}

    public double calculateTotal() {
        this.totalAmount = (consultationFee + serviceCharge + medicineCharge) - discount;
        return this.totalAmount;
    }

    // Getters and Setters
    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }
    public int getPatientId()                   { return patientId; }
    public void setPatientId(int p)             { this.patientId = p; }
    public int getQueueId()                     { return queueId; }
    public void setQueueId(int q)               { this.queueId = q; }
    public double getConsultationFee()          { return consultationFee; }
    public void setConsultationFee(double f)    { this.consultationFee = f; }
    public double getServiceCharge()            { return serviceCharge; }
    public void setServiceCharge(double s)      { this.serviceCharge = s; }
    public double getMedicineCharge()           { return medicineCharge; }
    public void setMedicineCharge(double m)     { this.medicineCharge = m; }
    public double getDiscount()                 { return discount; }
    public void setDiscount(double d)           { this.discount = d; }
    public double getTotalAmount()              { return totalAmount; }
    public void setTotalAmount(double t)        { this.totalAmount = t; }
    public String getPaymentStatus()            { return paymentStatus; }
    public void setPaymentStatus(String s)      { this.paymentStatus = s; }
    public String getPaymentMode()              { return paymentMode; }
    public void setPaymentMode(String m)        { this.paymentMode = m; }
    public String getBillDate()                 { return billDate; }
    public void setBillDate(String d)           { this.billDate = d; }
}
