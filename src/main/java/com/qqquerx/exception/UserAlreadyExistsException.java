package com.qqquerx.exception;

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String name) {
        super("Пользователь с именем - " + name + " уже существует");
    }
}
