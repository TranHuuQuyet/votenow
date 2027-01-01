# BẢNG ĐÁNH GIÁ & CHẤM ĐIỂM THÀNH VIÊN HÀNG TUẦN — CT TEAM 

> **Mục tiêu:** Theo dõi đóng góp minh bạch, công bằng và thẳng thắn cho cả **7/7 thành viên** qua 8 Sprint làm cơ sở tổng hợp **Weekly Report** và đánh giá điểm đóng góp cuối kỳ.
> **Người tổng hợp:** Leader (`Trần Hữu Quyết`) — cập nhật cố định sau mỗi buổi **Weekly Meeting tối Thứ 6**.

---

## 1. Quy tắc Tính Điểm Minh Bạch (Áp dụng chung 7/7 thành viên)

### Điểm cộng (`+`)
| Hạng mục | Điểm | Điều kiện ghi nhận |
|---|---|---|
| Hoàn thành 1 **Task** đúng hạn & đạt DoD | **`+1`** | Đủ Description, Commit gắn mã `VN-XX`, PR được duyệt, đủ Evidence |
| Đảm nhận thêm & **sửa xong 1 Bug** (Dev) | **`+1`** | Có commit fix gắn mã Bug + Tester (`Reporter`) xác nhận `Retest PASS` *(Bug Critical/Concurrency khó: **`+2`**)* |
| Phát hiện & **log 1 Bug chất lượng** (QA) | **`+1`** | Đủ Steps to Reproduce, Expected/Actual, Evidence & thực hiện Retest sau khi fix |
| **Mini-Vấn Đáp tối Thứ 6** đạt tốt | **`+1`** | Giải thích rõ task/kỹ thuật kiểm thử, demo chạy mượt tại chỗ |
| Hỗ trợ **Buddy Review / gỡ lỗi** cho thành viên khác | **`+1`** | Có xác nhận thực tế từ Leader / PR review |

### Điểm trừ (`-`)
| Hạng mục vi phạm | Điểm | Ghi chú xử lý |
|---|---|---|
| Nộp **trễ hạn (Due Date)** nhưng vẫn xong trước Weekly tối Thứ 6 | **`-1`** | Tính trên từng Task trễ |
| **Không hoàn thành Task** trong Sprint (bỏ dở không có lý do chính đáng) | **`-2`** | Chuyển sang Sprint sau & ghi nhận trong Weekly Report |
| **Sai quy trình Git/Jira** (commit thiếu `VN-XX`, thiếu Evidence, tự kéo `Done`) | **`-1`** | Tính theo mỗi lần vi phạm sau khi đã nhắc |
| **Bỏ báo cáo Daily** không xin phép | **`-1`** | Tính khi vắng báo cáo từ 2 buổi/tuần trở lên |
| **Không đạt Mini-Vấn Đáp tối Thứ 6** (không nắm bài / làm đối phó) | **`-3`** | **Không tính `Done` + ghi nhận thẳng thắn vào Weekly Report** để bảo vệ tập thể |

### Thang xếp loại mỗi tuần
- **`Xuất sắc (A+)`:** Tổng tuần **`>= +4`** và không vi phạm quy trình / vấn đáp.
- **`Tốt (A)`:** Tổng tuần từ **`+2` đến `+3`** (hoàn thành đúng hạn, đạt vấn đáp).
- **`Đạt (B)`:** Tổng tuần **`+1`** (có trễ nhẹ hoặc cần cải thiện).
- **`Cảnh báo (C)`:** Tổng tuần **`<= 0`** **hoặc** không đạt Mini-Vấn Đáp → Cần kèm 1-1 và khắc phục ngay Sprint kế tiếp.

---

## 2. Bảng Tổng Hợp Điểm Tích Lũy Toàn Khóa (Sprint 1 → Sprint 8)

> *(Cập nhật cột điểm từng Sprint sau mỗi tối Thứ 6)*

