package edu.sst.homerepairservicehub.exception;

public class RepairRequestNotFoundException extends RuntimeException {
    public RepairRequestNotFoundException(Long id) { super("Repair request " + id + " was not found."); }
}
