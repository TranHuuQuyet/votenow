# SPRINT 3 — KIỂM THỬ TĨNH (FTR + SONARCLOUD), WHITE-BOX (CFG/`V(G)` + JUNIT 5 + JACOCO) & FIX BUG ĐỢT 1 (VOTENOW)

## 1. Thông tin chung
- **Dự án:** VoteNow (Let'sVote — React Frontend + Java Backend)
- **Nhóm:** CT TEAM (7 thành viên) | **Jira Project Key:** `VN`
- **Thời gian:** `26/12/2026` → `01/01/2027` (Kết thúc tối Thứ 6)
- **Nhánh làm việc:** `sprint-3` (tách từ `main` sau `v1.1-round2`) → **Phát hành cuối tuần:** `v1.2-round3`
- **Tài liệu liên quan:**
  - Hướng dẫn White-box: [`docs/WHITEBOX-TESTING-GUIDE.md`](../WHITEBOX-TESTING-GUIDE.md)
  - Báo cáo Kiểm thử Tĩnh: [`docs/STATIC-TESTING-REPORT.md`](../STATIC-TESTING-REPORT.md)
  - Báo cáo Kết quả Round 3: [`docs/report_weekly/TEST-REPORT-ROUND-3.md`](../report_weekly/TEST-REPORT-ROUND-3.md)
  - Báo cáo tổng kết cuối Sprint 3: [`docs/report_weekly/report_sprint_3.md`](../report_weekly/report_sprint_3.md)
  - Bảng đánh giá thành viên: [`docs/evaluate/grade_mems.md`](../evaluate/grade_mems.md)

---

## 2. Mục tiêu Sprint 3 (Chương 3 & Chương 4)
1. **Kiểm thử Tĩnh (Chương 3):**
   - Tích hợp **SonarCloud (SonarQube)** vào GitHub Actions CI để phân tích mã tĩnh tự động cho cả Java Backend và React Frontend (`VN-40`).
   - Chuẩn hóa `docs/TEST-PLAN.md` theo chuẩn **IEEE 829** và lập biên bản **FTR Checklist** tại `docs/STATIC-TESTING-REPORT.md` (`VN-46`).
2. **Kiểm thử Hộp trắng (Chương 4 — White-box Unit Test):**
   - Mỗi thành viên phụ trách 1 lớp Service/Utility cốt lõi → vẽ sơ đồ **CFG (Mermaid)**, tính độ phức tạp Cyclomatic **`V(G) = P + 1 = E - N + 2`**, viết **JUnit 5 + Mockito**, đo độ phủ bằng **JaCoCo** (mục tiêu `Line >= 80%`, `Branch >= 70%`) và thống kê bảng **`UNIT TEST REPORT (N / A / B)`** tại `tests/whitebox/WB-<MODULE>.md`.
3. **Fix Bug Đợt 1 & Regression Round 3:**
   - Sửa dứt điểm các lỗi ưu tiên từ Round 2 (`VN-33`, `VN-35`, `VN-37`, `VN-39`), giao đúng Reporter **Retest** (mở khóa 12 ca `BLOCKED` của module Admin) và cập nhật kết quả `Round 3` trong `tests/blackbox/TC-*.md` + Google Drive `Round_03/`.

---

## 3. Danh sách Task chính thức Sprint 3 (`VN-35`, `VN-39`, `VN-40` → `VN-47`)

| Mã Jira | Tiêu đề Task (Summary) | Epic | Assignee | Hạn (Due) | Đầu ra bắt buộc (Evidence) |
|---|---|---|---|---|---|
| `VN-35` | `[BUG][ORG] Backend crash khi khởi động với app.seed.enabled=true khi trùng tên org` | Organization & Members | Trần Gia Nguyên (`TN`) | 28/12 | PR fix vào `sprint-3` + `TT` Retest PASS & đóng Bug |
| `VN-39` | `[BUG][VOTE] Backend vẫn accept tham số sort không hợp lệ ở Leaderboard` | Voting, Leaderboard & Admin | Cường Trần Minh (`CM`) | 28/12 | PR fix vào `sprint-3` + `TN` Retest PASS |
| `VN-40` | `[WB][STATIC][CI] Cấu hình JUnit 5 + Mockito + JaCoCo + SonarCloud trên GitHub Actions CI` | Setup & CI/CD | Quân Trần (`QT`) | 28/12 | PR `ci.yml` + `sonar-project.properties` xanh CI & SonarCloud |
| `VN-41` | `[WB][CAM] Viết White-box Unit Test cho CampaignLifecycleService` | Campaign & Entries | Cường Trần Minh (`CM`) | 30/12 | PR `*Test.java` + báo cáo CFG/`V(G)` + ảnh JaCoCo trên Jira |
| `VN-42` | `[WB][VOTE] Viết White-box Unit Test cho VotingService + Retest VN-39` | Voting, Leaderboard & Admin | Trần Gia Nguyên (`TN`) | 30/12 | PR `VotingServiceTest.java` + `WB-VOTING.md` + Retest `VN-39` |
| `VN-43` | `[WB][AUTH] Viết White-box Unit Test cho AuthService` | Auth & Profile | Nguyễn Phú Thuận (`T`) | 30/12 | PR `AuthServiceTest.java` + `WB-AUTH.md` + ảnh JaCoCo |
| `VN-44` | `[WB][ORG] Viết White-box Unit Test cho OrganizationService + Retest VN-33, VN-35` | Organization & Members | Trần Gia Thuận (`TT`) | 30/12 | PR `OrganizationServiceTest.java` + `WB-ORGANIZATION.md` + Retest |
| `VN-45` | `[WB][ADMIN] Viết White-box Unit Test cho AdminService + Retest VN-33, VN-37` | Voting, Leaderboard & Admin | Công Nguyễn Huy (`CH`) | 30/12 | PR `AdminServiceTest.java` + `WB-ADMIN.md` + Retest 12 ca Admin |
| `VN-47` | `[WB][COMMON] Vẽ CFG/V(G) & viết White-box Unit Test cho ValidationUtils` | Setup & CI/CD | Trần Hữu Quyết (`TQ`) | 30/12 | PR `ValidationUtilsTest.java` + `WB-COMMON-VALIDATION.md` |
| `VN-46` | `[STATIC][REPORT] Chuẩn hóa TEST-PLAN (IEEE 829), lập STATIC-TESTING-REPORT & Báo cáo Tuần 3` | Setup & CI/CD | Trần Hữu Quyết (`TQ`) | 01/01 | PR tài liệu + Release `v1.2-round3` trên `main` + Complete Sprint 3 |

---

## 4. Nhịp điều phối từng ngày (26/12 → 01/01)

| Thời điểm | Việc trọng tâm của team |
|---|---|
| **Thứ 7 – Chủ nhật (26–27/12)** | Đóng gói `v1.1-round2`, tạo nhánh `sprint-3`, `TQ` sửa `VN-37`, `QT` sửa `VN-33`. |
| **Thứ 2 (28/12)** | `QT` hoàn tất `VN-40` (CI + JaCoCo + SonarCloud); `CM` fix `VN-39`, `TN` fix `VN-35`. |
| **Thứ 3 – Thứ 4 (29–30/12)** | 6 thành viên triển khai White-box Unit Test (`VN-41..45`, `VN-47`), vẽ CFG/`V(G)`, chạy JaCoCo & Retest các Bug đã fix. |
| **Thứ 5 (31/12)** | QA Gate review toàn bộ PR White-box vào `sprint-3`, chạy tổng hợp Maven + JaCoCo toàn hệ thống. |
| **Thứ 6 (01/01)** | Họp Weekly Review & Mini-Vấn Đáp 7/7, hoàn tất `VN-46`, merge `sprint-3` → `main` và gắn tag **`v1.2-round3`**. |
