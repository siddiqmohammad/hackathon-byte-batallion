package com.bytebattalion.hackathon.exception;

public class TeamAlreadyJoinedException extends RuntimeException {
    public TeamAlreadyJoinedException(String message) {
        super(message);
    }
}