| STT | Thành viên | Ký hiệu | S1 | S2 | S3 | S4 | S5 | S6 | S7 | S8 | Tổng điểm | Xếp loại cuối kỳ |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Trần Hữu Quyết | `TQ` | +3 | +3 | +2 | 0 | 0 | 0 | 0 | 0 | **+8** | - |
| 2 | Quân Trần | `QT` | +2 | +3 | +2 | 0 | 0 | 0 | 0 | 0 | **+7** | - |
| 3 | Cường Trần Minh | `CM` | +2 | +1 | +3 | 0 | 0 | 0 | 0 | 0 | **+6** | - |
| 4 | Công Nguyễn Huy | `CH` | +1 | +1 | +1 | 0 | 0 | 0 | 0 | 0 | **+3** | - |
| 5 | Nguyễn Phú Thuận | `T` | +1 | +2 | +2 | 0 | 0 | 0 | 0 | 0 | **+5** | - |
| 6 | Trần Gia Thuận | `TT` | +1 | +3 | +1 | 0 | 0 | 0 | 0 | 0 | **+5** | - |
| 7 | Trần Gia Nguyên | `TN` | +1 | 0 | +3 | 0 | 0 | 0 | 0 | 0 | **+4** | - |

---

## 3. Bảng Chấm Điểm Chi Tiết Từng Sprint

---

### SPRINT 1 — Khởi động & Dựng nền móng *(13/12 – 18/12 | Round 1: `v1.0-round1`)*
- **Báo cáo tuần:** `docs/report_weekly/report_sprint_1.md`

| STT | Thành viên | Mã Task / Bug (`VN-XX`) | Task Đạt (`+1`) | Bug Fix/Log (`+`) | Thưởng/VĐ (`+1`) | Trễ / Lỗi QT (`-`) | Vấn đáp | Tổng tuần | Xếp loại | Ghi chú của Leader |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Trần Hữu Quyết (`TQ`) | `VN-11, 12, 13, 21` | +2 | 0 | 0 | 0 | Đạt | **+2** | Tốt (A) | Thiết lập Jira–GitHub, Dashboard, mẫu tài liệu, họp Kick-off & báo cáo tuần 1 |
| 2 | Quân Trần (`QT`) | `VN-14, 17` | +2 | 0 | 0 | 0 | Đạt | **+2** | Tốt (A) | Ghép monorepo, README, Postman, trả lời vấn đáp chắc |
| 3 | Cường Trần Minh (`CM`) | `VN-15, 16` | +2 | 0 | 0 | 0 | Đạt | **+2** | Tốt (A) | Hoàn thiện SRS v1, trả lời vấn đáp rõ ràng |
| 4 | Công Nguyễn Huy (`CH`) | `VN-20` | +1 | 0 | 0 | 0 | Đạt | **+1** | Đạt (B) | Chạy local & bộ TC nháp Admin/Public |
| 5 | Nguyễn Phú Thuận (`T`) | `VN-18` | +1 | 0 | 0 | 0 | Đạt | **+1** | Đạt (B) | Chạy local & bộ TC nháp Auth |
| 6 | Trần Gia Thuận (`TT`) | `VN-19` | +1 | 0 | 0 | 0 | Đạt | **+1** | Đạt (B) | Chạy local & bộ TC nháp Organization |
| 7 | Trần Gia Nguyên (`TN`) | `VN-23` | +1 | 0 | 0 | 0 | Đạt | **+1** | Đạt (B) | Chạy local & 7 TC mẫu UX/Voting |

- **Nhận xét chung Sprint 1:** 7/7 thành viên hoàn thành nhiệm vụ tuần đầu, vấn đáp đủ đạt; còn vài lỗi thao tác Git/Jira nhỏ do lần đầu làm quen, đã thống nhất siết chặt từ Sprint 2.

---

### SPRINT 2 — CI/CD, Jira Monitor, Chốt SRS & Full Black-box Đợt 1 *(19/12 – 25/12 | Meeting: 26/12 | Round 2: `v1.1-round2`)*
- **Báo cáo tuần:** `docs/report_weekly/report_sprint_2.md`

