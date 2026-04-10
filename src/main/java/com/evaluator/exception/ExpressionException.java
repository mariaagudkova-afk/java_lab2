package com.evaluator.exception;

/**
 * Исключение, выбрасываемое при ошибке разбора или вычисления выражения.
 */
public class ExpressionException extends RuntimeException {
    public ExpressionException(String message) {
        super(message);
    }

    public ExpressionException(String message, Throwable cause) {
        super(message, cause);
    }
}