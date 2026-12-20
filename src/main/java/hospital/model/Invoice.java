package hospital.model;

import hospital.enums.InvoiceState;
import java.util.*;
import java.math.BigDecimal;
public class Invoice 
{
    private final String invoiceID;
    private final Money subTotal;
    private final Money discount;
    private final Money total;
    private Money paidAmount;
    private Money remainingBalance;
    private InvoiceState state;
    private final List<InvoiceItem> items;

    public Invoice(String invoiceID,List<InvoiceItem> items,Money discount)
    {
        if(invoiceID==null || invoiceID.isBlank())
            throw new IllegalArgumentException("Invalid Invoice ID");
        if(discount==null)
            throw new IllegalArgumentException("Invalid Discount");
        if(items==null || items.isEmpty())
            throw new IllegalArgumentException("Items Cannot Be Null OR Empty");
        this.invoiceID = invoiceID;
        this.items = new ArrayList<>(items);
        this.discount = discount;
        Money calculateSubTotal = new Money(BigDecimal.ZERO);
        for(InvoiceItem item : this.items)
        {   
            if(item==null)
                throw new IllegalArgumentException("Invoice Item Cannot Be Null");
            calculateSubTotal = calculateSubTotal.add(item.getAmount());
        }
        this.subTotal = calculateSubTotal;
        if(this.discount.getAmount().compareTo(this.subTotal.getAmount()) >= 0)
            throw new IllegalArgumentException("Discount Value Cannot Be Greater Than SubTotal");
        this.total = this.subTotal.subtract(this.discount);
        this.paidAmount = new Money(BigDecimal.ZERO);
        this.remainingBalance = this.total;
        this.state = InvoiceState.UNPAID;
    }

    public String getInvoiceID(){
        return this.invoiceID;
    }
    public Money getSubTotal(){
        return this.subTotal;
    }
    public Money getDiscount(){
        return this.discount;
    }
    public Money getTotal(){
        return this.total;
    }
    public Money getPaidAmount(){
        return this.paidAmount;
    }
    public Money getRemainingBalance(){
        return this.remainingBalance;
    }
    public InvoiceState getState(){
        return this.state;
    }
    public List<InvoiceItem> getItems(){
        return new ArrayList<>(this.items);
    }

    

    public void applyPayment(Money amount)
    {
        if(amount==null)
            throw new IllegalArgumentException("Amount Cannot Be Null");
        if(amount.getAmount().compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Amount Cannot be Zero OR Negative");
        if(amount.getAmount().compareTo(this.remainingBalance.getAmount()) > 0)
            throw new IllegalArgumentException("Amount Cannot be Greater Than Required Balance");
        if(this.state == InvoiceState.PAID)
            throw new IllegalArgumentException("Invoice Already Paid");
        this.paidAmount = this.paidAmount.add(amount);
        this.remainingBalance = this.total.subtract(this.paidAmount);
        if(remainingBalance.getAmount().compareTo(BigDecimal.ZERO) == 0)
            this.state = InvoiceState.PAID;
        else this.state = InvoiceState.PARTIALLY_PAID;
    }
}
