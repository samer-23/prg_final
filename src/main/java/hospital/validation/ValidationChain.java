package hospital.validation;

import java.util.Objects;
import java.util.function.Consumer;

/** Chain of Responsibility for running small validation handlers in order. */
public final class ValidationChain<T> {
    private Handler<T> first;
    private Handler<T> last;

    public ValidationChain<T> addRule(Consumer<T> rule) {
        Objects.requireNonNull(rule, "Validation rule is required");
        Handler<T> handler = new Handler<>(rule);
        if (first == null) first = handler;
        else last.next = handler;
        last = handler;
        return this;
    }

    public void validate(T value) {
        if (first == null) throw new IllegalStateException("Validation chain has no rules");
        first.handle(value);
    }

    private static final class Handler<T> {
        private final Consumer<T> rule;
        private Handler<T> next;

        private Handler(Consumer<T> rule) { this.rule = rule; }

        private void handle(T value) {
            rule.accept(value);
            if (next != null) next.handle(value);
        }
    }
}
