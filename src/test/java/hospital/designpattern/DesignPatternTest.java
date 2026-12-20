package hospital.designpattern;

import hospital.department.Department;
import hospital.manager.AppointmentManager;
import hospital.manager.BillingManager;
import hospital.model.CardPayment;
import hospital.model.CashPayment;
import hospital.model.Money;
import hospital.patient.Patient;
import hospital.users.Doctor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class DesignPatternTest {
    public static void main(String[] args) {
        check(PaymentMethodFactory.create(PaymentMethodFactory.Type.CASH) instanceof CashPayment,
                "Factory creates cash strategy");
        check(PaymentMethodFactory.create(PaymentMethodFactory.Type.CARD) instanceof CardPayment,
                "Factory creates card strategy");

        AppointmentManager appointments = new AppointmentManager(30);
        Patient patient = new Patient("P-1", "Patient One", "555-0001", "Address",
                LocalDate.of(1990, 1, 1), "555-0002");
        Doctor doctor = new Doctor("U-1", "doctor1", "hash", "D-1", "Doctor One",
                "General", 100, new Department("DEP-1", "General"));
        appointments.bookAppointment(patient, doctor, LocalDate.now().plusDays(1).atTime(10, 0));

        BillingManager billing = new BillingManager(appointments);
        List<String> events = new ArrayList<>();
        HospitalEventObserver observer = event -> events.add(event.getType() + ":" + event.getEntityId());
        billing.addObserver(observer);
        var invoice = billing.generateInvoice("APT-1");
        new CommandInvoker().execute(new RecordPaymentCommand(billing, invoice.getInvoiceID(),
                new Money(new BigDecimal("25.00")), PaymentMethodFactory.create(PaymentMethodFactory.Type.CASH)));
        check(events.size() == 2 && events.get(0).startsWith("INVOICE_CREATED:")
                && events.get(1).startsWith("PAYMENT_RECORDED:"), "Observer sees successful billing operations");
        check(billing.getBalance(invoice.getInvoiceID()).getAmount()
                .compareTo(new BigDecimal("75.00")) == 0, "Command executed payment through BillingManager");
        billing.removeObserver(observer);

        System.out.println("DesignPatternTest passed");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
