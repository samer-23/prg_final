package Pharmacy;
import Money.Money;
import java.math.BigDecimal;

import java.time.LocalDateTime;

public class Payment 
{
    private final String paymentID;
    private final Money amount;  
    private final LocalDateTime paymentDate;
    private PaymentMethod method;

    public Payment(String paymentID,Money amount,LocalDateTime paymentDate,PaymentMethod method)
    {
        if(paymentID==null || paymentID.isBlank())
            throw new IllegalArgumentException("Payment ID Cannot Be Null");
        if(amount==null || amount.getAmount().compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Amount Cannot Be Null or Negative or Zero");
        if(paymentDate==null)
            throw new IllegalArgumentException("Payment Date Cannot Be Null");
        if(method==null)
            throw new IllegalArgumentException("Payment Method Cannot Be Null");
        this.paymentID = paymentID;
        this.amount = amount;
        this.paymentDate = paymentDate;
        this.method = method;
    }

    public String getPaymentID(){
        return this.paymentID;
    }
    public Money getAmount(){
        return this.amount;
    }
    public LocalDateTime getPaymentDate(){
        return this.paymentDate;
    }
    public PaymentMethod getMethod(){
        return this.method;
    }

    public void setMethod(PaymentMethod newMethod)
    {
        if(newMethod==null)
            throw new IllegalArgumentException("Payment Method Cannot Be Null");
        this.method = newMethod;
    }
}
