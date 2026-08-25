# Bài Phân Tích: Cơ chế ThreadLocal của MDC và Rủi ro Quản lý Vòng đời

Trong hệ thống xử lý phân tán như RikkeiPay Assistant, mỗi request của người dùng khi đi qua Spring Boot sẽ được xử lý bởi một luồng (thread) độc lập. Để gắn kết tất cả các log được sinh ra trong quá trình xử lý request đó (từ Filter, Controller, Service đến Repository), chúng ta sử dụng **MDC (Mapped Diagnostic Context)** của SLF4J.

## 1. Cơ chế hoạt động của MDC và ThreadLocal
MDC hoạt động dựa trên cơ chế **ThreadLocal** trong Java.
- **ThreadLocal** cho phép tạo ra các biến mà mỗi thread có một bản sao độc lập.
- Khi ta gọi `MDC.put("trace_id", traceId)`, SLF4J sẽ lưu trữ `trace_id` vào một Map cục bộ của *chính luồng đang thực thi request đó*.
- Các layer khác (Controller, Service) khi gọi log (`log.info()`), thư viện logback sẽ tự động tra cứu biến `trace_id` trong ThreadLocal của luồng hiện tại để in ra. Nhờ vậy, ta không cần phải truyền biến `traceId` lặp đi lặp lại qua hàng chục hàm (tránh "ô nhiễm" tham số hàm).

## 2. Rủi ro rò rỉ bộ nhớ (Memory Leak) và Nhiễm chéo dữ liệu
Spring Boot (hoặc Tomcat) không tạo một thread mới cho mỗi request rồi hủy đi. Thay vào đó, nó sử dụng **Thread Pool** (hồ chứa luồng) để tái sử dụng luồng nhằm tối ưu hiệu năng.

### Chuyện gì xảy ra nếu quên `MDC.clear()` (hoặc `MDC.remove()`)?
Khi Request A kết thúc, luồng xử lý nó (ví dụ: `http-nio-8080-exec-1`) được trả về Thread Pool. 
- Nếu không gọi `MDC.clear()`, giá trị `trace_id` của Request A vẫn còn nằm nguyên trong ThreadLocal của luồng `exec-1`.
- Lát sau, Request B (của một khách hàng khác) đến, và Tomcat tình cờ lấy đúng luồng `exec-1` để xử lý.
- Nếu ở Request B, Filter chưa kịp đè `trace_id` mới (hoặc bỏ sót), thì toàn bộ log của Request B sẽ in ra `trace_id` của Request A! Đây gọi là hiện tượng **Nhiễm chéo dữ liệu (Data Bleeding)**. Kỹ sư DevOps khi tra cứu log sẽ kết luận sai nguyên nhân lỗi của Request B vì nó dính mã của Request A.
- Nếu vòng đời của object được đẩy vào MDC lớn và không bao giờ bị xóa, nó sẽ cản trở Garbage Collector thu hồi vùng nhớ đó, dẫn đến **Memory Leak**.

## 3. Giải pháp Bắt buộc (Best Practice)
Vì vậy, khi làm việc với Filter và MDC, quy tắc vàng là **luôn bao bọc bằng `try-finally`**:

```java
try {
    MDC.put("trace_id", traceId);
    filterChain.doFilter(request, response);
} finally {
    // Block finally luôn được thực thi dù request thành công hay quăng Exception
    MDC.remove("trace_id"); 
}
```
Khối `finally` đảm bảo rằng trước khi thread được trả về Pool, nó đã được dọn dẹp sạch sẽ trạng thái, giữ cho hệ thống RikkeiPay luôn ổn định và chính xác trong việc tra cứu log (Root Cause Analysis).
