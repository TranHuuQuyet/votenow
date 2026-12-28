# SPRINT 2 — CI/CD, JIRA MONITOR, CHỐT SRS & FULL BLACK-BOX ĐỢT 1 (VOTENOW)

## 1. Thông tin chung
- **Dự án:** VoteNow (Let'sVote — React Frontend + Java Backend)
- **Nhóm:** CT TEAM (7 thành viên) | **Jira Project Key:** `VN`
- **Thời gian:** `19/12/2026` → `25/12/2026` (Kết thúc tối Thứ 6)
- **Nhánh làm việc:** `sprint-2` (tách từ `main` sau `v1.0-round1`) → **Phát hành cuối tuần:** `v1.1-round2`
- **Tài liệu liên quan:**
  - Bảng đánh giá thành viên: [`docs/evaluate/grade_mems.md`](../evaluate/grade_mems.md)
  - Báo cáo tổng kết cuối Sprint 2: `docs/report_weekly/report_sprint_2.md` *(cập nhật tối Thứ 6 — 25/12)*

---

## 2. Mục tiêu Sprint 2 & Điều chỉnh chống dồn Bug
1. **Hoàn thiện hạ tầng tự động:** Thiết lập GitHub Actions CI/CD build React + Java (`VN-24`) và Jira Dashboard Monitor + Automation (`VN-25`).
2. **Chốt SRS v2.0 & Test Plan tổng (`VN-26`):** `TN` chủ trì cùng `CM` rà soát `docs/SRS.md` khớp 100% với code thực tế và chốt `docs/TEST-PLAN.md`.
3. **Full Black-box Test & Săn Bug thật (`VN-27` → `VN-31`):** 5 module chạy thực thi 100% Test Case Black-box (EP, BVA, Decision Table, State Transition), ghi nhận Pass/Fail + Evidence và tạo thẻ `Bug` (chấm đỏ) cho mọi case Fail.
4. **Cơ chế "Test tới đâu → Fix luôn tới đó" (Không dồn Bug sang Sprint 3):**
   - Tạm dời `VN-22` (tính năng upload media mới) xuống **Backlog** để `QT` hoàn thành CI/CD sớm ngày `22/12`, sau đó `QT` và `TQ` trực chiến **sửa ngay các Bug `Critical / High`** phát sinh trong Thứ 4–5 (`23–24/12`) để Tester **Retest đóng luôn trong Sprint 2**.
   - Các Bug `Medium / Low / cải thiện UX` được log đầy đủ trên Jira và đưa vào Backlog cho **Sprint 6** (không làm chậm tiến độ White-box ở Sprint 3).

---

## 3. Danh sách Task chính thức Sprint 2 (`VN-24` → `VN-32`)

| Mã Jira | Tiêu đề Task (Summary) | Epic | Assignee | Ngày BĐ → Hạn | Đầu ra bắt buộc (Evidence) |
|---|---|---|---|---|---|
| `VN-24` | `[CI] Thiết lập GitHub Actions tự động build React FE & Java BE trên PR và main` | Setup & CI/CD | Quân Trần (`QT`) | 19/12 → 22/12 | PR `.github/workflows/ci.yml` xanh CI + hiển thị Build trên Jira |
| `VN-25` | `[MONITOR][JIRA] Hoàn thiện Jira Dashboard Monitor & Automation tự động theo dõi PR/Deadline` | Setup & CI/CD | Trần Hữu Quyết (`TQ`) | 19/12 → 22/12 | Dashboard 4 biểu đồ + 2 Automation rules hoạt động |
| `VN-26` | `[DOCS][SRS] Rà soát, hoàn thiện SRS v2 (Final) chuẩn IEEE 830 & lập Test Plan tổng` | SRS & Documentation | Gia Nguyên (`TN`) *(phối hợp `CM`)* | 19/12 → 22/12 | PR cập nhật `docs/SRS.md` + `docs/TEST-PLAN.md` |
| `VN-27` | `[TEST][CAM] Thiết kế & chạy Full Black-box Test Case module Campaign, Category & Entry` | Campaign & Entries | Cường Trần Minh (`CM`) | 19/12 → 24/12 | PR bảng `TC-CAMPAIGN` (Pass/Fail) + Evidence + Bug ID (nếu Fail) |
| `VN-28` | `[TEST][VOTE] Thiết kế & chạy Full Black-box Test Case module Voting & Leaderboard` | Voting, Leaderboard & Admin | Gia Nguyên (`TN`) | 19/12 → 24/12 | PR bảng `TC-VOTING` (Pass/Fail) + Evidence + Bug ID (nếu Fail) |
| `VN-29` | `[TEST][AUTH] Thiết kế & chạy Full Black-box Test Case module Auth & Profile` | Auth & Profile | phuthuan (`T`) | 19/12 → 24/12 | PR bảng `TC-AUTH` (Pass/Fail) + Evidence + Bug ID (nếu Fail) |
| `VN-30` | `[TEST][ORG] Thiết kế & chạy Full Black-box Test Case module Organization & Members` | Organization & Members | Trần Gia Thuận (`TT`) | 19/12 → 24/12 | PR bảng `TC-ORGANIZATION` (Pass/Fail) + Evidence + Bug ID (nếu Fail) |
| `VN-31` | `[TEST][ADMIN] Thiết kế & chạy Full Black-box Test Case module Public Discovery & Admin` | Voting, Leaderboard & Admin | Công Nguyễn Huy (`CH`) | 19/12 → 24/12 | PR bảng `TC-ADMIN-PUBLIC` (Pass/Fail) + Evidence + Bug ID (nếu Fail) |
| `VN-32` | `[REPORT] Tổng hợp Test Report Round 2, Weekly Meeting, merge sprint-2 → main & Weekly Report 2` | Setup & CI/CD | Trần Hữu Quyết (`TQ`) | 19/12 → 25/12 | PR merge `sprint-2` → `main` (`v1.1-round2`) + Báo cáo tuần 2 |

> *(Ghi chú: `VN-22` `[FEAT][CAMP] Thêm tính năng tạo media` đã được chuyển về Backlog để ưu tiên ổn định chất lượng và fix Bug ngay trong Sprint 2).*

---

## 4. Nhịp điều phối từng ngày (22/12 → 25/12)

| Thời điểm | Việc trọng tâm của team |
|---|---|
| **Thứ 3 (`22/12`)** | - `QT` chốt xong `VN-24` (CI/CD); `TQ` chốt `VN-25`; `TN` + `CM` chốt `VN-26`.<br>- 5 bạn Test (`CM, TN, T, TT, CH`) chuyển `VN-27..31` sang `In Progress`, chốt bảng Test Case và **chạy test ngay từ tối Thứ 3**. |
| **Thứ 4 (`23/12`)** | - Chạy thực thi Test Case đồng loạt; gặp Fail tạo ngay thẻ **`Bug` (chấm đỏ)** + `Link work item` vào thẻ Test.<br>- **`QT` + `TQ` bắt đầu nhận & sửa ngay các Bug `Critical / High`** vừa phát sinh. |
| **Thứ 5 (`24/12`)** | - Hạn chót hoàn thành chạy 100% Test Case (`VN-27..31`).<br>- Dev tiếp tục fix dứt điểm Bug `Critical / High`; Tester chạy **Retest** đóng luôn Bug sửa xong. |
| **Thứ 6 (`25/12`)** | - **Trước 18:00:** Mở PR vào `sprint-2`, dán ảnh Evidence vào Comment Jira & PR, Buddy (`QT↔T`, `CM↔TT`, `TN↔CH`) review chéo xong.<br>- **20:00:** Weekly Meeting, Mini-Vấn Đáp 7/7, chấm điểm [`grade_mems.md`](../evaluate/grade_mems.md), merge `sprint-2` → `main` (`v1.1-round2`), hoàn thành `VN-32`. |

---

## 5. Quy tắc Bug Triage nhanh cho Leader
- **Tạo Bug mới:** `Work Type = Bug` (chấm đỏ) | `Reporter` = Tester phát hiện | `Assignee` = Dev sửa (`QT`, `CM`, `TN`, `TQ`) | Đủ `Environment`, Steps, Expected/Actual, ảnh, `Link work item`.
- **Phân loại xử lý:**
  - `Highest / High` (sai nghiệp vụ, lỗi chức năng thật): **Sửa ngay trong Sprint 2** (hoặc chậm nhất đầu Sprint 3) → đúng `Reporter` Retest `PASS` mới đóng.
  - `Medium / Low` (thẩm mỹ UI, cải tiến UX nhỏ): Giữ trên Jira, đẩy xuống Backlog xử lý gọn ở **Sprint 6**.
