package com.kaloyan.animalpictures.service;

/** Thrown when an external animal API fails or returns nothing usable. */
public class PictureFetchException extends RuntimeException {
    public PictureFetchException(String message) {
        super(message);
    }

    public PictureFetchException(String message, Throwable cause) {
        super(message, cause);
    }
}
