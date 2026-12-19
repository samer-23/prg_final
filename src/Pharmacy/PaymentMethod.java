package Pharmacy;
import Money.Money;
/**
 * PaymentMethod
 */
public interface PaymentMethod 
{
    boolean pay(Money amount);
}
