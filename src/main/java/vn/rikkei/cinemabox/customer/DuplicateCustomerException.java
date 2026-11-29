package vn.rikkei.cinemabox.customer;

public class DuplicateCustomerException extends RuntimeException {
    public DuplicateCustomerException(String message) { super(message); }
}
