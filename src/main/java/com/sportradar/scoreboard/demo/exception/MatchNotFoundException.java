package com.sportradar.scoreboard.demo.exception;

public class MatchNotFoundException extends RuntimeException {

    public MatchNotFoundException(Long id) {
        super("No match in progress with id " + id);
    }
}
