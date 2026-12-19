package Money;
import java.math.BigDecimal;

public class Money
{
    private final BigDecimal amount;

    public Money(BigDecimal amount)
    {
        if(amount==null || amount.signum() < 0)
            throw new IllegalArgumentException("Invalid Amount");
        this.amount = amount;
    }

    public Money add(Money other)
    {   
        if(other==null)
            throw new IllegalArgumentException("Money Cannot Be Null");
        return new Money(this.amount.add(other.amount));
    }
    
    public Money subtract(Money other)
    {   
        if(other==null)
            throw new IllegalArgumentException("Money Cannot Be Null");
        return new Money(this.amount.subtract(other.amount));
    }

    public BigDecimal getAmount()
    {
        return this.amount;
    }

}