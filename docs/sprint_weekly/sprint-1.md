# SPRINT 1 — KHỞI ĐỘNG & DỰNG NỀN MÓNG (LET'SVOTE)

## 1. Thông tin chung
- **Dự án:** VoteNow
- **Nhóm:** CT TEAM (7 thành viên) | **Jira Project Key:** `VN`
- **Thời gian:** `13/12/2026` → `18/12/2026` (Kết thúc tối Thứ 6)
- **Nhánh làm việc:** `sprint-1` → **Mục tiêu phát hành cuối tuần:** Merge vào `main` (`v1.0-round1`)
- **Tài liệu liên quan:**
  - Bảng đánh giá thành viên: [`docs/evaluate/grade_mems.md`](../evaluate/grade_mems.md)
  - Báo cáo tổng kết cuối Sprint 1: `docs/report_weekly/WEEKLY-REPORT-SPRINT-1.md` *(cập nhật tối Thứ 6 — 18/12)*

---

## 2. Mục tiêu Sprint 1 (Sprint Goal)
1. **Hoàn thiện hạ tầng quản trị quy trình:** Bảng Jira Scrum + Dashboard Monitor, liên kết tự động Jira ↔ GitHub, bảo vệ nhánh `main`, Pull Request Template và thống nhất lịch làm việc cho 7/7 thành viên.
2. **Hợp nhất mã nguồn & chạy được trên 7/7 máy cá nhân:** Đưa toàn bộ React FE (`frontend/`) và Java BE (`backend/`) về chung repo `votenow`, kèm dữ liệu mẫu (seed data) và `README.md` chạy local.
3. **Nâng cấp tài liệu yêu cầu lên SRS chuẩn IEEE 830 (`docs/SRS.md`):** Bổ sung đủ Sơ đồ Use Case, Sơ đồ trạng thái Campaign, Luồng chính/phụ, Validation Rules, 14 Business Rules và 4 nhóm NFR (Performance, Security, Usability, Compatibility).
4. **Chuẩn hóa bộ API Postman (`postman/`):** Import & export đầy đủ API endpoints của Java BE kèm file Environment dùng chung cho cả nhóm.
5. **Làm quen quy trình Git – Jira – Test Case:** 100% thành viên thực hành tách nhánh từ `sprint-1`, commit gắn mã `VN-XX`, mở PR, nộp minh chứng chạy local và viết thử 5–10 Test Case mẫu cho module phụ trách.

---

## 3. Danh sách Task & Phân công Sprint 1 (`VN-11` → `VN-21`)

| Mã Jira | Tiêu đề Task (Summary) | Epic | Người phụ trách (Assignee) | Hạn hoàn thành | Đầu ra bắt buộc (Evidence) | Trạng thái |
|---|---|---|---|---|---|---|
| `VN-11` | Liên kết Jira ↔ GitHub | Setup & CI/CD | Trần Hữu Quyết (`TQ`) | 13/12 | Commit & nhánh tự động đồng bộ vào mục `Development` trên Jira | `Done` |
| `VN-12` | Thiết lập PR Template & Quy chuẩn làm việc nhóm | Setup & CI/CD | Trần Hữu Quyết (`TQ`) | 14/12 | File `.github/PULL_REQUEST_TEMPLATE.md` trên `sprint-1` | `In Progress` |
| `VN-13` | Mời đủ 7 thành viên vào GitHub/Jira, khóa nhánh `main` & họp Kick-off | Setup & CI/CD | Trần Hữu Quyết (`TQ`) | 14/12 | Đủ 7/7 thành viên trên Jira & GitHub, ảnh chụp & chốt lịch họp | `In Progress` |
| `VN-14` | `[SETUP][MONO]` Ghép code React (`frontend/`) + Java (`backend/`) vào repo & viết `README.md` chạy local | Setup & CI/CD | Quân Trần (`QT`) | 15/12 | PR vào `sprint-1` có `frontend/`, `backend/`, seed data, `README.md` + ảnh chạy local | `To Do` |
| `VN-15` | `[DOCS][SRS]` Nâng cấp SRS (Phần 1): Tổng quan, Mô tả tổng thể, Sơ đồ Use Case & luồng Auth/Org/Admin | SRS & Documentation | Cường Trần Minh (`CM`) | 16/12 | PR cập nhật `docs/SRS.md` + ảnh chụp tự chạy local FE/BE (chậm nhất 17/12) | `In Progress` |
| `VN-16` | `[DOCS][SRS]` Nâng cấp SRS (Phần 2): Luồng Campaign/Voting, Sơ đồ trạng thái, 14 BRs & NFR (4 nhóm) | SRS & Documentation | Gia Nguyên (`GN`) | 16/12 | PR cập nhật `docs/SRS.md` + ảnh chụp tự chạy local FE/BE (chậm nhất 17/12) | `To Do` |
| `VN-17` | `[API][POSTMAN]` Tổng hợp & export Postman Collection đầy đủ API endpoints của Java BE | Setup & CI/CD | Quân Trần (`QT`) | 17/12 | PR đưa file Collection + Environment `.json` vào `postman/` + ảnh test API chạy thành công | `To Do` |
| `VN-18` | `[TEST][AUTH]` Cài chạy local FE/BE thành công & viết thử 5–10 Test Case mẫu luồng Auth | Auth & Profile | Trần Gia Thuận (`T`) | 17/12 | Ảnh chạy local FE/BE + PR file Test Case mẫu `tests/sprint-1/TC-AUTH-draft.md` | `To Do` |
| `VN-19` | `[TEST][ORG]` Cài chạy local FE/BE thành công & viết thử 5–10 Test Case mẫu luồng Organization | Organization & Members | thuan135206 (`TT`) | 17/12 | Ảnh chạy local FE/BE + PR file Test Case mẫu `tests/sprint-1/TC-ORG-draft.md` | `To Do` |
| `VN-20` | `[TEST][ADMIN]` Cài chạy local FE/BE thành công & viết thử 5–10 Test Case mẫu luồng Public/Admin | Voting, Leaderboard & Admin | Công Nguyễn Huy (`CH`) | 17/12 | Ảnh chạy local FE/BE + PR file Test Case mẫu `tests/sprint-1/TC-ADMIN-draft.md` | `To Do` |
| `VN-21` | `[REPORT]` Họp Weekly tối Thứ 6, mini-vấn đáp 7/7, merge `sprint-1` → `main` & nộp Weekly Report 1 | Setup & CI/CD | Trần Hữu Quyết (`TQ`) | 18/12 | Ảnh tự chạy local + PR merge `main` (`v1.0-round1`) + `WEEKLY-REPORT-SPRINT-1.md` | `To Do` |

