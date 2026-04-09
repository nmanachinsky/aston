package com.aston.userservice.exception;

/**
 * Базовое исключение доменного слоя.
 *
 * <p>Все бизнес-исключения приложения должны наследоваться от этого класса,
 * чтобы обеспечить единую иерархию для обработки в {@link GlobalExceptionHandler}.</p>
 */
public abstract class DomainException extends RuntimeException {

    protected DomainException(String message) {
        super(message);
    }

    protected DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