| STT | Thành viên | Mã Task / Bug (`VN-XX`) | Task Đạt (`+1`) | Bug Fix/Log (`+`) | Thưởng/VĐ (`+1`) | Trễ / Lỗi QT (`-`) | Vấn đáp | Tổng tuần | Xếp loại | Ghi chú của Leader |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Trần Hữu Quyết (`TQ`) | `VN-25, 32` | +2 | 0 | +1 | 0 | Đạt | **+3** | Tốt (A) | Đánh giá: Tốt — chuẩn hóa quy trình Drive + MD, cùng QT kiểm tra PR & Jira 7/7, tổng hợp báo cáo & điều phối fix bug cuối S2 / đầu S3 |
| 2 | Quân Trần (`QT`) | `VN-24` | +1 | 0 | +2 | 0 | Tốt | **+3** | Tốt (A) | Đánh giá: Tốt — hoàn thành CI/CD sớm đúng hạn, cùng TQ review PR/Jira 7/7 (+1), đảm nhiệm dev phân tích & fix bugs cuối S2 (+1) |
| 3 | Cường Trần Minh (`CM`) | `VN-27`, Bug `VN-34` | +1 | +1 | 0 | -1 | Đạt | **+1** | Đạt (B) | Đánh giá: Ổn — xong 25 TC & log Bug `VN-34` chuẩn; trừ -1 do thiếu chỉnh chu quy trình Jira/mã Bug (điểm fix Bug `VN-39` sẽ cộng vào Sprint 3 sau khi sửa xong & Retest PASS) |
| 4 | Công Nguyễn Huy (`CH`) | `VN-31`, Bug `VN-37` | +1 | +1 | 0 | -1 | Đạt | **+1** | Đạt (B) | Đánh giá: Khá — hoàn thành 20 TC, khoanh vùng 12 ca BLOCKED & phát hiện `VN-37`; trừ -1 do còn trễ hạn so với DL (và cần bổ sung link Bug + comment Jira `VN-31`) |
| 5 | Nguyễn Phú Thuận (`T`) | `VN-29`, Bug `VN-36` | +1 | +1 | +1 | -1 | Tốt | **+2** | Tốt (A) | Đánh giá: Khá — 19/19 TC PASS, phát hiện `VN-36`, nắm chắc yêu cầu khi meeting weekly (+1); trừ -1 do nộp trễ hạn so với DL |
| 6 | Trần Gia Thuận (`TT`) | `VN-30`, Bug `VN-33, 35` | +1 | +2 | 0 | 0 | Đạt | **+3** | Tốt (A) | Đánh giá: Khá — hoàn thành đúng yêu cầu, đúng hạn, tuân thủ quy trình tốt & săn được 2 Bug backend cốt lõi (`VN-33`, `VN-35`); hỏi đáp còn lúng túng nên chưa cộng thưởng VĐ |
| 7 | Trần Gia Nguyên (`TN`) | `VN-26, 28`, Bug `VN-39` | +2 | 0 | 0 | -2 | Đạt | **0** | Cảnh báo (C) | Đánh giá: Tạm — cố gắng hoàn thành `VN-26` & `VN-28` (CI xanh), nhưng cả 2 task đều trễ DL (-2) do lý do cá nhân, nhầm tên nhánh `sprint-1-...` và thẻ Bug `VN-39` trống nội dung (chưa tính điểm log Bug; điểm fix `VN-35` sẽ cộng vào Sprint 3 sau khi sửa xong & Retest PASS) |

- **Nhận xét chung Sprint 2:** Đủ 5/5 module Black-box merge vào `sprint-2` (102 TC, 6 Bug thật, CI xanh 100%). Tuy nhiên tình trạng **trễ hạn (DL) xảy ra ở nhiều thành viên** (`T`, `CH`, `TN`) và một số thẻ Jira còn thiếu đồng bộ (`VN-27`, `VN-28`, `VN-31`, `VN-39`). Sang Sprint 3 toàn nhóm cần sắp xếp thời gian hợp lý để bám sát deadline và tự kiểm tra checklist trước khi nộp.

---

### SPRINT 3 — White-box Testing (JUnit + JaCoCo) & Fix Bug Đợt 1 *(26/12 – 01/01 | Meeting: 01/01 | Round 3: `v1.2-round3`)*
- **Báo cáo tuần:** `docs/report_weekly/report_sprint_3.md`

