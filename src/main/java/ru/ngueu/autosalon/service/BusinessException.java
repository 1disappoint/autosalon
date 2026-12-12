package ru.ngueu.autosalon.service;

/** Исключение нарушения бизнес-правила. */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
