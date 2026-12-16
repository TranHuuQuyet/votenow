# MẪU BẢNG TEST CASE & REGRESSION REPORT (VOTENOW / LET'SVOTE)

> **Hướng dẫn sử dụng:**
> - Mỗi thành viên quản lý bảng Test Case của module mình phụ trách (lưu trong thư mục `tests/sprint-X/` dưới dạng `.md` hoặc `.xlsx`/`.csv`).
> - Mỗi Test Case phải ghi rõ **Kỹ thuật thiết kế kiểm thử** (`EP`, `BVA`, `DT`, `ST`, `SEC`, `CONC`, `COMP`...) để dễ dàng trả lời khi giảng viên vấn đáp.
> - **Ảnh chụp minh chứng (Evidence):** Dán trực tiếp (`Ctrl+V`) vào **Comment trên thẻ Jira (`VN-XX`)** và mục **4. Evidence trong Pull Request** (KHÔNG commit file ảnh chụp màn hình vào Git).

---

## 1. Bảng Test Case mẫu (Ví dụ thực tế cho VoteNow)

| TC_ID | Module | SRS / BR Ref | Kỹ thuật thiết kế | Tên Test Case | Tiền điều kiện (Precondition) | Dữ liệu đầu vào (Test Data) | Các bước thực hiện (Steps) | Kết quả mong đợi (Expected Result) | Kết quả thực tế (Actual Result) | Trạng thái (Status) | Bug ID | Bằng chứng (Evidence) |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| `TC-AUTH-001` | Auth | `FR-AUTH-01` | EP (Valid) | Đăng ký tài khoản mới với email và mật khẩu hợp lệ | Email chưa tồn tại trong hệ thống | `email`: `newvoter@test.local`<br>`password`: `ValidPass123!` | 1. Mở trang `/register`<br>2. Nhập email và mật khẩu<br>3. Nhấn nút Register | Trả về thông báo gửi link xác thực thành công, tài khoản tạo ở trạng thái `PENDING_VERIFICATION` và Mailpit nhận được email xác thực | *(Điền sau khi chạy)* | `Not Run` | - | *(Link/ảnh trên Jira)* |
| `TC-AUTH-002` | Auth | `FR-AUTH-05`, `BR-04` | DT | Tài khoản bị vô hiệu hóa (`SUSPENDED`) không thể đăng nhập | Tài khoản `banned@test.local` đang ở trạng thái `SUSPENDED` | `email`: `banned@test.local`<br>`password`: `ValidPass123!` | 1. Mở trang `/login`<br>2. Nhập thông tin tài khoản bị khóa<br>3. Nhấn Sign In | Trả về `403 Forbidden` (`ACCOUNT_SUSPENDED`), hiển thị thông báo tài khoản bị khóa, không cấp token | *(Điền sau khi chạy)* | `Not Run` | - | *(Link/ảnh trên Jira)* |
| `TC-CAM-001` | Campaign | `FR-CAM-07`, `BR-14` | ST | Không thể tiếp tục (Resume) chiến dịch đã quá `EndAt` | Chiến dịch ở trạng thái `PAUSED` và `EndAt <= UTC now` | `campaignId`: `<id>`<br>Role: `OWNER` | 1. Đăng nhập tài khoản Owner<br>2. Gọi API / bấm nút Resume chiến dịch | Hệ thống từ chối mở lại `ACTIVE`, trả về `409 Conflict` (`CAMPAIGN_ENDED`) và chuyển trạng thái sang `ENDED` | *(Điền sau khi chạy)* | `Not Run` | - | *(Link/ảnh trên Jira)* |
| `TC-VOTE-001` | Voting | `FR-VOTE-04`, `BR-05` | BVA (Biên thời gian) | Bình chọn thất bại đúng tại thời điểm `now == EndAt` | Chiến dịch `ACTIVE`, bài dự thi `PUBLISHED`, Voter đã đăng nhập | `StartAt`: `10:00 UTC`<br>`EndAt`: `12:00 UTC`<br>`now`: `12:00:00 UTC` | 1. Gửi request bình chọn đúng mốc `EndAt` | Từ chối bình chọn (`StartAt <= now < EndAt`), trả về `409 Conflict` (`CAMPAIGN_NOT_OPEN`), DB không thêm bản ghi | *(Điền sau khi chạy)* | `Not Run` | - | *(Link/ảnh trên Jira)* |
| `TC-VOTE-002` | Voting | `FR-VOTE-08`, `BR-01`, `BR-09` | CONC | Gửi 2 request bình chọn trùng lặp đồng thời cho cùng 1 bài dự thi | Chiến dịch `ACTIVE`, Voter chưa vote bài dự thi `E1` | 2 request vote gửi song song cùng `userId` và `entryId = E1` | 1. Gửi đồng thời 2 request giống nhau<br>2. Kiểm tra response và bảng `votes` trong DB | Đúng **1 request thành công (`201`)**, **1 request bị từ chối (`409 VOTE_ALREADY_EXISTS`)**. DB chỉ lưu duy nhất 1 bản ghi | *(Điền sau khi chạy)* | `Not Run` | - | *(Link/ảnh trên Jira)* |
| `TC-ORG-001` | Org / Security | `FR-ORG-05`, `FR-ADMIN-03`, `BR-11` | SEC | Thành viên tổ chức A không thể truy cập dữ liệu quản trị của tổ chức B | User A là Owner của Org A; Org B tồn tại độc lập | Token của User A gọi `GET /api/v1/orgs/{orgB_id}/campaigns` | 1. Lấy JWT token của User A<br>2. Gửi API truy cập tài nguyên quản trị của Org B trên Postman | Trả về `403 Forbidden` (`ORG_ACCESS_DENIED`), không rò rỉ dữ liệu của Org B | *(Điền sau khi chạy)* | `Not Run` | - | *(Link/ảnh trên Jira)* |

