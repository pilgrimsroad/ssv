package com.david.ssv.exception;

public class DatabaseUpdateException extends RuntimeException {
  public DatabaseUpdateException(String message, Throwable cause) {
    super(message, cause);
  }
}
