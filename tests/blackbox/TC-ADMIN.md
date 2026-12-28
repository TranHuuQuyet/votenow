# TEST SUMMARY — MODULE PUBLIC DISCOVERY & PLATFORM ADMIN (VOTENOW)

- **Module** — Public Discovery & Platform Admin
- **Phạm vi SRS / BR** — `FR-ADMIN-01..03`, `FR-CAM-04..07`, `FR-ORG-04`
- **Người phụ trách (Tester)** — Nguyễn Huy Công
- **Mã Jira Test Task** — `VN-31`
- **Tài liệu kiểm thử** — [Xem file Test Case trên Google Drive][drive] · [Xem bản Excel tại commit 250f648](https://github.com/TranHuuQuyet/votenow/blob/250f648/tests/blackbox/TC-ADMIN-PUBLIC.xlsx)

## 1. Tổng hợp kết quả theo từng Round (Regression)

| Round / Version | Ngày chạy | Tổng TC | Đã chạy (Executed) | PASS | Retest PASS | FAIL | BLOCKED | Tỉ lệ Pass (%) | Danh sách Bug ID | Link Google Drive |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | --- | --- |
| Round 2 (v1.1) | 2026-12-25 | 20 | 4/20 | 4 | 0 | 0 | 16 | 20% | Chờ cập nhật | [Xem file][drive] |

Theo sheet **Tổng hợp** của bản Excel Round 2, cột **Đã chạy** chỉ tính các ca đã có kết luận PASS, Retest PASS hoặc FAIL. Trong 16 ca BLOCKED, nhiều bước đã thực hiện thành công nhưng vẫn còn tiêu chí chưa xác minh. Tỉ lệ PASS tính trên toàn bộ 20 ca.

## 2. Ghi chú & lỗi nổi bật

- **Môi trường** — React `http://localhost:5173`, Java BE `http://localhost:8080` và Postman.
- **4 ca PASS** — `TC-ADMIN-002`, `004`, `007` và `018`. Các ca này kiểm tra từ khóa không khớp, từ khóa rỗng, kết hợp từ khóa với danh mục và quyền truy cập trang quản trị.
- **4 ca BLOCKED thuộc Public Discovery** — `TC-ADMIN-001` và `003` cần bổ sung bài trùng tiêu đề và bài công khai có tên C++. `TC-ADMIN-005` cần xác nhận phạm vi tìm kiếm trong mô tả. `TC-ADMIN-006` cần đối chiếu ID các bài thuộc danh mục Web & AI.
- **12 ca BLOCKED thuộc Platform Admin** — `TC-ADMIN-008` đến `017`, `019` và `020`. API `GET /api/v1/admin/audit-logs` trả về `500 INTERNAL_ERROR` cả khi không lọc và khi lọc `action=USER_SUSPEND`. Giao diện hiển thị “An unexpected error occurred”. Lỗi truy vấn khiến nhóm chưa thể xác minh các sự kiện đã ghi, bản ghi trùng lặp hoặc sự kiện thành công sau yêu cầu bị từ chối. Riêng `008` và `009` còn cần kiểm tra hiệu lực các phiên đăng nhập cũ.
- **Ghi chú chéo từ VN-29** — Khi chuẩn bị dữ liệu cho `TC-AUTH-012`, nhóm Auth gặp lỗi tại tab Users trên trang `/admin`. Trong lần kiểm tra của VN-31, giao diện báo lỗi khi ô tìm kiếm trống và trả về Demo Voter khi tìm `voter`. Cần tái hiện sau khi tải lại trang và đối chiếu `GET /api/v1/admin/users?page=1&size=20` trước khi kết luận nguyên nhân.
- **Kiểm thử lại** — Bổ sung dữ liệu và bằng chứng còn thiếu, liên kết mã Bug Jira, chạy lại các ca BLOCKED sau khi khắc phục và ghi kết quả vào vòng tiếp theo.

[drive]: https://docs.google.com/spreadsheets/d/1HNsdx2OC01Q12TvP1t1zEXruJNu6yJXT/edit?usp=sharing&ouid=116738411179185049246&rtpof=true&sd=true
