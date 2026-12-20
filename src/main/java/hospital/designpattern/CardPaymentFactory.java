package hospital.designpattern;

import hospital.model.CardPayment;
import hospital.model.PaymentMethod;

public final class CardPaymentFactory extends PaymentMethodFactory {
    @Override public PaymentMethod createPaymentMethod() { return new CardPayment(); }
}
