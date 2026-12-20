package hospital.designpattern;

import hospital.manager.BillingManager;
import hospital.model.Money;
import hospital.model.PaymentMethod;

/** Command whose receiver is BillingManager. */
public final class RecordPaymentCommand implements HospitalCommand {
    private final BillingManager billingManager;
    private final String invoiceId;
    private final Money amount;
    private final PaymentMethod paymentMethod;

    public RecordPaymentCommand(BillingManager billingManager, String invoiceId,
                                Money amount, PaymentMethod paymentMethod) {
        if (billingManager == null) throw new IllegalArgumentException("BillingManager is required");
        this.billingManager = billingManager;
        this.invoiceId = invoiceId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
    }

    @Override public void execute() {
        billingManager.recordPayment(invoiceId, amount, paymentMethod);
    }
}
