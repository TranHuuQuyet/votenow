# BÁO CÁO KẾT QUẢ KIỂM THỬ ROUND 3 (`v1.2-round3`) — VOTENOW

| Thông tin | Nội dung |
|---|---|
| **Dự án** | VoteNow — Hệ thống bình chọn trực tuyến |
| **Nhóm thực hiện** | CT TEAM (7 thành viên) |
| **Phiên bản kiểm thử** | `v1.2-round3` (nhánh `sprint-3` → `main`) |
| **Thời gian thực thi** | 26/12/2026 – 01/01/2027 (Sprint 3) |
| **Người tổng hợp** | Trần Hữu Quyết (`TQ` — Leader / QA Gate) |
| **Lệnh xác minh tổng hợp** | `mvn -f backend/pom.xml -B clean test jacoco:report` (`150/150 PASS`, `BUILD SUCCESS`) |

---

## 1. Tóm tắt Kết quả Kiểm thử Hộp trắng (White-box Unit Test & JaCoCo)

Trong Sprint 3, nhóm đã thiết lập hoàn chỉnh khung **JUnit 5 + Mockito + JaCoCo + SonarCloud** (`VN-40`) và triển khai kiểm thử hộp trắng trên **6/6 lớp Service/Utility cốt lõi** của Backend.

### 1.1. Bảng tổng hợp Độ phủ JaCoCo & Phân loại `N / A / B` (6/6 Module)

| STT | Lớp kiểm thử (`Service / Util`) | Jira | Người thực hiện | Hàm vẽ CFG & `V(G)` | Số `@Test` | `N` | `A` | `B` | Line Cov (%) | Branch Cov (%) | Đánh giá (`≥80% / ≥70%`) |
|---:|---|---|---|---|---:|---:|---:|---:|---:|---:|---|
| 1 | `ValidationUtils` | `VN-47` | Trần Hữu Quyết (`TQ`) | `validatePassword` (`V(G)=5`) | **45** | 14 | 14 | 17 | **100.0%** (`72/72`) | **98.6%** (`71/72`) | Vượt chuẩn |
| 2 | `CampaignLifecycleService` | `VN-41` | Cường Trần Minh (`CM`) | `executeLifecycleCommand` (`V(G)=24`; `publish=5`, `resume=4`) | **29** | 4* | 4* | 2* | **65.1%** (`108/166`) *(hàm chính `100%`)* | **67.6%** (`50/74`) *(hàm chính `100%`)* | Đạt hàm trọng tâm |
| 3 | `AuthService` | `VN-43` | Nguyễn Phú Thuận (`T`) | `login` (`V(G)=6`) | **21** | 9 | 10 | 2 | **96.6%** (`173/179`) | **82.3%** (`51/62`) | Vượt chuẩn |
| 4 | `VotingService` | `VN-42` | Trần Gia Nguyên (`TN`) | `castVote` (`V(G)=19`) | **20** | 2 | 14 | 4 | **86.5%** (`45/52`) | **100.0%** (`26/26`) | Vượt chuẩn |
| 5 | `AdminService` | `VN-45` | Công Nguyễn Huy (`CH`) | `updateUserStatus` (`V(G)=13`) | **20** | 10 | 5 | 5 | **91.2%** (`114/125`) | **72.4%** (`55/76`) | Đạt chuẩn |
| 6 | `OrganizationService` | `VN-44` | Trần Gia Thuận (`TT`) | `addMember` (`V(G)=8`) | **15** | 7 | 7 | 1 | **85.3%** (`145/170`) | **70.0%** (`35/50`) | Đạt chuẩn |
| — | **TỔNG 6 LỚP CỐT LÕI** | **6 Task** | **6 thành viên** | **6 sơ đồ CFG Mermaid** | **150 PASS** | **46*** | **54*** | **31*** | **86.0%** (`657/764`) | **80.0%** (`288/360`) | **ĐẠT VƯỢT CHUẨN** |

*\*Ghi chú:*
- *Trên `CampaignLifecycleService`, 10 ca trọng tâm (`publish` & `resume`) được phân loại rõ `4 N / 4 A / 2 B`, cộng thêm 19 ca phụ trợ vòng đời khác đạt tổng `29/29 PASS` (hàm `executeLifecycleCommand` đạt `100%` Line & `100%` Branch).*
- *Độ phủ toàn bộ Backend (bao gồm cả 102 lớp DTO, Entity, Controller, Config, Seeder): Instruction `43.9%` (`4,273/9,742`), Line `45.6%` (`965/2,116`), Branch `47.2%` (`299/634`), Class `60.8%` (`62/102`).*

---

## 2. So sánh Kiểm thử Hộp đen (Black-box Regression): Round 2 vs Round 3

