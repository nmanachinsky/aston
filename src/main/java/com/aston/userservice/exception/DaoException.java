package com.aston.userservice.exception;

/**
 * Исключение, выбрасываемое при ошибках на уровне доступа к данным.
 */
public class DaoException extends RuntimeException {

    public DaoException(String message) {
        super(message);
    }

    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
