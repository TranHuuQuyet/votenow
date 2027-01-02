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
| Round 3 (v1.2) | 2026-12-31 | 20 | 19/20 | 7 | 12 | 0 | 1 | 95% | VN-33, VN-37 | [Xem file][drive-r3] |

Theo sheet **Tổng hợp** của bản Excel Round 2, cột **Đã chạy** chỉ tính các ca đã có kết luận PASS, Retest PASS hoặc FAIL. Trong 16 ca BLOCKED, nhiều bước đã thực hiện thành công nhưng vẫn còn tiêu chí chưa xác minh. Tỉ lệ PASS tính trên toàn bộ 20 ca.

## 2. Ghi chú & lỗi nổi bật (Cập nhật Round 3 — 2026-12-31)

- **Môi trường** — React `http://localhost:5173`, Java BE `http://localhost:8080` và Postman.
- **7 ca PASS** — `TC-ADMIN-001`, `002`, `004`, `005`, `006`, `007` và `018`.
- **12 ca Retest PASS thuộc Platform Admin** — `TC-ADMIN-008` đến `017`, `019` và `020` đã được mở khóa và retest thành công sau khi khắc phục `VN-33` và `VN-37` (`GET /api/v1/admin/audit-logs` và tìm kiếm Users trên `/admin` hoạt động bình thường, trả về `200 OK`, xác minh đầy đủ Audit Log và thu hồi phiên đăng nhập).
- **1 ca BLOCKED thuộc Public Discovery** — `TC-ADMIN-003` cần bổ sung bài trùng tiêu đề và bài công khai có tên `C++`.
- **Ghi chú Round 2 (lịch sử)** — Trước khi khắc phục `VN-33` và `VN-37`, `GET /api/v1/admin/audit-logs` trả về `500 INTERNAL_ERROR` khiến 12 ca Platform Admin bị `BLOCKED`.

[drive]: https://docs.google.com/spreadsheets/d/1HNsdx2OC01Q12TvP1t1zEXruJNu6yJXT/edit?usp=sharing&ouid=116738411179185049246&rtpof=true&sd=true
[drive-r3]: https://docs.google.com/spreadsheets/d/1-Uj4LjqV94nfVEbS-HsrP-V2eb9ZuVZF/edit?gid=1777673713#gid=1777673713