Trong Sprint 3, nhóm đã sửa xong **04 lỗi trọng tâm** từ Round 2 (`VN-33`, `VN-35`, `VN-37`, `VN-39`) và thực hiện **Retest + Regression Round 3** trên các module có lỗi:

| Module | Round 2 (`v1.1-round2`) | Round 3 (`v1.2-round3`) | Biến động | Trạng thái Bug |
|---|---|---|---|---|
| **Auth & Profile (`T`)** | `19/19` (19 PASS, 0 FAIL, 0 BLOCKED — **100.0%**) | `19/19` (Không phát sinh lỗi mới — **100.0%**) | Giữ vững `100%` | `VN-36` đưa về Backlog (`New Feature`) |
| **Organization (`TT`)** | `18/18` (17 PASS, 1 FAIL, 0 BLOCKED — **94.4%**) | `18/18` (16 PASS, **2 Retest PASS**, 0 FAIL — **100.0%**) | **+5.6%** | `VN-33`, `VN-35` **Retest PASS (`Done`)** |
| **Voting & Leaderboard (`TN`)** | `20/20` (19 PASS, 1 FAIL, 0 BLOCKED — **95.0%**) | `20/20` (19 PASS, **1 Retest PASS**, 0 FAIL — **100.0%**) | **+5.0%** | `VN-39` **Retest PASS** |
| **Campaign & Entries (`CM`)** | `23/25` (22 PASS, 1 FAIL, 2 BLOCKED — **88.0%**) | Chưa mở lại `VN-34` *(đang chờ dev fix ở Backlog)* | Chờ `VN-34` | `VN-34` đang `In Progress` (`QT`) |
| **Public & Admin (`CH`)** | `4/20` (4 PASS, 0 FAIL, **16 BLOCKED** — **20.0%**) | `19/20` (7 PASS, **12 Retest PASS**, 0 FAIL, 1 BLOCKED — **95.0%**) | **+75.0%** | `VN-33`, `VN-37` **Retest PASS** |
| **TỔNG CỘNG (5 MODULE)** | **`84/102` Executed · `81` PASS · `3` FAIL · `18` BLOCKED (`79.4%`)** | **`99/102` Executed · `98` PASS/Retest PASS · `1` FAIL (`VN-34`) · `3` BLOCKED (`96.1%`)** | **+16.7% tỉ lệ Pass** | **4/5 Bug thật đã fix & Retest PASS** |

---

## 3. Bảng Trạng thái Lỗi (Defect Summary — Round 3)

| Bug ID | Mức độ | Mô tả ngắn | Người sửa | Người Retest | PR Fix | Trạng thái Round 3 |
|---|---|---|---|---|---|---|
| **`VN-33`** | High | HTTP 500 tại `GET /api/v1/admin/audit-logs` | `QT` | `TT`, `CH` | Merged | **Retest PASS (`Done`)** — mở khóa 12 ca Admin & 1 ca Org |
| **`VN-37`** | Medium | Tab Admin Users lỗi khi từ khóa tìm kiếm trống | `TQ` | `TQ`, `CH` | `#28` | **Retest PASS (`Done`)** |
| **`VN-35`** | High | `DemoDataSeeder` crash khi trùng tên tổ chức | `TN` | `TT` | `#35` | **Retest PASS (`Done`)** |
| **`VN-39`** | High | API Leaderboard chưa chặn tham số `sort` không hợp lệ | `CM` | `TN` | `#31` | **Retest PASS** *(chờ chuyển `Done` trên Jira)* |
| **`VN-34`** | High | Không thể Pause Campaign đang `ACTIVE` (`409`) | `QT` | `CM` | — | **Đang xử lý (`In Progress` — Backlog/Sprint 4)** |
| **`VN-36`** | Low | Đề xuất tính năng Quên / Đặt lại mật khẩu | — | — | — | **Backlog (`New Feature` — ngoài SRS MVP)** |

---

## 4. Kết luận Nghiệm thu Round 3 (`v1.2-round3`)

- **Kiểm thử Tĩnh:** `0` Bugs, `0` Security Hotspots, `0` lỗi TypeScript, `0.0%` mã trùng lặp (chi tiết xem `docs/STATIC-TESTING-REPORT.md`).
- **Kiểm thử Hộp trắng:** `150/150` Unit Test `PASS` (`0` Failures, `0` Errors), tổng độ phủ 6 lớp cốt lõi đạt **`86.0%` Line** và **`80.0%` Branch** (đạt vượt mục tiêu `docs/TEST-PLAN.md`).
- **Kiểm thử Hộp đen Regression:** Giải tỏa `15/18` ca bị chặn từ Round 2, nâng tỉ lệ Pass tổng hệ thống từ **`79.4%` → `96.1%`**.
- **Kết luận:** Nhánh `sprint-3` **ĐẠT tiêu chí Exit Criteria Round 3**, đủ điều kiện gộp vào `main` và gắn tag **`v1.2-round3`**.
