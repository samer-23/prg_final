package hospital.designpattern;

import hospital.model.CardPayment;
import hospital.model.CashPayment;
import hospital.model.InsurancePayment;
import hospital.model.PaymentMethod;

/** Creator in the Factory Method pattern; concrete creators choose the product type. */
public abstract class PaymentMethodFactory {
    public enum Type { CASH, CARD, INSURANCE }

    public abstract PaymentMethod createPaymentMethod();

    public static PaymentMethod create(Type type) {
        return creator(type).createPaymentMethod();
    }

    public static PaymentMethodFactory creator(Type type) {
        if (type == null) throw new IllegalArgumentException("Payment type is required");
        switch (type) {
            case CASH: return new CashPaymentFactory();
            case CARD: return new CardPaymentFactory();
            case INSURANCE: return new InsurancePaymentFactory();
            default: throw new IllegalArgumentException("Unsupported payment type: " + type);
        }
    }

    public static PaymentMethod fromStoredName(String name) {
        if ("CashPayment".equals(name)) return creator(Type.CASH).createPaymentMethod();
        if ("CardPayment".equals(name)) return creator(Type.CARD).createPaymentMethod();
        if ("InsurancePayment".equals(name)) return creator(Type.INSURANCE).createPaymentMethod();
        throw new IllegalArgumentException("Unknown payment method: " + name);
    }
}
