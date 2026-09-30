package com.sistek.sos.analysis_dashboard.exception;

public class InvalidParameterException extends RuntimeException {

    // Is kurali veya istemci parametresi hatasini aciklayici mesajla ust katmana tasir.
    public InvalidParameterException(String message) {
        super(message);
    }
}
