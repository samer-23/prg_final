package Pharmacy;
import Money.Money;
import java.math.BigDecimal;
public class InvoiceItem 
{
    private final String description;
    private final int quantity;
    private final Money unitPrice;
    private final Money amount;

    public InvoiceItem(String description,int quantity,Money unitPrice)
    {
        if(description==null || description.isBlank())
            throw new IllegalArgumentException("Invalid description");
        if(quantity <= 0)
            throw new IllegalArgumentException("Quantity Cannot Be Negative OR Zero");
        if(unitPrice==null || unitPrice.getAmount().compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Unit Price Cannot be Null and His Value Cannot be negative or Zero");
        this.description = description;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.amount = new Money(this.unitPrice.getAmount().multiply(BigDecimal.valueOf(quantity)));
    }
    public String getDescription(){
        return this.description;
    }
    public int getQuantity(){
        return this.quantity;
    }
    public Money getUnitPrice(){
        return this.unitPrice;
    }
    public Money getAmount(){
        return this.amount;
    }
}
