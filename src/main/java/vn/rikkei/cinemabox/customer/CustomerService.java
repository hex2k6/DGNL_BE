package vn.rikkei.cinemabox.customer;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rikkei.cinemabox.common.*;

@Service
@Transactional(readOnly = true)
public class CustomerService {
    private final CustomerRepository repository;
    public CustomerService(CustomerRepository repository) { this.repository = repository; }
    public CustomerResponse getById(Long id) {
        return repository.findById(id).map(CustomerResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy khách hàng id=" + id));
    }
    public PageResponse<CustomerResponse> list(int page, int size) {
        if (page < 0 || size < 1 || size > 50) throw new IllegalArgumentException("page hoặc size ngoài phạm vi");
        return PageResponse.from(repository.findAll(PageRequest.of(page, size, Sort.by("id").ascending())).map(CustomerResponse::from));
    }
    @Transactional
    public CustomerResponse create(CreateCustomerRequest req) {
        if (repository.existsByEmail(req.email())) throw new DuplicateCustomerException("Email đã được sử dụng");
        Customer c = new Customer(); c.setFullName(req.fullName().trim()); c.setEmail(req.email());
        c.setPhone(req.phone()); c.setMemberLevel(req.memberLevel() == null ? "STANDARD" : req.memberLevel());
        return CustomerResponse.from(repository.saveAndFlush(c));
    }
}
