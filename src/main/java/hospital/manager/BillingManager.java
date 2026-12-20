package hospital.manager;

import hospital.model.Invoice;
import hospital.model.Money;
import hospital.model.Payment;
import hospital.model.PaymentMethod;
import hospital.model.InvoiceItem;
import hospital.appointment.Appointment;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.time.LocalDate;
import hospital.persistence.FileHandler;
import hospital.model.CashPayment;
import hospital.model.CardPayment;
import hospital.model.InsurancePayment;
import hospital.model.StoredPaymentMethod;
import hospital.designpattern.HospitalEvent;
import hospital.designpattern.HospitalEventObserver;
import hospital.designpattern.HospitalEventPublisher;
import hospital.designpattern.PaymentMethodFactory;
import java.util.concurrent.CopyOnWriteArrayList;

public class BillingManager implements HospitalEventPublisher {
    private final Map<String, Invoice> invoices = new HashMap<>();
    private final Map<String, List<Payment>> paymentsByInvoice =
            new HashMap<>();
    private final AppointmentManager appointmentManager;
    private int nextInvoiceId = 1;
    private int nextPaymentId = 1;
    private final FileHandler fileHandler;
    private final List<HospitalEventObserver> observers = new CopyOnWriteArrayList<>();

    @Override public void addObserver(HospitalEventObserver observer) {
        if (observer == null) throw new IllegalArgumentException("Observer is required");
        if (!observers.contains(observer)) observers.add(observer);
    }

    @Override public void removeObserver(HospitalEventObserver observer) {
        observers.remove(observer);
    }

    private void notifyObservers(String type, String entityId) {
        HospitalEvent event = new HospitalEvent(type, entityId);
        for (HospitalEventObserver observer : observers) observer.onHospitalEvent(event);
    }

    public BillingManager(AppointmentManager appointmentManager) {
        this(appointmentManager, null);
    }

    public BillingManager(AppointmentManager appointmentManager, FileHandler fileHandler) {
        if (appointmentManager == null) {
            throw new IllegalArgumentException(
                    "AppointmentManager is required");
        }
        this.appointmentManager = appointmentManager;
        this.fileHandler = fileHandler;
        if (fileHandler != null) loadSavedData();
    }

    public Invoice generateInvoice(String appointmentId) {
        if (appointmentId == null || appointmentId.isBlank()) {
            throw new IllegalArgumentException("Appointment ID is required");
        }

        Appointment appointment = appointmentManager.getAppointment(appointmentId);

        String invoiceId = "INV-" + nextInvoiceId++;
        Money consultationFee = new Money(
                BigDecimal.valueOf(appointment.getDoctor().getConsultationFee()));
        Invoice invoice = new Invoice(invoiceId,
                List.of(new InvoiceItem("Consultation fee", 1, consultationFee)),
                Money.zero());

        invoices.put(invoiceId, invoice);
        paymentsByInvoice.put(invoiceId, new ArrayList<>());
        persist();
        notifyObservers("INVOICE_CREATED", invoiceId);

        return invoice;
    }

    public void recordPayment(
            String invoiceId,
            Money amount,
            PaymentMethod method) {
        Invoice invoice = getRequiredInvoice(invoiceId);

        if (amount == null || amount.isZeroOrNegative()) {
            throw new IllegalArgumentException(
                    "Payment amount must be positive");
        }
        if (method == null) {
            throw new IllegalArgumentException("Payment method is required");
        }

        Money balance = invoice.getRemainingBalance();
        if (amount.isGreaterThan(balance)) {
            throw new IllegalArgumentException(
                    "Payment cannot exceed the invoice balance");
        }

        Payment payment = new Payment(
                "PAY-" + nextPaymentId++,
                amount,
                LocalDateTime.now(),
                method
        );

        invoice.applyPayment(amount);
        paymentsByInvoice.get(invoiceId).add(payment);
        persist();
        notifyObservers("PAYMENT_RECORDED", invoiceId);
    }

    public Money getBalance(String invoiceId) {
        return getRequiredInvoice(invoiceId).getRemainingBalance();
    }

    public List<Payment> getPaymentHistory(String invoiceId) {
        getRequiredInvoice(invoiceId);
        return new ArrayList<>(paymentsByInvoice.get(invoiceId));
    }

    public List<Invoice> getAllInvoices() { return new ArrayList<>(invoices.values()); }

