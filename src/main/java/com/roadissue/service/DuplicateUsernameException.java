package com.roadissue.service;

/** Signals that registration cannot use a username already assigned to an account. */
public class DuplicateUsernameException extends RuntimeException {

    public DuplicateUsernameException() {
        super("Username already taken.");
    }
}
