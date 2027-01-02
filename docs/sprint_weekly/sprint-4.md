# SPRINT 4 — API AUTOMATION (POSTMAN + NEWMAN + DATA-DRIVEN CSV) & LÀM RÕ MAIN FLOW (VOTENOW)

## 1. Thông tin chung
- **Dự án:** VoteNow (Let'sVote — React Frontend + Java Backend)
- **Nhóm:** CT TEAM (7 thành viên) | **Jira Project Key:** `VN`
- **Thời gian:** `02/01/2027` → `08/01/2027` (Kết thúc tối Thứ 6)
- **Nhánh làm việc:** `sprint-4` (tách từ `main` sau `v1.2-round3`) → **Phát hành cuối tuần:** `v1.3-round4`
- **Tài liệu liên quan:**
  - Bảng đánh giá thành viên: [`docs/evaluate/grade_mems.md`](../evaluate/grade_mems.md)
  - Báo cáo tổng kết cuối Sprint 4: `docs/report_weekly/report_sprint_4.md` *(cập nhật tối Thứ 6 — 08/01)*
  - Báo cáo Kết quả Round 4: `docs/report_weekly/TEST-REPORT-ROUND-4.md`

---

## 2. Mục tiêu Sprint 4 (API Automation & Bài tập E-Learning Tuần 4)
1. **Hạ tầng API Automation & Tối ưu CI (`VN-48` — `QT`):**
   - Bổ sung trigger `sprint-4` vào `.github/workflows/ci.yml` để CI & SonarCloud chạy tự động trên mọi PR của Sprint 4.
   - Dựng **Shared Postman Workspace**, script chạy **Newman** xuất **HTML Report** (`newman-reporter-htmlextra`), lịch chạy định kỳ hàng tuần (**Weekly Cron**) trên GitHub Actions, và 1 file **Data-Driven CSV** + `pm.test` mẫu.
   - Khắc phục 02 cảnh báo mã tĩnh từ SonarCloud Sprint 3 (`.github/workflows/ci.yml:121` và `frontend/src/api/client.ts:3`) để nâng toàn bộ 3 chỉ số SonarCloud lên **`A / A / A`**.
2. **Tự động hóa API & Data-Driven Testing bằng CSV (`VN-49` → `VN-53`):**
   - 5 thành viên mở rộng đúng **Main Flow folder** phụ trách trong `postman/` với đầy đủ `pm.test(...)` (HTTP status + JSON property assertions) và tạo file **`tests/api/data/<module>-bva.csv`** (`15–20` dòng dữ liệu biên theo BVA `4n+1`) để chạy hàng loạt trên Postman Runner / Newman.
   - Kiểm chứng các ca bảo mật ở tầng API (bypass FE `BR-08`, cô lập chéo tổ chức `403` `FR-ORG-05`, kiểm tra Audit Log `FR-ADMIN-01`).
3. **Bài tập E-Learning cá nhân — *Làm rõ lại Main flow* (Hạn nộp: Thứ 6 `08/01` 23:50):**
   - 7/7 thành viên mỗi người phụ trách **1 Main Flow** riêng, thiết kế chi tiết từng Function (`F1, F2...`) với đầy đủ **Tham số (`Par`)** và **Ràng buộc (`St`)**, xuất file PDF cá nhân đặt tên chuẩn **`[Project_code]_Student_Name.pdf`** nộp lên hệ thống E-Learning của môn học.
   - Dữ liệu `Par` và `St` dùng trực tiếp làm đầu vào thiết kế file **CSV BVA** cho Postman Runner trong Sprint 4.

---

## 3. Danh sách Task chính thức Sprint 4 (`VN-48` → `VN-54`)

| Mã Jira | Tiêu đề Task (Summary) | Epic | Assignee | Priority | Pts | Hạn (Due) | Đầu ra bắt buộc (Evidence) |
|---|---|---|---|---|---:|---|---|
| `VN-48` | `[API][CI] Thiết lập Shared Postman Workspace, Newman HTML Report, Weekly Cron & mẫu Data-Driven CSV + pm.test` *(kèm trigger `sprint-4` trong `ci.yml` & fix 2 cảnh báo SonarCloud)* | Setup & CI/CD | Quân Trần (`QT`) | High | 5 | 04/01 | PR `ci.yml` + `tests/api/run-api-tests.sh` + `sample-bva.csv` + `README.md` + ảnh Newman HTML |
| `VN-49` | `[API][SEC] Viết Postman Assertions + Data File CSV (BVA) cụm Campaign/Entry + Security bypass FE` | Campaign & Entries | Cường Trần Minh (`CM`) | High | 5 | 07/01 | PR cập nhật `postman/` + `tests/api/data/campaign-bva.csv` + ảnh Newman + comment Jira |
| `VN-50` | `[API][VOTE] Viết Postman Assertions + Data File CSV (BVA biên UTC) cụm Voting/Leaderboard & trùng lặp` | Voting, Leaderboard & Admin | Trần Gia Nguyên (`TN`) | High | 5 | 07/01 | PR cập nhật `postman/` + `tests/api/data/voting-bva.csv` + ảnh Newman + comment Jira |
| `VN-51` | `[API][AUTH] Viết Postman Test Scripts + Data File CSV (BVA password) cụm Auth/Profile + Regression Round 4` | Auth & Profile | Nguyễn Phú Thuận (`T`) | Medium | 3 | 07/01 | PR cập nhật `postman/` + `tests/api/data/auth-bva.csv` + ảnh Newman + `TC-AUTH.md` |
| `VN-52` | `[API][ORG] Viết Postman Test Scripts + Data File CSV (BVA) cụm Organization + Cross-Org 403` | Organization & Members | Trần Gia Thuận (`TT`) | Medium | 3 | 07/01 | PR cập nhật `postman/` + `tests/api/data/org-bva.csv` + ảnh Newman (case `403` chéo) |
| `VN-53` | `[API][ADMIN] Viết Postman Test Scripts + Data File CSV (BVA page/size) cụm Public/Admin & Audit Log` | Voting, Leaderboard & Admin | Công Nguyễn Huy (`CH`) | Medium | 3 | 07/01 | PR cập nhật `postman/` + `tests/api/data/admin-bva.csv` + ảnh Newman + Audit Log |
| `VN-54` | `[REPORT] Chạy Newman Full API Suite (Data-Driven CSV), tổng hợp Regression Round 4, Weekly Meeting & Weekly Report 4` | Setup & CI/CD | Trần Hữu Quyết (`TQ`) | High | 5 | 08/01 | Release `v1.3-round4` trên `main` + `report_sprint_4.md` + `TEST-REPORT-ROUND-4.md` |

> *(Ghi chú Bug tồn: Bug `VN-34` — Không thể Pause Campaign đang ACTIVE của `QT` được theo dõi xử lý song song trong đầu Sprint 4 để `CM` Retest đóng dứt điểm).*

---

## 4. Phân công 7 Main Flow (Bài nộp E-Learning cá nhân — Hạn `08/01` 23:50)

| STT | Thành viên | Main Flow đảm nhận | Phạm vi Function RQs (`F1, F2...` kèm `Par` & `St`) | Tên file PDF nộp |
|---:|---|---|---|---|
| 1 | Nguyễn Phú Thuận (`T`) | **MF1 — Auth & Profile** | `FR-AUTH-01..05` (Register, Verify, Resend, Login, Logout, Profile, Change Password) | `VoteNow_NguyenPhuThuan.pdf` |
| 2 | Trần Gia Thuận (`TT`) | **MF2 — Organization & Members** | `FR-ORG-01..05` (Create/Get/Update Org, Add/List/Update Role/Remove Member, Stats) | `VoteNow_TranGiaThuan.pdf` |
| 3 | Cường Trần Minh (`CM`) | **MF3 — Campaign Lifecycle** | `FR-CAM-01, 02, 06, 07` (Create/Update Draft, Publish, Pause, Resume, End, Archive) | `VoteNow_CuongTranMinh.pdf` |
| 4 | Quân Trần (`QT`) | **MF4 — Category & Entry Management** | `FR-CAM-03, 04, 05` (Create/Update/Delete Category, Create/Update/Publish/Hide Entry) | `VoteNow_QuanTran.pdf` |
| 5 | Trần Gia Nguyên (`TN`) | **MF5 — Voting & Leaderboard** | `FR-VOTE-01..08` (Cast Vote, List My Votes, View Public Leaderboard) | `VoteNow_TranGiaNguyen.pdf` |
| 6 | Công Nguyễn Huy (`CH`) | **MF6 — Platform Admin & Audit Logs** | `FR-ADMIN-01..03` (List Users, Suspend/Reactivate User, List Orgs/Campaigns, Audit Logs) | `VoteNow_CongNguyenHuy.pdf` |
| 7 | Trần Hữu Quyết (`TQ`) | **MF7 — Public Discovery & System** | Public Campaigns List/Detail, Search/Filter Public Entries, Entry Detail, Health Check | `VoteNow_TranHuuQuyet.pdf` |

---

## 5. Nhịp điều phối từng ngày (02/01 → 08/01)

| Thời điểm | Việc trọng tâm của team |
|---|---|
| **Thứ 7 – Chủ nhật (02–03/01)** | Start Sprint 4 trên Jira; `QT` triển khai `VN-48` (CI `sprint-4`, Newman HTML, CSV mẫu, Weekly Cron); các thành viên phác thảo bảng `Par` & `St` cho Main Flow của mình. |
| **Thứ 2 (04/01)** | **Deadline `VN-48` (`QT`)**: Merge khung Newman + CSV mẫu vào `sprint-4` để 5 bạn kéo về làm theo chuẩn chung. |
| **Thứ 3 – Thứ 4 (05–06/01)** | 5 thành viên (`CM`, `TN`, `T`, `TT`, `CH`) viết `pm.test` + tạo file CSV BVA (`15–20` dòng) và chạy thử trên Postman Runner / Newman; hoàn thiện file PDF Main Flow cá nhân. |
| **Thứ 5 (07/01)** | **Deadline `VN-49` → `VN-53`**: Mở PR vào `sprint-4` (bắt buộc đúng nhánh `sprint-4`, tiêu đề có `[VN-XX]`, đủ comment + ảnh Newman trên Jira), Buddy review chéo. |
| **Thứ 6 (08/01)** | 7/7 thành viên nộp file PDF Main Flow lên E-Learning trước `23:50`; Họp Weekly Review & Mini-Vấn Đáp về `pm.test` / CSV / HTTP codes; chốt `VN-54`, merge `sprint-4` → `main` và gắn tag **`v1.3-round4`**. |
