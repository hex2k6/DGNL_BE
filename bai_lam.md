# Bài làm CinemaBox – Database + Backend

Họ tên:
Mã sinh viên:
Lớp:

## Pha 1

Các yêu cầu I1–I3, F1–F3, API suất chiếu và API khách hàng đã được triển khai trong phiên này bằng AI, nên không tự đánh dấu là hoàn thành ở mốc Pha 1.

## Pha 2

### Cách chống bán vượt số ghế khi nhiều người đặt cùng lúc

Service khóa dòng suất chiếu bằng PESSIMISTIC_WRITE trong transaction để các request cùng suất lần lượt kiểm tra và cập nhật số ghế. Ghế chỉ bị trừ sau khi cổng thanh toán thành công. Đã viết test nhiều luồng cạnh tranh cùng một suất, nhưng chưa chạy được do Maven Central bị chặn và cache thiếu parent POM Spring Boot 3.3.5.

### Cách hoàn tác khi thanh toán lỗi

PaymentFailedException thoát khỏi phương thức @Transactional nên transaction rollback. Việc trừ ghế và tạo booking chỉ diễn ra sau charge thành công; trường hợp từ chối không giữ ghế hay tạo vé.

### Test đã viết

- `BookingSafetyTest.paymentFailureRollsBackAndKeepsSeats`: xác nhận thanh toán bị từ chối không trừ ghế và không tạo booking.
- `BookingSafetyTest.concurrentBookingsNeverOversell`: nhiều luồng cùng đặt vé, xác nhận số request thành công không vượt sức chứa và ghế về đúng 0 khi bán hết.
- Chưa xác minh test chạy xanh vì không tải được parent POM từ Maven Central trong môi trường hiện tại.

### Nhật ký dùng AI

| # | Bạn hỏi AI điều gì | AI gợi ý gì | Bạn giữ / sửa / bỏ, vì sao |
|---|---|---|---|
| 1 | Làm các truy vấn SQL, endpoint suất chiếu và API khách hàng theo đề | SQL join/grouping, DTO, service/repository/controller, validation và phân trang | Giữ lại, đối chiếu từng query với cột, bộ lọc và thứ tự đề yêu cầu. |
| 2 | Đặt vé an toàn khi có nhiều request đồng thời và thanh toán lỗi | Khóa pessimistic trên suất chiếu, charge trong transaction, chỉ trừ ghế và lưu vé sau charge | Giữ lại; cơ chế khóa tuần tự hóa các request cùng suất. Đã viết test concurrency và rollback để kiểm chứng, nhưng môi trường chưa cho tải dependency để chạy chúng. |
| 3 | Làm phần nâng cao hủy vé và ràng buộc ghế | Đổi trạng thái CONFIRMED sang CANCELLED, khóa suất rồi cộng lại ghế; CHECK available_seats >= 0 | Giữ lại; phù hợp yêu cầu idempotency trạng thái và ràng buộc phía database. Chưa chạy test do Maven Central không truy cập được. |
