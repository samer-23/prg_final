package hospital.designpattern;

import hospital.model.CashPayment;
import hospital.model.PaymentMethod;

public final class CashPaymentFactory extends PaymentMethodFactory {
    @Override public PaymentMethod createPaymentMethod() { return new CashPayment(); }
}
