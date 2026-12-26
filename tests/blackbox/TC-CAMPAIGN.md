# TEST SUMMARY — MODULE CAMPAIGN (VOTENOW)

- **Module:** Campaign
- **Phạm vi SRS / BR:** FR-CAM-01–07; BR-05, BR-10, BR-13, BR-14
- **Người phụ trách (Tester):** Cường
- **Mã Jira Test Task:** `VN-27`
- **Link file Test Case & Ảnh minh chứng đầy đủ (Google Drive):** https://docs.google.com/spreadsheets/d/1kgW6lMQDUZO-wY_jmh1_u-F7ANDylzj7/edit?usp=sharing&ouid=111947171062981086859&rtpof=true&sd=true

## 1. Tổng hợp kết quả theo từng Round (Regression)

| Round | Ngày chạy | Đã chạy | PASS | Retest PASS | FAIL | BLOCKED | Tỉ lệ Pass | Bug ID | Google Drive |
|---|---|---:|---:|---:|---:|---:|---:|---|---|
| `Round 2 (build v1.0-round1)` | 2026-12-23 đến 2026-12-24 | 23/25 | 22 | 0 | 1 | 2 | 95.7% | `B_TC-CAM-012` | [Xem file & ảnh](https://docs.google.com/spreadsheets/d/1kgW6lMQDUZO-wY_jmh1_u-F7ANDylzj7/edit?usp=sharing&ouid=111947171062981086859&rtpof=true&sd=true) |

## 2. Ghi chú & Lỗi nổi bật (nếu có)

- `B_TC-CAM-012` (TC-CAM-012): Postman trả `409 INVALID_TRANSITION` khi Pause Campaign ACTIVE; trạng thái không chuyển sang PAUSED.
- TC-CAM-024 và TC-CAM-025 được tính BLOCKED do ghi chú trong bảng cho biết còn bước chưa xác nhận: Category trùng sau chuẩn hóa; bảo toàn Vote sau Unpublish và liên kết Category sai Campaign qua API.
- Bảng Test Case ghi BuildVersion là `v1.0-round1`; tên Round được giữ là Round 2 nhưng không đổi build thành v1.1 để tránh sai lệch dữ liệu.
