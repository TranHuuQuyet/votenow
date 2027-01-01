# KẾ HOẠCH KIỂM THỬ (TEST PLAN) — VOTENOW

| Thông tin          | Nội dung                |
| ------------------ | ----------------------- |
| Tên dự án          | VoteNow                 |
| Mã tài liệu        | TEST-PLAN-VOTENOW       |
| Nhóm thực hiện     | CT TEAM                 |
| Thời gian          | 13/12/2026 – 29/01/2027 |
| Số vòng kiểm thử   | 7 Round                 |


## 1. Phạm vi kiểm thử (Test Scope)

### 1.1. Mục tiêu kiểm thử

Đánh giá mức độ đáp ứng yêu cầu chức năng và phi chức năng của VoteNow, phát hiện lỗi trước khi nghiệm thu và đảm bảo tính chính xác, bảo mật, toàn vẹn của dữ liệu bình chọn.

Hoạt động kiểm thử tập trung vào các nghiệp vụ quan trọng gồm xác thực tài khoản, phân quyền, vòng đời chiến dịch, chống bình chọn trùng và tính chính xác của bảng xếp hạng.

### 1.2. Trong phạm vi kiểm thử (In Scope)

| Module                 | Nội dung kiểm thử                                                                                  | Yêu cầu liên quan     |
| ---------------------- | -------------------------------------------------------------------------------------------------- | --------------------- |
| Auth & Profile         | Đăng ký, xác minh email, gửi lại liên kết, đăng nhập, rate limit, đăng xuất, hồ sơ và đổi mật khẩu | FR-AUTH-01–05         |
| Organization & Members | Tạo tổ chức, quản lý thành viên, phân quyền, bảo vệ Owner cuối cùng                                | FR-ORG-01–05          |
| Campaign               | Tạo, chỉnh sửa, công bố, tạm dừng, tiếp tục, kết thúc và lưu trữ                                   | FR-CAM-01, 02, 06, 07 |
| Category & Entry       | Quản lý danh mục, bài dự thi, công bố và ẩn bài                                                    | FR-CAM-03–05          |
| Voting                 | Điều kiện bình chọn, giới hạn bình chọn, tính bất biến và xử lý đồng thời                          | FR-VOTE-01–06, 08     |
| Leaderboard            | Tổng hợp kết quả, đồng hạng, phân trang và quyền xem                                               | FR-VOTE-07            |
| Platform Admin         | Quản lý tài khoản, tra cứu tài nguyên và nhật ký                                                   | FR-ADMIN-01–03        |
| Non-functional         | Hiệu năng, bảo mật, tính dễ sử dụng và tương thích                                                 | SRS 4.3               |

Toàn bộ 14 quy tắc nghiệp vụ từ BR-01 đến BR-14 được sử dụng làm cơ sở xác định kết quả mong đợi.

### 1.3. Ngoài phạm vi kiểm thử (Out of Scope)

- Thanh toán và quản lý gói dịch vụ.
- Ứng dụng di động native.
- Xác minh danh tính nâng cao eKYC.
- WebSocket, Microservices, Redis và event streaming.
- Chức năng gửi lời mời tham gia tổ chức qua email.

Đối với bình chọn ẩn danh, sửa, hủy hoặc chuyển nhượng phiếu, chỉ kiểm tra hệ thống ngăn chặn các thao tác này.

### 1.4. Môi trường kiểm thử

| Thành phần        | Công nghệ/Địa chỉ                             |
| ----------------- | --------------------------------------------- |
| Frontend          | React, TypeScript — `localhost:5173`          |
| Backend           | Java 21, Spring Boot — `localhost:8080`       |
| Database          | PostgreSQL 16 — `localhost:5432`              |
| Email             | Mailpit — `localhost:8025`                    |
| Quản lý lỗi       | Jira                                          |
| Quản lý mã nguồn  | GitHub                                        |

**Điều kiện sẵn sàng kiểm thử**

