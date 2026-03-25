package com.teamsky.domain.exception;

public class NoMoreProblemException extends RuntimeException {
    
    public NoMoreProblemException(String message) {
        super(message);
    }
    
    public NoMoreProblemException() {
        super("더 이상 풀 수 있는 문제가 없습니다.");
    }
}
