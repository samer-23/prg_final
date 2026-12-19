package Pharmacy;

import Money.Money;
import java.math.BigDecimal;

public class InsurancePayment implements PaymentMethod
{
    @Override
    public boolean pay(Money amount)
    {   
        if(amount==null)
            throw new IllegalArgumentException("Amount Cannot Be Null");
        if(amount.getAmount().compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Amount Cannot Be Negative");
        return true;
    }    
}
