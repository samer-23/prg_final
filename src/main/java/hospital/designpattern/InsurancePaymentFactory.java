package hospital.designpattern;

import hospital.model.InsurancePayment;
import hospital.model.PaymentMethod;

public final class InsurancePaymentFactory extends PaymentMethodFactory {
    @Override public PaymentMethod createPaymentMethod() { return new InsurancePayment(); }
}
