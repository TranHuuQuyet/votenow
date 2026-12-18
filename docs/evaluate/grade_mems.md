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
| 1 | Trần Hữu Quyết | `TQ` | +3 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | **0** | - |
| 2 | Quân Trần | `QT` | +2 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | **+2** | - |
| 3 | Cường Trần Minh | `CM` | +2 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | **+2** | - |
| 4 | Công Nguyễn Huy | `CH` | +1 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | **+1** | - |
| 5 | Trần Gia Thuận | `T` | +1 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | **+1** | - |
| 6 | thuan135206 | `TT` | +1 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | **+1** | - |
| 7 | Gia Nguyên | `TN` | +1 | 0 | 0 | 0 | 0 | 0 | 0 | 0 | **+1** | - |

---

## 3. Bảng Chấm Điểm Chi Tiết Từng Sprint

---

### SPRINT 1 — Khởi động & Dựng nền móng *(13/12 – 18/12 | Round 1: `v1.0-round1`)*
- **Báo cáo tuần:** `docs/report_weekly/WEEKLY-REPORT-SPRINT-1.md`

| STT | Thành viên | Mã Task / Bug (`VN-XX`) | Task Đạt (`+1`) | Bug Fix/Log (`+`) | Thưởng/VĐ (`+1`) | Trễ / Lỗi QT (`-`) | Vấn đáp | Tổng tuần | Xếp loại | Ghi chú của Leader |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Trần Hữu Quyết (`TQ`) | `VN-11, 12, 13, 21` | | | | | Đạt / Chưa | **0** | | |
| 2 | Quân Trần (`QT`) | `VN-14, 17` | +2 | 0 | 0 | 0 | Đạt | **+2** | Tốt (A) | |
| 3 | Cường Trần Minh (`CM`) | `VN-15,16` | +2 | 0 | 0 | 0 | Đạt | **+2** | Tốt (A) | |
| 4 | Công Nguyễn Huy (`CH`) | `VN-20` | +1 | 0 | 0 | 0 | Đạt | **+1** | Đạt (B) | |
| 5 | Trần Gia Thuận (`T`) | `VN-18` | +1 | 0 | 0 | 0 | Đạt | **+1** | Đạt (B) | |
| 6 | thuan135206 (`TT`) | `VN-19` | +1 | 0 | 0 | 0 | Đạt | **+1** | Đạt (B) | |
| 7 | Gia Nguyên (`TN`) | `VN-22` | +1 | 0 | 0 | 0 | Đạt | **+1** | Đạt (B) | |

- **Nhận xét chung Sprint 1:** *(Ghi nhận điểm tốt & điều cần khắc phục sang Sprint 2)*

---

### SPRINT 2 — CI/CD, Jira Monitor, Chốt SRS & Full Black-box Đợt 1 *(19/12 – 25/12 | Round 2: `v1.1-round2`)*
- **Báo cáo tuần:** `docs/report_weekly/WEEKLY-REPORT-SPRINT-2.md`

| STT | Thành viên | Mã Task / Bug (`VN-XX`) | Task Đạt (`+1`) | Bug Fix/Log (`+`) | Thưởng/VĐ (`+1`) | Trễ / Lỗi QT (`-`) | Vấn đáp | Tổng tuần | Xếp loại | Ghi chú của Leader |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Trần Hữu Quyết (`TQ`) | | | | | | Đạt / Chưa | **0** | | |
| 2 | Quân Trần (`QT`) | | | | | | Đạt / Chưa | **0** | | |
| 3 | Cường Trần Minh (`CM`) | | | | | | Đạt / Chưa | **0** | | |
| 4 | Công Nguyễn Huy (`CH`) | | | | | | Đạt / Chưa | **0** | | |
| 5 | Trần Gia Thuận (`T`) | | | | | | Đạt / Chưa | **0** | | |
| 6 | thuan135206 (`TT`) | | | | | | Đạt / Chưa | **0** | | |
| 7 | Gia Nguyên (`TN`) | | | | | | Đạt / Chưa | **0** | | |

