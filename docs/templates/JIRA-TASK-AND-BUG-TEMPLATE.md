# MẪU MÔ TẢ JIRA TASK & BUG REPORT (VOTENOW / LET'SVOTE)

> **Quy tắc bắt buộc:** Không tạo Jira Task/Bug chỉ có mỗi tiêu đề (Title). Copy đúng mẫu tương ứng bên dưới dán vào phần **Description** của Jira.

---

## 1. Mẫu Jira Task Chung (Dev / SRS / Setup / Postman)

**Title format:** `[<PHÂN LOẠI>][<MODULE>] <Hành động cụ thể>`
*Ví dụ:* `[DOCS][SRS] Nâng cấp đặc tả Use Case và Business Rules cho module Campaign`

```markdown
### 1. Mục tiêu (Objective)
- Mô tả rõ công việc cần hoàn thành và liên kết với yêu cầu nào trong SRS (vd: FR-CAM-01..07).

### 2. Chi tiết công việc (Scope of Work)
- [ ] Việc 1: ...
- [ ] Việc 2: ...
- [ ] Việc 3: ...

### 3. Tiêu chí hoàn thành (Acceptance Criteria)
- [ ] Đáp ứng đúng yêu cầu trong SRS mục ...
- [ ] Commit lên nhánh `sprint-X-VN-XX-...` có gắn đúng Task ID `[VN-XX]`.
- [ ] Đã được Reviewer/Leader duyệt và merge vào `sprint-X`.

### 4. Đầu ra đính kèm (Deliverables / Evidence)
- Link PR / Commit: <dán link GitHub>
- Kho Google Drive chung (Test Cases & Evidence): https://drive.google.com/drive/folders/1rhzXPIgbKoydqiFlbULA5HilbemFBfEQ
- Ảnh minh chứng (Evidence): upload vào đúng thư mục trên Google Drive rồi dán link thư mục vào Comment Jira và mục 4 của PR.
```

---

## 2. Mẫu Jira Task Thiết kế & Thực thi Test Case (Bắt buộc đủ 4 mục)

**Title format:** `[TEST][<MODULE>] Thiết kế & thực thi Test Case cho <Chức năng>`
*Ví dụ:* `[TEST][VOTE] Thiết kế & thực thi Test Case bình chọn bài dự thi (BR-01..BR-09)`

```markdown
### 1. Phạm vi kiểm thử (Test Scope)
- Chức năng / Luồng: ...
- Tham chiếu SRS: `FR-VOTE-01..08`, `BR-01..09`
- Kỹ thuật thiết kế áp dụng: (vd: EP, BVA, Decision Table, State Transition)

### 2. Đầu ra Test Case (Test Case Output)
- File tóm tắt trên GitHub: `tests/blackbox/TC-<MODULE>.md` (theo mẫu `docs/templates/TEST-CASE-TEMPLATE.md`)
- File Excel đầy đủ (Bảng TC + tab ảnh minh chứng) trên Google Drive (`Round_X/TC-<MODULE>.xlsx`): https://drive.google.com/drive/folders/1rhzXPIgbKoydqiFlbULA5HilbemFBfEQ
- Tổng số Test Case thiết kế: <số lượng>

### 3. Cách thực thi (Execution Guide)
- Môi trường chạy: Local (`React http://localhost:5173` + `Java API http://localhost:8080`)
- Công cụ sử dụng: Trình duyệt Chrome (Manual UI) / Postman Collection (`postman/...`) / Automation script
- Dữ liệu & Tài khoản test: `voter@votenow.local / Voter@123456` (từ seed data)
- Phiên bản / Round kiểm thử: `sprint-X` / `Round X`

### 4. Kết quả thực thi (Execution Result)
- Tổng số đã chạy (Executed): `X/Y` | **PASS:** ... | **FAIL:** ... | **BLOCKED:** ... | **Retest PASS:** ...
- Bằng chứng (Evidence): dán **link file `Round_X/TC-<MODULE>.xlsx` trên Google Drive** + 1 dòng tóm tắt kết quả vào **Comment thẻ Jira** & mục 4 PR.
- Danh sách Bug sinh ra (nếu có case FAIL):
  - `[VN-XX]` <Tên bug 1> (từ TC-VOTE-004)
```

---

## 3. Mẫu Jira Bug Report (Bắt buộc sinh ra khi có Test Case FAIL)

**Title format:** `[BUG][<MODULE>] <Mô tả ngắn lỗi xảy ra khi làm gì>`
*Ví dụ:* `[BUG][VOTE] Hệ thống vẫn cho phép bình chọn sau khi chiến dịch đã chuyển sang trạng thái Paused`

**Các trường Jira cần điền:**
- **Work Type:** `Bug` (icon đỏ)
- **Reporter:** Người test phát hiện lỗi
- **Assignee:** Dev phụ trách sửa lỗi
- **Environment:** OS / Trình duyệt / Local FE+BE / Commit hash
- **Priority:** `Highest` / `High` / `Medium` / `Low`
- **Linked Work Items:** Link `is caused by` / `relates to` tới `Test Task` tương ứng

```markdown
### 1. Thông tin liên kết (Traceability)
- Test Task ID: `VN-XX`
- Test Case ID bị Fail: `TC-VOTE-005`
- Tham chiếu SRS / Business Rule vi phạm: `FR-VOTE-04`, `BR-05`
- Round / Version phát hiện: `Round 2` (Commit hash: `<7 ký tự commit>`)

### 2. Các bước tái hiện lỗi (Steps to Reproduce)
1. Đăng nhập tài khoản Owner, chuyển chiến dịch từ `ACTIVE` sang `PAUSED`.
2. Đăng nhập tài khoản Voter (`voter@votenow.local`).
3. Mở trang chi tiết bài dự thi hoặc gọi API `POST /api/v1/votes`.
4. Bấm nút **Vote** (hoặc gửi request).

### 3. Kết quả mong đợi (Expected Result)
- Hệ thống từ chối lượt bình chọn, trả về HTTP `409 Conflict` (`CAMPAIGN_NOT_OPEN`), không tạo bản ghi mới trong DB.

### 4. Kết quả thực tế (Actual Result)
- Hệ thống trả về HTTP `201 Created`, số lượt bình chọn tăng thêm 1 trong cơ sở dữ liệu.

### 5. Bằng chứng (Evidence)
- Dán **trực tiếp 1–2 ảnh chụp màn hình lỗi / Response Postman / Log lỗi Backend** vào ngay thẻ Bug này (Description hoặc Attachments) để Dev nhìn thấy và tái hiện ngay.

### 6. Xác nhận sau khi sửa (Retest — Dành cho Reporter sau khi Dev fix)
- Commit fix: `[VN-YY] fix: ...`
- Kết quả Retest: `Retest PASS` / `FAIL` (Ngày retest: YYYY-MM-DD)
```