- Frontend và Backend khởi động thành công.
- PostgreSQL và Mailpit hoạt động bình thường.
- `GET /api/health` trả về HTTP `200` và trạng thái `UP`.
- Tài khoản và dữ liệu mẫu phù hợp với test case.
- Phiên bản mã nguồn được ghi nhận trước khi thực thi.


### 1.5. Tài khoản và vai trò kiểm thử

|Vai trò|Tài khoản|Mục đích|
|---|---|---|
|Visitor|Không đăng nhập|Kiểm thử chức năng công khai|
|Voter|`voter@votenow.local`|Bình chọn và xem bảng xếp hạng|
|Owner|`owner@votenow.local`|Quản lý tổ chức, thành viên và chiến dịch|
|Organizer|`organizer@votenow.local`|Quản lý nội dung và kiểm tra giới hạn quyền|
|Admin|`admin@votenow.local`|Quản trị tài khoản và kiểm tra nhật ký|

---

## 2. Chiến lược kiểm thử: 4 Mức kiểm thử (V-Model), Kiểm thử Tĩnh & Kỹ thuật thiết kế Test

### 2.1. Bốn mức kiểm thử theo V-Model (Test Levels)

| Mức kiểm thử (Test Level) | Mục tiêu | Đối tượng & Phạm vi | Công cụ chính | Sản phẩm đầu ra (SCI) |
|---|---|---|---|---|
| **1. Unit / Component Testing** | Kiểm tra logic xử lý bên trong từng hàm/lớp Service và Validation | Các lớp Service & Validation trong Java Backend (`Auth`, `Org`, `Campaign`, `Voting`, `Admin`) | JUnit 5, Mockito, **JaCoCo** | Unit Test code, sơ đồ CFG & `V(G)`, bảng `N/A/B`, JaCoCo Coverage Report |
| **2. Integration Testing** | Kiểm tra tương tác giữa Controller – Service – PostgreSQL DB – Mailpit và hợp đồng REST API | Toàn bộ REST API endpoints của 5 module nghiệp vụ & phân quyền chéo (`BR-08`, `FR-ORG-05`) | **Postman** (Workspace, Env, `pm.test`, Data-Driven CSV), **Newman**, GitHub Actions Cron | Postman Collection, Data CSV, Newman HTML Report |
| **3. System Testing** | Kiểm tra toàn diện hệ thống đầu cuối (React FE + Java BE + DB) cả chức năng & phi chức năng (NFR) | 28 FR, 14 BR, vòng đời Campaign, 4 nhóm NFR (Performance, Concurrency, Security, Usability, Compatibility) | Excel (Google Drive), **CodeceptJS** (Playwright engine), **Postman Performance** | Bộ Test Case Black-box (`Round_X`), CodeceptJS Scripts & HTML Report, NFR Reports |
| **4. Acceptance Testing** | Thẩm định mức độ đáp ứng yêu cầu người dùng & điều kiện nghiệm thu bản phát hành cuối | Kịch bản E2E toàn vòng đời trên bộ Seed Data chuẩn và đối chiếu Exit Criteria | Trình duyệt, Jira, Final Checklist | Biên bản đối chiếu 14 BRs & Final Test Summary Report (`v2.0-final-round7`) |

### 2.2. Kiểm thử Tĩnh (Static Testing — Chương 3)

| Phương pháp | Phạm vi áp dụng | Cách thức & Công cụ | Đầu ra |
|---|---|---|---|
| **Rà soát thủ công (FTR / Peer Review & Walkthrough)** | `docs/SRS.md`, `docs/TEST-PLAN.md`, Black-box Test Cases, Pull Requests | Checklist chuẩn, Buddy review chéo trước khi merge PR, Leader QA Gate | Biên bản `docs/STATIC-TESTING-REPORT.md`, lịch sử PR Review trên GitHub |
| **Phân tích mã tĩnh (Static Analysis)** | Toàn bộ mã nguồn Java Backend & React/TypeScript Frontend | **SonarCloud (SonarQube)** tích hợp GitHub Actions CI, `tsc --noEmit`, `mvn test-compile` | SonarCloud Quality Gate Dashboard (Bugs, Vulnerabilities, Code Smells, Cyclomatic Complexity) |

