package vn.rikkei.cinemabox.booking;

import jakarta.validation.constraints.*;
public record CreateBookingRequest(@NotNull(message="customerId là bắt buộc") @Positive(message="customerId phải lớn hơn 0") Long customerId,
        @NotNull(message="showtimeId là bắt buộc") @Positive(message="showtimeId phải lớn hơn 0") Long showtimeId,
        @NotNull(message="quantity là bắt buộc") @Min(value=1,message="quantity tối thiểu là 1") @Max(value=10,message="quantity tối đa là 10") Integer quantity) { }