| STT | Thành viên | Mã Task / Bug (`VN-XX`) | Task Đạt (`+1`) | Bug Fix/Log (`+`) | Thưởng/VĐ (`+1`) | Trễ / Lỗi QT (`-`) | Vấn đáp | Tổng tuần | Xếp loại | Ghi chú của Leader |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Trần Hữu Quyết (`TQ`) | `VN-47, 46`, Bug `VN-37` | +1 | +1 | 0 | 0 | Đạt | **+2** | Tốt (A) | Đánh giá: Tốt — 45/45 Unit Test `ValidationUtils` (`100%` Line, `98.6%` Branch), fix `VN-37` (`Retest PASS`), setup SonarCloud, chuẩn hóa `TEST-PLAN` IEEE 829, lập `STATIC-TESTING-REPORT` và review PR/Jira 7/7 *(Leader tự tính gọn +1 task & không cộng thưởng)* |
| 2 | Quân Trần (`QT`) | `VN-40`, Bug `VN-33` | +1 | +1 | 0 | 0 | Đạt | **+2** | Tốt (A) | Đánh giá: OK — hoàn thành sớm hạ tầng JUnit 5 + JaCoCo + SonarCloud trong CI & fix `VN-33` (`Retest PASS`, mở khóa 12 ca Admin); cần tìm hiểu kỹ hơn các công nghệ test của team, bổ sung comment `VN-40` và dứt điểm `VN-34` đầu S4 |
| 3 | Cường Trần Minh (`CM`) | `VN-41`, Bug `VN-39` | +1 | +1 | +1 | 0 | Tốt | **+3** | Tốt (A) | Đánh giá: Tốt — hoàn thành sớm cả fix `VN-39` (`Retest PASS`) và 29/29 Unit Test `CampaignLifecycleService`, trả lời được khái niệm cơ bản (+1), cải thiện rõ rệt so với S2; lưu ý đặt tên file đúng chuẩn `WB-CAMPAIGN.md` |
| 4 | Công Nguyễn Huy (`CH`) | `VN-45` | +1 | 0 | 0 | 0 | Đạt | **+1** | Đạt (B) | Đánh giá: Khá — 20/20 Unit Test `AdminService` (`91.2%` Line, `72.4%` Branch) & Retest PASS 12/12 ca Admin (nộp sau hạn `31/12` có xin phép Leader trước nên không trừ điểm); nhắc bổ sung comment Jira `VN-45` và xem kỹ hơn các khái niệm kiểm thử |
| 5 | Nguyễn Phú Thuận (`T`) | `VN-43` | +1 | 0 | +1 | 0 | Tốt | **+2** | Tốt (A) | Đánh giá: Tốt — 21/21 Unit Test `AuthService` (`96.6%` Line, `82.3%` Branch), nắm được các phần hoạt động cơ bản (+1); nộp sau hạn `31/12` có xin phép Leader trước nên không trừ điểm; nhắc tick đủ checklist PR & bổ sung comment số liệu trên Jira `VN-43` |
| 6 | Trần Gia Thuận (`TT`) | `VN-44` | +1 | 0 | 0 | 0 | Đạt | **+1** | Đạt (B) | Đánh giá: Khá — nộp đúng hạn 15/15 Unit Test `OrganizationService` (`85.3%` Line, `70.0%` Branch), Retest PASS `VN-33` & `VN-35`, quy trình Jira/GitHub tốt; khái niệm cơ bản công cụ còn vướng nên chưa cộng thưởng VĐ |
| 7 | Trần Gia Nguyên (`TN`) | `VN-42`, Bug `VN-35` | +1 | +1 | +1 | 0 | Tốt | **+3** | Tốt (A) | Đánh giá: Tốt — fix xong `VN-35` (`Retest PASS`), 20/20 Unit Test `VotingService` (`86.5%` Line, `100%` Branch) & Retest PASS `VN-39`, trả lời tốt phần mình làm (+1); nộp sau hạn có xin phép Leader trước nên không trừ điểm; nhắc bổ sung mã `[VN-42]` trên PR & comment+ảnh lên Jira `VN-42` |