### 2.3. Kỹ thuật thiết kế kiểm thử động (Test Design Techniques — Chương 4)

| Nhóm kỹ thuật | Kỹ thuật cụ thể áp dụng | Phạm vi áp dụng chính |
|---|---|---|
| **Hộp đen (Specification-based / Black-box)** | Phân hoạch tương đương (EP), Phân tích giá trị biên chuẩn (**Standard/Robust BVA `4n + 1`**: `Min-, Min, Min+, Nom, Max-, Max, Max+`), Bảng quyết định (Decision Table), Kiểm thử chuyển trạng thái (State Transition) | Toàn bộ 5 module nghiệp vụ (Black-box Excel & Postman Data-Driven CSV) |
| **Hộp trắng (Structure-based / White-box)** | Đồ thị luồng điều khiển (**CFG**), Độ phức tạp Cyclomatic (**`V(G) = E - N + 2 = P + 1`**), Statement/Line Coverage, Decision/Branch Coverage, Condition Coverage | Các hàm nghiệp vụ cốt lõi trong Java Backend Services (JUnit 5 + Mockito + JaCoCo) |
| **Dựa trên kinh nghiệm (Experience-based)** | Đoán lỗi (**Error Guessing**) & Kiểm thử thăm dò (**Exploratory Testing**) | Rà soát lỗi UX/Usability, tình huống biên ngoài đặc tả ở Sprint 6 |

### 2.4. Công cụ hỗ trợ kiểm thử (Supporting Tools — Chương 7)

| Nhóm công cụ | Công cụ sử dụng | Mục đích |
|---|---|---|
| Quản lý yêu cầu, tác vụ & lỗi | Jira Scrum (Space `CT TEAM`, Key `VN`) | Theo dõi Sprint, Dashboard Monitor, Bug Lifecycle & Traceability |
| Quản lý cấu hình & CI/CD | GitHub + GitHub Actions (kèm `cron` weekly job) | Kiểm soát phiên bản (`v1.0-round1` → `v2.0`), build tự động FE/BE, chạy test tự động |
| Phân tích mã tĩnh | SonarCloud (SonarQube), TypeScript `tsc` | Quét Coding Standards, Bugs, Code Smells, Cyclomatic Complexity |
| Unit Test & Coverage | JUnit 5, Mockito (Test Stubs/Drivers), JaCoCo | Thực thi Unit Test và đo Line / Branch Coverage |
| API, Data-Driven & Performance | Postman (Workspace/Runner/Performance), Newman | Chạy API tự động, Data-Driven từ CSV (20 TC/lần), đo tải Virtual Users |
| Web UI Automation | CodeceptJS (Playwright engine) | Tự động hóa kiểm thử E2E giao diện React & xuất HTML Report |
| Lưu trữ Test Case & Minh chứng | Google Drive (1 file Excel/module theo `Round_X`) + GitHub Markdown | Lưu trữ trọn bộ Test Case + ảnh Evidence gọn nhẹ, dễ truy vết Regression |



---

## 3. Lịch trình kiểm thử (Test Schedule)

Hoạt động kiểm thử được tổ chức thành 7 Round theo lịch Sprint của CT TEAM.