- **Nhận xét chung Sprint 2:**

---

### SPRINT 3 — White-box Testing (JUnit + JaCoCo) & Fix Bug Đợt 1 *(26/12 – 01/01 | Round 3: `v1.2-round3`)*
- **Báo cáo tuần:** `docs/report_weekly/WEEKLY-REPORT-SPRINT-3.md`

| STT | Thành viên | Mã Task / Bug (`VN-XX`) | Task Đạt (`+1`) | Bug Fix/Log (`+`) | Thưởng/VĐ (`+1`) | Trễ / Lỗi QT (`-`) | Vấn đáp | Tổng tuần | Xếp loại | Ghi chú của Leader |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Trần Hữu Quyết (`TQ`) | | | | | | Đạt / Chưa | **0** | | |
| 2 | Quân Trần (`QT`) | | | | | | Đạt / Chưa | **0** | | |
| 3 | Cường Trần Minh (`CM`) | | | | | | Đạt / Chưa | **0** | | |
| 4 | Công Nguyễn Huy (`CH`) | | | | | | Đạt / Chưa | **0** | | |
| 5 | Trần Gia Thuận (`T`) | | | | | | Đạt / Chưa | **0** | | |
| 6 | thuan135206 (`TT`) | | | | | | Đạt / Chưa | **0** | | |
| 7 | Gia Nguyên (`TN`) | | | | | | Đạt / Chưa | **0** | | |

- **Nhận xét chung Sprint 3:**

---

### SPRINT 4 — API Automation (Postman + Newman CI), Security & Fix Bug Đợt 2 *(02/01 – 08/01 | Round 4: `v1.3-round4`)*
- **Báo cáo tuần:** `docs/report_weekly/WEEKLY-REPORT-SPRINT-4.md`

| STT | Thành viên | Mã Task / Bug (`VN-XX`) | Task Đạt (`+1`) | Bug Fix/Log (`+`) | Thưởng/VĐ (`+1`) | Trễ / Lỗi QT (`-`) | Vấn đáp | Tổng tuần | Xếp loại | Ghi chú của Leader |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Trần Hữu Quyết (`TQ`) | | | | | | Đạt / Chưa | **0** | | |
| 2 | Quân Trần (`QT`) | | | | | | Đạt / Chưa | **0** | | |
| 3 | Cường Trần Minh (`CM`) | | | | | | Đạt / Chưa | **0** | | |
| 4 | Công Nguyễn Huy (`CH`) | | | | | | Đạt / Chưa | **0** | | |
| 5 | Trần Gia Thuận (`T`) | | | | | | Đạt / Chưa | **0** | | |
| 6 | thuan135206 (`TT`) | | | | | | Đạt / Chưa | **0** | | |
| 7 | Gia Nguyên (`TN`) | | | | | | Đạt / Chưa | **0** | | |

- **Nhận xét chung Sprint 4:**

---

### SPRINT 5 — Web Tool UI Automation (Playwright/Selenium) & Fix Bug Đợt 3 *(09/01 – 15/01 | Round 5: `v1.4-round5`)*
- **Báo cáo tuần:** `docs/report_weekly/WEEKLY-REPORT-SPRINT-5.md`

| STT | Thành viên | Mã Task / Bug (`VN-XX`) | Task Đạt (`+1`) | Bug Fix/Log (`+`) | Thưởng/VĐ (`+1`) | Trễ / Lỗi QT (`-`) | Vấn đáp | Tổng tuần | Xếp loại | Ghi chú của Leader |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Trần Hữu Quyết (`TQ`) | | | | | | Đạt / Chưa | **0** | | |
| 2 | Quân Trần (`QT`) | | | | | | Đạt / Chưa | **0** | | |
| 3 | Cường Trần Minh (`CM`) | | | | | | Đạt / Chưa | **0** | | |
| 4 | Công Nguyễn Huy (`CH`) | | | | | | Đạt / Chưa | **0** | | |
| 5 | Trần Gia Thuận (`T`) | | | | | | Đạt / Chưa | **0** | | |
| 6 | thuan135206 (`TT`) | | | | | | Đạt / Chưa | **0** | | |
| 7 | Gia Nguyên (`TN`) | | | | | | Đạt / Chưa | **0** | | |

