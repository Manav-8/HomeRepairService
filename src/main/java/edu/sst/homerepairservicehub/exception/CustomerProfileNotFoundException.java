package edu.sst.homerepairservicehub.exception;

public class CustomerProfileNotFoundException extends RuntimeException {
    public CustomerProfileNotFoundException(Long id) { super("Customer profile " + id + " was not found."); }
}
