# TEST SUMMARY — MODULE ORGANIZATION & MEMBERS (VOTENOW)

- **Module:** `Organization & Members`
- **Phạm vi SRS / BR:** `FR-ORG-01 -> FR-ORG-05`, `BR-08`, `BR-11`
- **Người phụ trách (Tester):** `Trần Gia Thuận`
- **Mã Jira Test Task:** `VN-30`
- **Link file Test Case & Ảnh minh chứng đầy đủ (Google Drive):** https://docs.google.com/spreadsheets/d/1nNZ69hRZif37sGmFZLlvla_tGXrtOKgh/edit?usp=sharing&ouid=108700111094822726317&rtpof=true&sd=true

## 1. Tổng hợp kết quả theo từng Round (Regression)

| Round / Version | Ngày chạy | Tổng TC | Đã chạy (Executed) | PASS | Retest PASS | FAIL | BLOCKED | Tỉ lệ Pass (%) | Danh sách Bug ID | Link Google Drive |
|---|---|---:|---:|---:|---:|---:|---:|---:|---|---|
| `Round 2` | 2026-12-22 -> 2026-12-24 | 18 | 18/18 | 17 | 0 | 1 | 0 | 94.4% | `VN-33`, `VN-35` | [Xem file & ảnh](https://docs.google.com/spreadsheets/d/1nNZ69hRZif37sGmFZLlvla_tGXrtOKgh/edit?usp=sharing&ouid=108700111094822726317&rtpof=true&sd=true) |

## 2. Ghi chú & Lỗi nổi bật (nếu có)
- `VN-33` (từ `TC-ORG-013`): Trang Admin Audit Logs trả lỗi HTTP `500` (`INTERNAL_ERROR` - "An unexpected error occurred") khi lọc `action=MEMBER_ROLE_CHANGE` (cả React FE và API `GET /api/v1/admin/audit-logs?action=MEMBER_ROLE_CHANGE`).
- `VN-35` (phát sinh từ `TC-ORG-006`): Cho phép tạo tổ chức trùng tên `"CT Tech Club"` (`201 Created` theo `FR-ORG-01`, test case giữ `PASS`); tuy nhiên khi restart Backend với `app.seed.enabled=true` thì `DemoDataSeeder` bị crash do `findByNameIgnoreCase("CT Tech Club")` trả về > 1 bản ghi (đã chạy phần test còn lại với `--app.seed.enabled=false`).

