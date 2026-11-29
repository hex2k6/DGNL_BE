package vn.rikkei.cinemabox;

import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.support.TransactionTemplate;
import vn.rikkei.cinemabox.booking.*;
import vn.rikkei.cinemabox.showtime.ShowtimeRepository;

@SpringBootTest
class BookingSafetyTest {
    @Autowired BookingService service;
    @Autowired BookingRepository bookings;
    @Autowired ShowtimeRepository showtimes;
    @Autowired TransactionTemplate transactions;

    @Test
    void paymentFailureRollsBackAndKeepsSeats() {
        int seatsBefore = showtimes.findById(4L).orElseThrow().getAvailableSeats();
        long bookingsBefore = bookings.count();
        assertThrows(RuntimeException.class, () -> service.create(new CreateBookingRequest(2L, 4L, 10)));
        assertEquals(seatsBefore, showtimes.findById(4L).orElseThrow().getAvailableSeats());
        assertEquals(bookingsBefore, bookings.count());
    }

    @Test
    void concurrentBookingsNeverOversell() throws Exception {
        int seatsBefore = showtimes.findById(7L).orElseThrow().getAvailableSeats();
        int requests = seatsBefore + 4;
        ExecutorService pool = Executors.newFixedThreadPool(Math.min(requests, 12));
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> futures = new ArrayList<>();
        for (int i = 0; i < requests; i++) futures.add(pool.submit(() -> {
            start.await();
            try { service.create(new CreateBookingRequest(2L, 7L, 1)); return true; }
            catch (NotEnoughSeatsException e) { return false; }
        }));
        start.countDown();
        int successes = 0;
        try { for (Future<Boolean> f : futures) if (f.get(30, TimeUnit.SECONDS)) successes++; }
        finally { pool.shutdownNow(); }
        assertEquals(seatsBefore, successes);
        assertEquals(0, showtimes.findById(7L).orElseThrow().getAvailableSeats());
    }
}
