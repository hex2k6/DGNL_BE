package vn.rikkei.cinemabox.showtime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.common.ResourceNotFoundException;

@Service
@Transactional(readOnly = true)
public class ShowtimeService {
    private final ShowtimeRepository repository;
    public ShowtimeService(ShowtimeRepository repository) { this.repository = repository; }
    public ShowtimeResponse getById(Long id) {
        return repository.findById(id).map(ShowtimeResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy suất chiếu id=" + id));
    }
}
