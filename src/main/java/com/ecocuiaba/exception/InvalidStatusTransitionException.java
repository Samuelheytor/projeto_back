package com.ecocuiaba.exception;

public class InvalidStatusTransitionException extends BusinessRuleException {

    public InvalidStatusTransitionException(String fromStatus, String toStatus) {
        super(String.format("Invalid status transition from %s to %s", fromStatus, toStatus), "INVALID_STATUS_TRANSITION");
    }

    public InvalidStatusTransitionException(String message) {
        super(message, "INVALID_STATUS_TRANSITION");
    }
}