- **Nhận xét chung Sprint 3:** Cả 7/7 thành viên đều hoàn thành đạt yêu cầu mảng kỹ thuật mới (White-box Unit Test: `150/150 PASS`, tổng độ phủ `86.0%` Line / `80.0%` Branch; Static Testing SonarCloud `0` Bugs) và Retest PASS 4/5 lỗi từ Sprint 2 (`VN-33`, `VN-35`, `VN-37`, `VN-39`). `CM` và `TN` tiến bộ rất rõ rệt so với Sprint 2. Các bạn nộp sau hạn 1 ngày (`T`, `CH`, `TN`) đều đã chủ động xin phép Leader trước nên được ghi nhận không trừ điểm; sang Sprint 4 cần chú ý đồng bộ đầy đủ comment + ảnh trên Jira (`VN-40`, `VN-42`, `VN-45`).

---

### SPRINT 4 — API Automation (Postman + Newman CI), Security & Fix Bug Đợt 2 *(02/01 – 08/01 | Round 4: `v1.3-round4`)*
- **Báo cáo tuần:** `docs/report_weekly/report_sprint_4.md`

| STT | Thành viên | Mã Task / Bug (`VN-XX`) | Task Đạt (`+1`) | Bug Fix/Log (`+`) | Thưởng/VĐ (`+1`) | Trễ / Lỗi QT (`-`) | Vấn đáp | Tổng tuần | Xếp loại | Ghi chú của Leader |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Trần Hữu Quyết (`TQ`) | | | | | | Đạt / Chưa | **0** | | |
| 2 | Quân Trần (`QT`) | | | | | | Đạt / Chưa | **0** | | |
| 3 | Cường Trần Minh (`CM`) | | | | | | Đạt / Chưa | **0** | | |
| 4 | Công Nguyễn Huy (`CH`) | | | | | | Đạt / Chưa | **0** | | |
| 5 | Nguyễn Phú Thuận (`T`) | | | | | | Đạt / Chưa | **0** | | |
| 6 | Trần Gia Thuận (`TT`) | | | | | | Đạt / Chưa | **0** | | |
| 7 | Trần Gia Nguyên (`TN`) | | | | | | Đạt / Chưa | **0** | | |

- **Nhận xét chung Sprint 4:**

---

### SPRINT 5 — Web Tool UI Automation (Playwright/Selenium) & Fix Bug Đợt 3 *(09/01 – 15/01 | Round 5: `v1.4-round5`)*
- **Báo cáo tuần:** `docs/report_weekly/report_sprint_5.md`

| STT | Thành viên | Mã Task / Bug (`VN-XX`) | Task Đạt (`+1`) | Bug Fix/Log (`+`) | Thưởng/VĐ (`+1`) | Trễ / Lỗi QT (`-`) | Vấn đáp | Tổng tuần | Xếp loại | Ghi chú của Leader |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Trần Hữu Quyết (`TQ`) | | | | | | Đạt / Chưa | **0** | | |
| 2 | Quân Trần (`QT`) | | | | | | Đạt / Chưa | **0** | | |
| 3 | Cường Trần Minh (`CM`) | | | | | | Đạt / Chưa | **0** | | |
| 4 | Công Nguyễn Huy (`CH`) | | | | | | Đạt / Chưa | **0** | | |
| 5 | Nguyễn Phú Thuận (`T`) | | | | | | Đạt / Chưa | **0** | | |
| 6 | Trần Gia Thuận (`TT`) | | | | | | Đạt / Chưa | **0** | | |
| 7 | Trần Gia Nguyên (`TN`) | | | | | | Đạt / Chưa | **0** | | |

- **Nhận xét chung Sprint 5:**

---

### SPRINT 6 — Kiểm thử Phi chức năng (NFR), Concurrency & Fix Bug Đợt Cuối *(16/01 – 22/01 | Round 6: `v1.5-round6`)*
- **Báo cáo tuần:** `docs/report_weekly/report_sprint_6.md`