    public Money getRevenueFor(LocalDate date) {
        if (date == null) throw new IllegalArgumentException("Date is required");
        return getRevenueBetween(date, date);
    }

    public Money getRevenueBetween(LocalDate dateFrom, LocalDate dateTo) {
        if (dateFrom == null || dateTo == null || dateFrom.isAfter(dateTo)) {
            throw new IllegalArgumentException("Invalid revenue date range");
        }

        Money total = Money.zero();
        for (List<Payment> invoicePayments : paymentsByInvoice.values()) {
            for (Payment payment : invoicePayments) {
                LocalDate paymentDate = payment.getPaymentDate().toLocalDate();
                if (!paymentDate.isBefore(dateFrom) && !paymentDate.isAfter(dateTo)) {
                    total = total.add(payment.getAmount());
                }
            }
        }
        return total;
    }

    private Invoice getRequiredInvoice(String invoiceId) {
        if (invoiceId == null || invoiceId.isBlank()) {
            throw new IllegalArgumentException("Invoice ID is required");
        }

        Invoice invoice = invoices.get(invoiceId);
        if (invoice == null) {
            throw new IllegalArgumentException(
                    "Invoice not found: " + invoiceId);
        }

        return invoice;
    }

    private void persist() {
        if (fileHandler == null) return;
        List<List<String>> invoiceRows = new ArrayList<>();
        List<List<String>> paymentRows = new ArrayList<>();
        for (Invoice invoice : invoices.values()) {
            List<String> row = new ArrayList<>();
            row.add(invoice.getInvoiceID()); row.add(invoice.getDiscount().getAmount().toPlainString());
            row.add(Integer.toString(invoice.getItems().size()));
            for (InvoiceItem item : invoice.getItems()) {
                row.add(item.getDescription()); row.add(Integer.toString(item.getQuantity()));
                row.add(item.getUnitPrice().getAmount().toPlainString());
            }
            invoiceRows.add(row);
            for (Payment payment : paymentsByInvoice.getOrDefault(invoice.getInvoiceID(), List.of())) {
                paymentRows.add(List.of(invoice.getInvoiceID(), payment.getPaymentID(),
                        payment.getAmount().getAmount().toPlainString(), payment.getPaymentDate().toString(),
                        paymentMethodName(payment.getMethod())));
            }
        }
        fileHandler.saveRecords("invoices.csv", invoiceRows);
        fileHandler.saveRecords("payments.csv", paymentRows);
    }

    private void loadSavedData() {
        for (List<String> row : fileHandler.loadRecords("invoices.csv")) {
            int count = Integer.parseInt(row.get(2));
            if (row.size() != 3 + count * 3) throw new IllegalStateException("Malformed invoice record");
            List<InvoiceItem> items = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                int at = 3 + i * 3;
                items.add(new InvoiceItem(row.get(at), Integer.parseInt(row.get(at + 1)),
                        new Money(new BigDecimal(row.get(at + 2)))));
            }
            Invoice invoice = new Invoice(row.get(0), items, new Money(new BigDecimal(row.get(1))));
            invoices.put(invoice.getInvoiceID(), invoice);
            paymentsByInvoice.put(invoice.getInvoiceID(), new ArrayList<>());
            nextInvoiceId = Math.max(nextInvoiceId, sequence(invoice.getInvoiceID(), "INV-"));
        }
        for (List<String> row : fileHandler.loadRecords("payments.csv")) {
            Invoice invoice = getRequiredInvoice(row.get(0));
            PaymentMethod method;
            try { method = PaymentMethodFactory.fromStoredName(row.get(4)); }
            catch (IllegalArgumentException unknownType) { method = new StoredPaymentMethod(row.get(4)); }
            Money amount = new Money(new BigDecimal(row.get(2)));
            invoice.applyPayment(amount);
            Payment payment = new Payment(row.get(1), amount, LocalDateTime.parse(row.get(3)), method);
            paymentsByInvoice.get(row.get(0)).add(payment);
            nextPaymentId = Math.max(nextPaymentId, sequence(payment.getPaymentID(), "PAY-"));
        }
    }

    private static int sequence(String id, String prefix) {
        try { return Integer.parseInt(id.substring(prefix.length())) + 1; }
        catch (RuntimeException ignored) { return 1; }
    }

    private static String paymentMethodName(PaymentMethod method) {
        if (method instanceof StoredPaymentMethod) return ((StoredPaymentMethod) method).getTypeName();
        return method.getClass().getSimpleName();
    }
}
