# TEST SUMMARY — MODULE AUTH & PROFILE (VOTENOW)

- **Module:** `Auth & Profile`
- **Phạm vi SRS / BR:** `FR-AUTH-01..05, BR-03..04, NFR-SEC`
- **Người phụ trách (Tester):** `Nguyễn Thuận`
- **Mã Jira Test Task:** `VN-29`
- **Link file Test Case & Ảnh minh chứng đầy đủ (Google Drive):** https://docs.google.com/spreadsheets/d/1nA_x4sfvxOrVYX3-kk-C-HFetaPzCR-1/edit?gid=794282961#gid=794282961

## 1. Tổng hợp kết quả theo từng Round (Regression)

| Round / Version | Ngày chạy | Tổng TC | Đã chạy (Executed) | PASS | Retest PASS | FAIL | BLOCKED | Tỉ lệ Pass (%) | Danh sách Bug ID | Link Google Drive |
|---|---|---:|---:|---:|---:|---:|---:|---:|---|---|
| `Round 2 (v1.1)` | 2026-12-24 | 19 | 19/19 | 19 | 0 | 0 | 0 | 100% |  `VN-36` | [Xem file & ảnh](https://docs.google.com/spreadsheets/d/1nA_x4sfvxOrVYX3-kk-C-HFetaPzCR-1/edit?gid=794282961#gid=794282961) |

## 2. Ghi chú & Lỗi nổi bật (nếu có)
- Toàn bộ 19/19 Test Case thuộc module Auth & Profile (`TC-AUTH-001` – `TC-AUTH-019`) đều đạt `PASS` trên môi trường Local (React `http://localhost:5173`, Java BE `http://localhost:8080`, Mailpit `http://localhost:8025` & Postman), không phát sinh Bug ở module Auth.
- *Ghi chú chéo:* Khi chuẩn bị dữ liệu `TC-AUTH-012`, giao diện `/admin` (tab Users) báo `"An unexpected error occurred"`, đã thực hiện đình chỉ tài khoản qua API `POST /api/v1/admin/users/{id}/status` trên Postman để hoàn tất kiểm thử `FR-AUTH-05` (đã ghi nhận để module Admin kiểm tra).
- `VN-36` (phát sinh từ `TC-AUTH-013`): Chức năng Rate Limit đăng nhập sai 5 lần trong 15 phút hoạt động đúng (`429 LOGIN_RATE_LIMITED` theo `NFR-SEC`, test case giữ `PASS`); tuy nhiên trang `/login` hiện chưa có chức năng **Quên mật khẩu / Đặt lại mật khẩu** để người dùng hoặc Platform Admin khôi phục tài khoản khi quên mật khẩu (ghi nhận Bug mức `Low` kèm đề xuất cải tiến bổ sung luồng Forgot/Reset Password).