| Round | Thời gian             | Trọng tâm                                  | Mức kiểm thử             | Điều kiện vào                                   | Điều kiện ra                                                          |
| ----- | --------------------- | ------------------------------------------ | ------------------------ | ----------------------------------------------- | --------------------------------------------------------------------- |
| **1** | 13/12–18/12/2026      | Thiết lập môi trường, Smoke Testing        | Black-box, API           | Có mã nguồn và hướng dẫn chạy local             | Có kết quả Smoke, dữ liệu mẫu và test case ban đầu                    |
| **2** | 19/12–25/12/2026      | Chốt SRS, kiểm thử chức năng               | Black-box                | Môi trường và yêu cầu nghiệp vụ sẵn sàng        | Hoàn thành kiểm thử chức năng đợt đầu, ghi nhận lỗi trên Jira         |
| **3** | 26/12/2026–01/01/2027 | Kiểm thử tĩnh (FTR + SonarCloud), White-box (CFG/V(G) + JUnit/JaCoCo) & Fix Bug đợt 1 | Static, Unit, System (Retest) | Xác định lớp/hàm kiểm thử & có danh sách Bug Round 2 | Có Static Report + SonarCloud, CFG/V(G), Unit Test + JaCoCo Report và kết quả Retest |
| **4** | 02/01–08/01/2027      | Postman Workspace, Test Scripts, Data-Driven CSV (BVA `4n+1`), Newman Weekly Cron & Fix Bug đợt 2 | Integration (API), Security | API, Collection & file CSV BVA sẵn sàng | Có Newman HTML Report, Data-Driven CSV 15–20 TC/lần, Cron CI và kiểm tra phân quyền |
| **5** | 09/01–15/01/2027      | UI Automation với CodeceptJS (Playwright engine) & Fix Bug đợt 3 | System (UI E2E) | Các luồng giao diện chính hoạt động ổn định | Có CodeceptJS Scripts, HTML Report và kết quả Retest/Regression |
| **6** | 16/01–22/01/2027      | NFR (Postman Performance, Concurrency, Security, Compatibility/Usability), Exploratory Testing & Fix Bug cuối | System (NFR), Experience-based | Có môi trường và dữ liệu kiểm thử NFR | Có báo cáo Postman Performance, Concurrency, Security, Usability/Compatibility & Exploratory Charter |
| **7** | 23/01–29/01/2027      | Code Freeze, Full Regression 100% (4 mức) và nghiệm thu | Cả 4 mức V-Model | Có bản mã nguồn đóng băng và đủ bộ testware | Đạt 100% Exit Criteria, xuất Final Software Testing Report & phát hành `v2.0-final-round7` |


Điều kiện vào và ra được đề xuất dựa trên hoạt động của từng Sprint, cần nhóm duyệt.

### 3.1. Quản lý lỗi (theo chuẩn Chương 5)

Tester ghi nhận lỗi trên Jira (`Work Type = Bug`) với đầy đủ các trường chuẩn:

- **Tóm tắt (Summary):** Tiền tố `[BUG][MODULE]` + Triệu chứng + Hành động + Điều kiện.
- **Thông tin truy vết:** Mã Test Task (`VN-XX`), Mã Test Case bị Fail, phiên bản (`v1.X-roundX`) và `Link work item`.
- **Mô tả chi tiết:** Môi trường, tiền điều kiện, các bước tái hiện (Steps to Reproduce), Expected Result vs Actual Result.
- **Phân loại lỗi:**
  - **Mức độ nghiêm trọng (`Severity`):** `Critical` / `Serious` / `Minor` (đánh giá tác động kỹ thuật).
  - **Tần số xuất hiện (`Frequency`):** `Always` / `Often` / `Sometimes` / `Rarely`.
  - **Độ ưu tiên sửa (`Priority`):** `Highest` / `High` / `Medium` / `Low` (xác định thứ tự xử lý trong Sprint).
  - **Quyết định xử lý (`Decision`):** Fix ngay trong Sprint / Dời Sprint kế / `Deferred - Out of Scope` (nếu là đề xuất tính năng ngoài SRS như `VN-36`).
- **Minh chứng:** Ảnh chụp màn hình / log API đính kèm trực tiếp trên thẻ Bug.
- **Nguyên tắc độc lập:** Developer sửa xong chuyển `In Review`, chính **Reporter** chạy Retest xác nhận `Retest PASS` rồi Leader mới đóng `Done`.

### 3.2. Kiểm thử lại và kiểm thử hồi quy

- **Retest:** Thực hiện lại test case đã thất bại sau khi Developer sửa lỗi.
- **Regression:** mỗi Round, khi merge `sprint-X` vào `main`, chạy lại toàn bộ Test Case cũ cùng Test Case mới.
---

## 4. Tiêu chí Pass/Fail

### 4.1. Trạng thái Test Case