| STT | Thành viên | Mã Task / Bug (`VN-XX`) | Task Đạt (`+1`) | Bug Fix/Log (`+`) | Thưởng/VĐ (`+1`) | Trễ / Lỗi QT (`-`) | Vấn đáp | Tổng tuần | Xếp loại | Ghi chú của Leader |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Trần Hữu Quyết (`TQ`) | | | | | | Đạt / Chưa | **0** | | |
| 2 | Quân Trần (`QT`) | | | | | | Đạt / Chưa | **0** | | |
| 3 | Cường Trần Minh (`CM`) | | | | | | Đạt / Chưa | **0** | | |
| 4 | Công Nguyễn Huy (`CH`) | | | | | | Đạt / Chưa | **0** | | |
| 5 | Nguyễn Phú Thuận (`T`) | | | | | | Đạt / Chưa | **0** | | |
| 6 | Trần Gia Thuận (`TT`) | | | | | | Đạt / Chưa | **0** | | |
| 7 | Trần Gia Nguyên (`TN`) | | | | | | Đạt / Chưa | **0** | | |

- **Nhận xét chung Sprint 6:**

---

### SPRINT 7 — Code Freeze, Full Regression 100% & Đóng gói Cuối kỳ *(23/01 – 29/01 | Round 7: `v2.0-final-round7`)*
- **Báo cáo tuần:** `docs/report_weekly/report_sprint_7.md`

| STT | Thành viên | Mã Task / Bug (`VN-XX`) | Task Đạt (`+1`) | Bug Fix/Log (`+`) | Thưởng/VĐ (`+1`) | Trễ / Lỗi QT (`-`) | Vấn đáp | Tổng tuần | Xếp loại | Ghi chú của Leader |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Trần Hữu Quyết (`TQ`) | | | | | | Đạt / Chưa | **0** | | |
| 2 | Quân Trần (`QT`) | | | | | | Đạt / Chưa | **0** | | |
| 3 | Cường Trần Minh (`CM`) | | | | | | Đạt / Chưa | **0** | | |
| 4 | Công Nguyễn Huy (`CH`) | | | | | | Đạt / Chưa | **0** | | |
| 5 | Nguyễn Phú Thuận (`T`) | | | | | | Đạt / Chưa | **0** | | |
| 6 | Trần Gia Thuận (`TT`) | | | | | | Đạt / Chưa | **0** | | |
| 7 | Trần Gia Nguyên (`TN`) | | | | | | Đạt / Chưa | **0** | | |

- **Nhận xét chung Sprint 7:**

---

### SPRINT 8 — Tổng duyệt Vấn đáp 7/7 & Bảo vệ Cuối kỳ *(30/01 – 05/02)*
- **Báo cáo tổng kết:** `docs/report_weekly/FINAL-EVALUATION-SUMMARY.md`

| STT | Thành viên | Chuẩn bị máy & Demo | Vòng Mock Q&A 1 | Vòng Mock Q&A 2 | Thưởng/Trừ (`+/-`) | Tổng tuần | Xếp loại | Ghi chú chốt cuối kỳ |
|---|---|---|---|---|---|---|---|---|
| 1 | Trần Hữu Quyết (`TQ`) | Đạt / Chưa | Đạt / Chưa | Đạt / Chưa | | **0** | | |
| 2 | Quân Trần (`QT`) | Đạt / Chưa | Đạt / Chưa | Đạt / Chưa | | **0** | | |
| 3 | Cường Trần Minh (`CM`) | Đạt / Chưa | Đạt / Chưa | Đạt / Chưa | | **0** | | |
| 4 | Công Nguyễn Huy (`CH`) | Đạt / Chưa | Đạt / Chưa | Đạt / Chưa | | **0** | | |
| 5 | Nguyễn Phú Thuận (`T`) | Đạt / Chưa | Đạt / Chưa | Đạt / Chưa | | **0** | | |
| 6 | Trần Gia Thuận (`TT`) | Đạt / Chưa | Đạt / Chưa | Đạt / Chưa | | **0** | | |
| 7 | Trần Gia Nguyên (`TN`) | Đạt / Chưa | Đạt / Chưa | Đạt / Chưa | | **0** | | |

- **Nhận xét & Đề xuất hệ số đóng góp cuối kỳ:**
