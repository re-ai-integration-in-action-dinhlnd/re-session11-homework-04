# Thuyết minh Kiến trúc Quản lý Prompt với Cache TTL & Fallback Prompt

## 1. Cơ chế Bộ đệm Cache TTL (Tầng 2)
Việc sử dụng Spring Cache kết hợp với Caffeine (hoặc ConcurrentHashMap) giúp hệ thống không phải liên tục gọi API của Langfuse Server mỗi lần cần sử dụng prompt.
- **Tại sao cần Cache TTL?** Nếu ứng dụng có 1000 lượt yêu cầu LLM mỗi giây, việc gọi trực tiếp đến Langfuse sẽ sinh ra 1000 request/giây dẫn đến quá tải và làm tăng độ trễ (latency).
- **Chiến lược TTL 60 giây (`expireAfterWrite=60s`):** Prompt được lưu trong bộ nhớ cục bộ (In-Memory). Nếu cùng một prompt được yêu cầu trong vòng 60 giây, ứng dụng sẽ lấy ngay từ cache với thời gian đáp ứng (latency) ~ 0ms. Sau 60 giây, cache sẽ hết hạn và ứng dụng sẽ tự động tải phiên bản prompt mới nhất từ Langfuse, đảm bảo ứng dụng luôn được cập nhật prompt mới nếu có thay đổi trên Dashboard mà không cần khởi động lại.

## 2. Chiến lược Phòng thủ Fallback Prompt (Tầng 3)
Ứng dụng gọi API đến Langfuse có rủi ro phụ thuộc bên thứ 3. Nếu máy chủ Langfuse ngoại tuyến (offline) hoặc quá tải, hệ thống LLM không có prompt để hoạt động và sẽ bị crash.
- **Cơ chế hoạt động:** Phương thức `fetchPromptFromLangfuse` được đặt trong khối `try-catch`. Nếu có lỗi kết nối (Connection Refused), timeout, hoặc API trả về lỗi, thay vì throw Exception làm sập luồng xử lý, hệ thống sẽ log cảnh báo và trả về `DEFAULT_FALLBACK_PROMPT` đã được định nghĩa cứng trong code Java.
- **Ý nghĩa thực tiễn:** Điều này giúp đảm bảo tính **High Availability (HA)**. Người dùng cuối sẽ không nhận ra Langfuse đang bị lỗi, vì hệ thống vẫn tiếp tục giao dịch một cách mượt mà thông qua Default Prompt. Cùng lúc đó, log cảnh báo sẽ giúp đội ngũ vận hành (Ops) phát hiện sự cố để khắc phục. Khi kết hợp với Cache TTL, Fallback Prompt cũng được cache trong 60 giây, tránh việc phải retry gây kẹt mạng khi Langfuse thực sự sập.

## Kết luận
Sự kết hợp giữa **Cache TTL** và **Fallback Prompt** giải quyết trọn vẹn 2 bài toán lớn trong LLMOps:
1. **Hiệu năng & Tiết kiệm chi phí:** Giảm độ trễ (latency) về ~0ms và giảm chi phí truy vấn Langfuse.
2. **Khả năng chống chịu lỗi (Resilience):** Hệ thống không bị ảnh hưởng (no downtime) ngay cả khi Langfuse sụp đổ hoàn toàn.
