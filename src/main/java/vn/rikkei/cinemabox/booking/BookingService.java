package vn.rikkei.cinemabox.booking;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.common.ResourceNotFoundException;
import vn.rikkei.cinemabox.customer.*;
import vn.rikkei.cinemabox.payment.PaymentGateway;
import vn.rikkei.cinemabox.showtime.*;

@Service
public class BookingService {
    private final BookingRepository bookings;
    private final CustomerRepository customers;
    private final ShowtimeRepository showtimes;
    private final PaymentGateway paymentGateway;
    public BookingService(BookingRepository bookings, CustomerRepository customers, ShowtimeRepository showtimes, PaymentGateway paymentGateway) {
        this.bookings = bookings; this.customers = customers; this.showtimes = showtimes; this.paymentGateway = paymentGateway;
    }
    @Transactional
    public BookingResponse create(CreateBookingRequest req) {
        Customer customer = customers.findById(req.customerId()).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng id=" + req.customerId()));
        Showtime showtime = showtimes.findLockedById(req.showtimeId()).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy suất chiếu id=" + req.showtimeId()));
        if (showtime.getAvailableSeats() < req.quantity()) throw new NotEnoughSeatsException("Suất chiếu không còn đủ ghế");
        long amount = Math.multiplyExact(showtime.getPrice(), req.quantity());
        if ("GOLD".equals(customer.getMemberLevel())) amount = amount * 90 / 100;
        String ref = paymentGateway.charge(customer.getId(), amount);
        showtime.setAvailableSeats(showtime.getAvailableSeats() - req.quantity());
        Booking b = new Booking(); b.setCustomer(customer); b.setShowtime(showtime); b.setQuantity(req.quantity());
        b.setTotalAmount(amount); b.setStatus("CONFIRMED"); b.setPaymentRef(ref);
        return BookingResponse.from(bookings.saveAndFlush(b));
    }
    @Transactional
    public BookingResponse cancel(Long id) {
        Booking b = bookings.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vé id=" + id));
        if (!"CONFIRMED".equals(b.getStatus())) throw new InvalidBookingStateException("Chỉ có thể huỷ vé CONFIRMED");
        Showtime s = showtimes.findLockedById(b.getShowtime().getId()).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy suất chiếu"));
        b.setStatus("CANCELLED"); s.setAvailableSeats(s.getAvailableSeats() + b.getQuantity());
        return BookingResponse.from(b);
    }
}
