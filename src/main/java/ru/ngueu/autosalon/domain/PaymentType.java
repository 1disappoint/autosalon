package ru.ngueu.autosalon.domain;

/** Форма оплаты по сделке. */
public enum PaymentType {
    CASH("наличные"),
    CREDIT("кредит"),
    INSTALLMENT("рассрочка");

    private final String label;

    PaymentType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
