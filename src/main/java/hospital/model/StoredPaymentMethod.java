package hospital.model;

import java.math.BigDecimal;

/** Keeps the payment method name for a payment restored from persistent storage. */
public final class StoredPaymentMethod implements PaymentMethod {
    private final String typeName;

    public StoredPaymentMethod(String typeName) {
        if (typeName == null || typeName.isBlank())
            throw new IllegalArgumentException("Payment method name is required");
        this.typeName = typeName;
    }

    public String getTypeName() { return typeName; }

    @Override
    public boolean pay(Money amount) {
        if (amount == null || amount.getAmount().compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Amount must be positive");
        // This object represents a completed historical transaction, not a live processor.
        return true;
    }
}
