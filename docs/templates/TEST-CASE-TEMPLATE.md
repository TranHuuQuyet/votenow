# MẪU TEST CASE CHUẨN NHÓM — CT TEAM (VOTENOW / LET'SVOTE)

> **Quy tắc bắt buộc từ Sprint 2 (7/7 thành viên áp dụng thống nhất):**
> 1. **Nơi lưu file Test Case (`.xlsx`):** Copy từ `docs/templates/TEST-CASE-TEMPLATE.xlsx` ra đúng 1 file Master theo module trong `tests/blackbox/TC-<MODULE>.xlsx` (**KHÔNG nhúng ảnh chụp màn hình vào bên trong file Excel đẩy lên Git** để giữ repo nhẹ), đồng thời upload bản `.xlsx` lên Google Drive chung (`01_Test_Cases/`) để cả nhóm và giảng viên mở xem trực tiếp trên web.
> 2. **1 Test Case = 1 Kịch bản = 1 Kết quả duy nhất (`PASS` / `FAIL` / `BLOCKED` / `Not Run` / `Retest PASS`):** Tuyệt đối **không gộp** nhiều bộ dữ liệu trái ngược (A, B, C, D) vào chung 1 Test Case.
> 3. **Quy ước mã `TC_ID` cố định theo 5 module:**
>    - Auth & Profile: `TC-AUTH-001`, `TC-AUTH-002`, ... (`tests/blackbox/TC-AUTH.xlsx`)
>    - Organization & Members: `TC-ORG-001`, `TC-ORG-002`, ... (`tests/blackbox/TC-ORGANIZATION.xlsx`)
>    - Campaign, Category & Entry: `TC-CAM-001`, `TC-CAM-002`, ... (`tests/blackbox/TC-CAMPAIGN.xlsx`)
>    - Voting & Leaderboard: `TC-VOTE-001`, `TC-VOTE-002`, ... (`tests/blackbox/TC-VOTING.xlsx`)
>    - Public Discovery & Platform Admin: `TC-ADMIN-001`, `TC-ADMIN-002`, ... (`tests/blackbox/TC-ADMIN-PUBLIC.xlsx`)
> 4. **Quy ước kỹ thuật thiết kế:** `EP` (Phân hoạch tương đương) | `BVA` (Giá trị biên) | `DT` (Bảng quyết định) | `ST` (Chuyển trạng thái) | `SEC` (Phân quyền/Bảo mật) | `CONC` (Đồng thời) | `COMP` (Tương thích/UI).
> 5. **Kho Bằng chứng (Evidence) trên Google Drive chung:** https://drive.google.com/drive/folders/1rhzXPIgbKoydqiFlbULA5HilbemFBfEQ
>    - **Với Test Task (`VN-XX`):** Upload toàn bộ ảnh minh chứng vào đúng thư mục `02_Evidence/Round_X/VN-XX_<Module>/` trên Google Drive → dán **link thư mục đó** + 1 dòng tổng kết (`Executed / PASS / FAIL / Bug ID`) vào **Comment thẻ Jira** và **mục 4 của Pull Request** (KHÔNG commit ảnh vào Git, KHÔNG nhúng hàng chục ảnh vào file Excel).
>    - **Với thẻ Bug (`VN-YY`):** Vẫn dán **trực tiếp 1–2 ảnh lỗi** lên thẻ Bug trên Jira để Dev nhìn thấy ngay khi sửa.

---

## PHẦN 1: THÔNG TIN CHUNG & BẢNG TỔNG HỢP KẾT QUẢ (SUMMARY)

- **Module:** `<Tên Module>` | **Mã Jira:** `VN-XX` | **Người thực hiện (Tester):** `<Họ tên>`
- **Môi trường / Phiên bản kiểm thử:** `Local (React :5173 + Java :8080)` | **Sprint / Round:** `Sprint 2 / Round 2`
- **Tổng số TC:** `2` | **PASS:** `1` | **FAIL:** `1` | **BLOCKED:** `0` | **Not Run:** `0`

| TC_ID | Tên Test Case | Tham chiếu SRS | Kỹ thuật | Priority | Trạng thái | Bug ID |
|---|---|---|---|---|---|---|
| `TC-AUTH-001` | Đăng ký tài khoản mới hợp lệ và nhận email xác thực | `FR-AUTH-01` | `EP` | High | `PASS` | - |
| `TC-VOTE-001` | Bình chọn thất bại đúng tại mốc biên `now == EndAt` | `FR-VOTE-04`, `BR-05` | `BVA` | Critical | `FAIL` | `VN-XX` |

---

## PHẦN 2: CHI TIẾT TỪNG TEST CASE (CHUẨN IEEE 829 / ISTQB)

*(Copy khối mẫu dưới đây cho mỗi Test Case — giữ nguyên đầy đủ tất cả các trường)*