---

## 2. Bảng theo dõi Regression Testing qua từng Round

> **Bắt buộc theo yêu cầu môn học:** Tại mỗi Round (khi merge `sprint-X` vào `main`), phải chạy lại **toàn bộ Test Case cũ + Test Case mới** và cập nhật bảng kết quả tương ứng.

| Round / Version | Ngày chạy | Commit / Tag trên `main` | Tổng số TC (Cũ + Mới) | PASS | FAIL | BLOCKED | Tỉ lệ Pass (%) | Số Bug mới phát hiện | Số Bug đã đóng | Người xác nhận (Leader) |
|---|---|---|---|---|---|---|---|---|---|---|
| `Round 1 (v1.0)` | YYYY-MM-DD | `v1.0-round1` | 0 | 0 | 0 | 0 | 0% | 0 | 0 | Trần Hữu Quyết |
| `Round 2 (v1.1)` | YYYY-MM-DD | `v1.1-round2` | 0 | 0 | 0 | 0 | 0% | 0 | 0 | Trần Hữu Quyết |
| `Round 3 (v1.2)` | YYYY-MM-DD | `v1.2-round3` | 0 | 0 | 0 | 0 | 0% | 0 | 0 | Trần Hữu Quyết |

---

## 3. Quy ước ký hiệu viết tắt (dùng thống nhất cả 7 thành viên)
- **TC_ID:** `TC-<MODULE>-<SỐ THỨ TỰ 3 CHỮ SỐ>` (vd: `TC-AUTH-001`, `TC-ORG-001`, `TC-CAM-001`, `TC-VOTE-001`, `TC-ADMIN-001`).
- **Status:** `Not Run` | `PASS` | `FAIL` | `BLOCKED` | `Retest PASS`.
- **Kỹ thuật thiết kế:**
  - `EP`: Equivalence Partitioning (Phân hoạch tương đương)
  - `BVA`: Boundary Value Analysis (Phân tích giá trị biên)
  - `DT`: Decision Table (Bảng quyết định)
  - `ST`: State Transition (Chuyển đổi trạng thái)
  - `SEC`: Security / Authorization (Phân quyền & Bảo mật)
  - `CONC`: Concurrency / Race Condition (Kiểm thử đồng thời)
  - `COMP`: Compatibility / UI Responsive (Tương thích trình duyệt & thiết bị)