> **Lưu ý phụ thuộc quan trọng:** `VN-14` (ghép code FE/BE + `README.md`) là nút mở khóa để cả 6 thành viên còn lại cài chạy local; ưu tiên hoàn thành sớm nhất ngày **15/12** và Leader (`TQ`) sẽ pull chạy kiểm thử `README.md` trước khi thông báo cả nhóm cài đặt.

---

## 4. Quy ước làm việc bắt buộc trong Sprint 1 (Áp dụng 7/7 thành viên)

1. **Tách nhánh đúng chuẩn:** Luôn cập nhật nhánh `sprint-1` rồi mới tách nhánh con cá nhân (tuyệt đối **không** tách từ `main`):
   ```bash
   git checkout sprint-1
   git pull origin sprint-1
   git checkout -b sprint-1/VN-XX-mo-ta-ngan
   ```
2. **Commit bắt buộc gắn mã Task Jira (KHÔNG dùng mã Epic):**
   ```bash
   git commit -m "[VN-XX] <type>: <mô tả cụ thể đã làm gì>"
   ```
   *(Các `<type>`: `feat`, `fix`, `test`, `docs`, `chore`, `ci`)*
3. **Mở Pull Request đúng nhánh đích:** Mở PR từ nhánh cá nhân vào **`sprint-1`**, điền đầy đủ mẫu PR tự động hiện ra trên GitHub và gắn Reviewer kiểm tra chéo.
4. **Cập nhật Jira đúng quy trình:**
   - Bắt đầu làm kéo sang `In Progress`; làm xong + đã mở PR + đã đính kèm ảnh/bằng chứng thì kéo sang **`In Review`**.
   - **Không tự kéo sang `Done`** — chỉ Leader kéo sau khi đã kiểm tra đầu ra và hoàn tất hỏi nhanh cuối tuần.
5. **Lịch cố định Sprint 1:**
   - **Daily Standup (15 phút — Thứ 2 đến Thứ 6):** Nhắn 3 dòng vào group chat trước `21:00` *(Hôm qua làm gì / Hôm nay làm gì / Vướng mắc gì)*.
   - **Chốt PR & Review chéo:** Chậm nhất `18:00` Thứ 6 (`18/12`).
   - **Weekly Meeting & Mini-Vấn Đáp:** `20:00` Thứ 6 (`18/12`).

---

## 5. Nhật ký theo dõi Daily & Vướng mắc (Blocker Log)

| Ngày | Tình hình Daily (Đủ / Thiếu) | Vướng mắc phát sinh (Blocker) | Hướng xử lý & Người hỗ trợ |
|---|---|---|---|
| Thứ 2 (`14/12`) | | | |
| Thứ 3 (`15/12`) | | | |
| Thứ 4 (`16/12`) | | | |
| Thứ 5 (`17/12`) | | | |
| Thứ 6 (`18/12`) | | | |

---

## 6. Checklist Đóng gói Sprint 1 (Tối Thứ 6 — 18/12)
- [ ] Đủ **7/7 thành viên** nộp ảnh chụp màn hình chạy thành công React FE + Java BE trên máy cá nhân.
- [X] 100% Task trong Sprint 1 có đủ Description, Start/Due Date, Commit gắn mã `VN-XX` và Evidence trên Jira.
- [ ] Đã hoàn thành **Mini-Vấn Đáp 7/7 thành viên** trong buổi Weekly Meeting tối Thứ 6.
- [ ] Đã cập nhật điểm & ghi chú vào [`docs/evaluate/grade_mems.md`](../evaluate/grade_mems.md).
- [ ] Merge PR từ `sprint-1` vào `main` thành công và tạo Release Tag **`v1.0-round1`**.
- [ ] Lưu báo cáo tổng kết tại `docs/report_weekly/WEEKLY-REPORT-SPRINT-1.md` và bấm **Complete Sprint 1** trên Jira.