### `TC-AUTH-001` — Đăng ký tài khoản mới hợp lệ và nhận email xác thực
- **Tham chiếu SRS / BR:** `FR-AUTH-01`
- **Kỹ thuật thiết kế:** `EP` (Phân hoạch tương đương — lớp hợp lệ)
- **Mức độ ưu tiên (Priority):** `High` (`Critical` | `High` | `Medium` | `Low`)
- **Mục tiêu kiểm tra:** Đảm bảo người dùng mới đăng ký thành công với email và mật khẩu đúng quy tắc; hệ thống tạo tài khoản ở trạng thái `PENDING_VERIFICATION` và gửi email xác minh qua Mailpit.
- **Tiền điều kiện (Precondition):** Chưa đăng nhập; email `newvoter01@votenow.local` chưa tồn tại trong DB; dịch vụ Mailpit (`localhost:8025`) đang chạy.
- **Dữ liệu đầu vào (Test Data):**
  - `email`: `newvoter01@votenow.local`
  - `displayName`: `New Voter`
  - `password`: `ValidPass123!` (13 ký tự, thuộc khoảng `8–64`)
- **Các bước thực hiện (Steps):**
  1. Mở trang `/register`.
  2. Nhập `email`, `displayName`, `password` theo dữ liệu đầu vào.
  3. Nhấn nút **Register**.
  4. Mở Mailpit (`http://localhost:8025`) kiểm tra hộp thư đến.
- **Kết quả mong đợi (Expected Result):**
  - API `POST /api/v1/auth/register` trả về `201 Created` (hoặc `200`) kèm thông báo yêu cầu kiểm tra email xác thực.
  - Mailpit nhận được email chứa liên kết `/verify-email?token=...` có hiệu lực 24 giờ.
- **Kết quả thực tế (Actual Result):** Trả về thông báo gửi link xác thực thành công; Mailpit nhận được email xác thực đúng tài khoản `newvoter01@votenow.local`.
- **Trạng thái (Status):** `PASS` *(chỉ chọn 1 trong: `Not Run` | `PASS` | `FAIL` | `BLOCKED` | `Retest PASS`)*
- **Bug ID (Nếu FAIL):** `-`
- **Tester & Ngày chạy:** `Trần Gia Thuận (T)` — `2026-12-23` (Round 2)
- **Bằng chứng (Evidence):** Đính kèm ảnh `TC-AUTH-001` tại Comment Jira `VN-29` & PR `#...`

---

### `TC-VOTE-001` — Bình chọn thất bại đúng tại mốc biên `now == EndAt`
- **Tham chiếu SRS / BR:** `FR-VOTE-04`, `BR-05`
- **Kỹ thuật thiết kế:** `BVA` (Phân tích giá trị biên thời gian UTC)
- **Mức độ ưu tiên (Priority):** `Critical`
- **Mục tiêu kiểm tra:** Đảm bảo đúng thời điểm kết thúc chiến dịch (`now == EndAt`), hệ thống từ chối lượt bình chọn mới ngay lập tức (`StartAt <= now < EndAt`).
- **Tiền điều kiện (Precondition):** Tài khoản `voter@votenow.local` đã đăng nhập (`ACTIVE`); chiến dịch có `EndAt = 2026-12-23T12:00:00Z`; bài dự thi `E1` đang `PUBLISHED`.
- **Dữ liệu đầu vào (Test Data):**
  - `entryId`: `<id của E1>`
  - `now_UTC`: `2026-12-23T12:00:00Z` (`now == EndAt`)
- **Các bước thực hiện (Steps):**
  1. Đợi hoặc thiết lập mốc `EndAt` trùng thời điểm gửi request.
  2. Gửi request `POST /api/v1/votes` với `entryId` của `E1`.
  3. Kiểm tra HTTP response và số lượt vote của `E1`.
- **Kết quả mong đợi (Expected Result):**
  - Trả về `409 Conflict` (`CAMPAIGN_NOT_OPEN`).
  - Tổng lượt vote của `E1` không đổi, bảng `votes` không sinh thêm bản ghi mới.
- **Kết quả thực tế (Actual Result):** *(Ví dụ khi gặp lỗi)* API vẫn trả về `201 Created`, số vote tăng thêm 1.
- **Trạng thái (Status):** `FAIL`
- **Bug ID (Nếu FAIL):** `VN-XX` *(Đã link vào thẻ Test Task trên Jira)*
- **Tester & Ngày chạy:** `Gia Nguyên (TN)` — `2026-12-23` (Round 2)
- **Bằng chứng (Evidence):** Đính kèm ảnh Postman & DB tại Comment Jira `VN-28` & Bug `VN-XX`

---

## PHẦN 3: BẢNG THEO DÕI REGRESSION TESTING QUA TỪNG ROUND

> Tại mỗi Round (khi merge `sprint-X` vào `main`), bắt buộc chạy lại **toàn bộ Test Case cũ + Test Case mới** và cập nhật bảng dưới đây vào `docs/report_weekly/TEST-REPORT-ROUND-X.md`.

| Round / Version | Ngày chạy | Commit / Tag trên `main` | Tổng số TC (Cũ + Mới) | PASS | FAIL | BLOCKED | Tỉ lệ Pass (%) | Số Bug mới | Số Bug đã đóng | Người xác nhận (Leader) |
|---|---|---|---|---|---|---|---|---|---|---|
| `Round 1 (v1.0)` | 2026-12-18 | `v1.0-round1` | *(Draft)* | - | - | - | - | 0 | 0 | Trần Hữu Quyết |
| `Round 2 (v1.1)` | YYYY-MM-DD | `v1.1-round2` | 0 | 0 | 0 | 0 | 0% | 0 | 0 | Trần Hữu Quyết |
| `Round 3 (v1.2)` | YYYY-MM-DD | `v1.2-round3` | 0 | 0 | 0 | 0 | 0% | 0 | 0 | Trần Hữu Quyết |
