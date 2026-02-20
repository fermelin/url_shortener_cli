package com.example.shortener.service;

/**
 * Ошибка, связанная с невозможностью перейти по короткой ссылке.
 * Используется для удобства тестирования и читаемости кода.
 */
public class LinkAccessException extends RuntimeException {
    public LinkAccessException(String message) {
        super(message);
    }
}