| Trạng thái    | Ý nghĩa                                                                 |
| ------------- | ----------------------------------------------------------------------- |
| `Not Run`     | Test case chưa được thực hiện                                           |
| `PASS`        | Kết quả thực tế đáp ứng toàn bộ kết quả mong đợi                        |
| `FAIL`        | Có ít nhất một kết quả thực tế khác kết quả mong đợi                    |
| `BLOCKED`     | Không thể hoàn thành do điều kiện môi trường hoặc chức năng phụ thuộc   |
| `Retest PASS` | Test case từng thất bại đã được kiểm thử lại thành công sau khi sửa lỗi |

### 4.2. Phân loại Test Case

|Nhãn|Mục đích|
|---|---|
|`SMOKE`|Kiểm tra nhanh khả năng hoạt động cơ bản của hệ thống trước khi kiểm thử chi tiết|
|`CORE`|Kiểm tra các chức năng nghiệp vụ cốt lõi có ảnh hưởng trực tiếp đến hoạt động của VoteNow|

Test case được phân loại theo mục đích kiểm thử và mức độ quan trọng của chức năng. Tỷ lệ Pass yêu cầu của từng nhóm được quy định tại mục 4.5.

### 4.3. Mức độ nghiêm trọng của lỗi


| Mức độ | Định nghĩa | Điều kiện nghiệm thu (Round 7) |
|---|---|---|
| Highest | Sập hệ thống, mất hoặc lộ dữ liệu, vote trùng | Không còn lỗi mở |
| High | Chức năng cốt lõi sai, không có cách tránh | Không còn lỗi mở |
| Medium | Chức năng sai nhưng có cách tránh | Tối đa 5 lỗi mở, có người phụ trách và kế hoạch sửa |
| Low | Lỗi giao diện, chính tả | Được phép còn, có ghi nhận |

### 4.4. Tiêu chí độ bao phủ mã nguồn

|Chỉ số|Ngưỡng yêu cầu|Phạm vi đánh giá|
|---|---|---|
|Line Coverage|≥ 80%|Từng lớp được kiểm thử|
|Branch Coverage|≥ 70%|Từng lớp được kiểm thử|

- **Line Coverage:** Tỷ lệ dòng mã thực thi đã được chạy trong quá trình kiểm thử.
- **Branch Coverage:** Tỷ lệ nhánh quyết định đã được thực thi trong quá trình kiểm thử.

Kết quả được lấy từ báo cáo JaCoCo. Mỗi lớp thuộc phạm vi kiểm thử được đánh giá riêng theo cả hai chỉ số.

**Nguồn:** Tiêu chí do người phụ trách task cung cấp, chờ đối chiếu tài liệu chính thức.

### 4.5. Tiêu chí hoàn thành kiểm thử (Exit Criteria)

| Tiêu chí | Round 2–6 | Round 7 |
|---|---|---|
| Tỷ lệ Test Case đã thực thi | ≥ 95% | 100% |
| Tỷ lệ Pass tổng thể | ≥ 80% | ≥ 95% |
| Tỷ lệ Pass nhóm SMOKE | 100% | 100% |
| Tỷ lệ Pass nhóm CORE | ≥ 90% | 100% |
| Lỗi Highest / High còn mở | Có người phụ trách và hạn sửa | 0 |
| Lỗi Medium còn mở | Được theo dõi | Tối đa 5 |
| Lỗi Low còn mở | Được ghi nhận | Được ghi nhận |
| Test Case BLOCKED | Có lý do và hướng xử lý | 0 |
| Line / Branch Coverage (từ Round 3) | Theo dõi tiến độ | ≥ 80% / ≥ 70% từng lớp |

Tỷ lệ Pass = (PASS + Retest PASS) / số Test Case đã thực thi.
Round 7 chỉ được nghiệm thu khi đạt tất cả tiêu chí.

---

## 5. Tiêu chí Tạm dừng / Tiếp tục, Rủi ro & Quản lý Cấu hình (IEEE 829 — Chương 6)

