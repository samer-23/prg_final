package hospital.model;

/**
 * PaymentMethod
 */
public interface PaymentMethod 
{
    boolean pay(Money amount);
}
