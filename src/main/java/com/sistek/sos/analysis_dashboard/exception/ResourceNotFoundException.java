package com.sistek.sos.analysis_dashboard.exception;

public class ResourceNotFoundException extends RuntimeException {

    // Aranan domain kaynagi bulunamadiginda HTTP 404'e cevrilecek mesaji tasir.
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