### 5.1. Tiêu chí tạm dừng và tiếp tục kiểm thử (Suspension & Resumption Criteria)
- **Tạm dừng (Suspension):** Môi trường build thất bại (CI đỏ), Backend không khởi động được hoặc `/api/health` trả lỗi, hoặc phát sinh lỗi `Critical / High` chặn > 30% số Test Case của một module (ví dụ lỗi `VN-33` chặn 12/20 ca của module Admin ở Round 2).
- **Tiếp tục (Resumption):** Bản vá đã được merge vào nhánh `sprint-X`, CI xanh 100%, môi trường khởi động ổn định và đã xác nhận gỡ lỗi chặn.

### 5.2. Quản lý rủi ro và phương án dự phòng (Risks & Contingencies)

| Loại rủi ro | Mô tả rủi ro | Mức độ | Phương án phòng ngừa & xử lý |
|---|---|---|---|
| **Rủi ro sản phẩm** | Trùng phiếu bình chọn khi nhiều request đồng thời (`BR-01`, `BR-09`) | Cao | Kiểm thử Concurrency chuyên sâu ở Sprint 6 kết hợp ràng buộc Unique DB + kiểm tra `409 Conflict` |
| **Rủi ro sản phẩm** | Lỗi truy vấn/phân quyền chéo tổ chức hoặc Admin API trả 500 | Cao | Ưu tiên sửa ngay đầu Sprint (như `VN-33`, `VN-37`), bổ sung Unit Test + Postman Cross-Org Test |
| **Rủi ro dự án** | Thành viên nộp trễ deadline hoặc làm không đồng đều kỹ thuật | Cao | Daily Standup 21:00, kèm 1-1 theo cặp Buddy (`QT↔T`, `CM↔TT`, `TN↔CH`), Mini-Vấn Đáp hàng tuần & chấm điểm công khai trong `grade_mems.md` |
| **Rủi ro công cụ** | Dịch vụ ngoài (Maven Central 429, Mailpit/DB local) gián đoạn | Trung bình | Cấu hình cache trên GitHub Actions, cung cấp hướng dẫn chạy local không cần Docker & bộ Seed Data chuẩn |

### 5.3. Danh mục Khoản mục Cấu hình (SCI — Software Configuration Items) & Gói bàn giao

| Mã SCI | Khoản mục cấu hình (Testware / Deliverable) | Vị trí lưu trữ | Kiểm soát phiên bản |
|---|---|---|---|
| `SCI-01` | Đặc tả yêu cầu phần mềm (`SRS`) | `docs/SRS.md` | Git Commit & Tag `v1.0` → `v2.0` |
| `SCI-02` | Kế hoạch kiểm thử (`STP`) | `docs/TEST-PLAN.md` | Git Commit & Tag theo Sprint |
| `SCI-03` | Báo cáo Kiểm thử tĩnh (`Static Report`) | `docs/STATIC-TESTING-REPORT.md` + SonarCloud | Git Commit & Dashboard SonarCloud |
| `SCI-04` | Bộ Test Case Black-box & Minh chứng | Google Drive (`Round_X/TC-*.xlsx`) + `tests/blackbox/TC-*.md` | Thư mục theo từng `Round_X` |
| `SCI-05` | Bộ White-box Unit Test & JaCoCo Report | `backend/src/test/` + CI Artifacts | Git Commit `[VN-XX]` & CI Build |
| `SCI-06` | Bộ API Automation (Postman + CSV + Newman) | `postman/`, `tests/api/data/*.csv`, Shared Workspace | Git Commit & Newman HTML Artifacts |
| `SCI-07` | Bộ Web UI Automation (`CodeceptJS`) | `tests/e2e/` + CI Artifacts | Git Commit & HTML Report Artifacts |
| `SCI-08` | Báo cáo tuần & Báo cáo Tổng kết (`STR`) | `docs/report_weekly/`, `docs/evaluate/grade_mems.md` | Cập nhật cố định cuối mỗi Sprint |

### 5.4. Phê duyệt (Approvals)
- **Người lập & rà soát:** Trần Gia Nguyên (`TN`), Trần Hữu Quyết (`TQ` — Test Leader), Quân Trần (`QT` — Tech Lead).
- **Áp dụng chính thức:** Toàn bộ 7/7 thành viên **CT TEAM** từ Sprint 2 đến hết Sprint 8.