- **Nhận xét chung Sprint 5:**

---

### SPRINT 6 — Kiểm thử Phi chức năng (NFR), Concurrency & Fix Bug Đợt Cuối *(16/01 – 22/01 | Round 6: `v1.5-round6`)*
- **Báo cáo tuần:** `docs/report_weekly/WEEKLY-REPORT-SPRINT-6.md`

| STT | Thành viên | Mã Task / Bug (`VN-XX`) | Task Đạt (`+1`) | Bug Fix/Log (`+`) | Thưởng/VĐ (`+1`) | Trễ / Lỗi QT (`-`) | Vấn đáp | Tổng tuần | Xếp loại | Ghi chú của Leader |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Trần Hữu Quyết (`TQ`) | | | | | | Đạt / Chưa | **0** | | |
| 2 | Quân Trần (`QT`) | | | | | | Đạt / Chưa | **0** | | |
| 3 | Cường Trần Minh (`CM`) | | | | | | Đạt / Chưa | **0** | | |
| 4 | Công Nguyễn Huy (`CH`) | | | | | | Đạt / Chưa | **0** | | |
| 5 | Trần Gia Thuận (`T`) | | | | | | Đạt / Chưa | **0** | | |
| 6 | thuan135206 (`TT`) | | | | | | Đạt / Chưa | **0** | | |
| 7 | Gia Nguyên (`TN`) | | | | | | Đạt / Chưa | **0** | | |

- **Nhận xét chung Sprint 6:**

---

### SPRINT 7 — Code Freeze, Full Regression 100% & Đóng gói Cuối kỳ *(23/01 – 29/01 | Round 7: `v2.0-final-round7`)*
- **Báo cáo tuần:** `docs/report_weekly/WEEKLY-REPORT-SPRINT-7.md`

| STT | Thành viên | Mã Task / Bug (`VN-XX`) | Task Đạt (`+1`) | Bug Fix/Log (`+`) | Thưởng/VĐ (`+1`) | Trễ / Lỗi QT (`-`) | Vấn đáp | Tổng tuần | Xếp loại | Ghi chú của Leader |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | Trần Hữu Quyết (`TQ`) | | | | | | Đạt / Chưa | **0** | | |
| 2 | Quân Trần (`QT`) | | | | | | Đạt / Chưa | **0** | | |
| 3 | Cường Trần Minh (`CM`) | | | | | | Đạt / Chưa | **0** | | |
| 4 | Công Nguyễn Huy (`CH`) | | | | | | Đạt / Chưa | **0** | | |
| 5 | Trần Gia Thuận (`T`) | | | | | | Đạt / Chưa | **0** | | |
| 6 | thuan135206 (`TT`) | | | | | | Đạt / Chưa | **0** | | |
| 7 | Gia Nguyên (`TN`) | | | | | | Đạt / Chưa | **0** | | |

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
| 5 | Trần Gia Thuận (`T`) | Đạt / Chưa | Đạt / Chưa | Đạt / Chưa | | **0** | | |
| 6 | thuan135206 (`TT`) | Đạt / Chưa | Đạt / Chưa | Đạt / Chưa | | **0** | | |
| 7 | Gia Nguyên (`TN`) | Đạt / Chưa | Đạt / Chưa | Đạt / Chưa | | **0** | | |

- **Nhận xét & Đề xuất hệ số đóng góp cuối kỳ:**
