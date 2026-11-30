package org.tourism.instructors.application.protocol.exception;

public abstract sealed class ProtocolPublishException extends RuntimeException
        permits ProtocolPublishPermanentException, ProtocolPublishRetryableException {

    protected ProtocolPublishException(Throwable cause) {
        super(cause);
    }
}
