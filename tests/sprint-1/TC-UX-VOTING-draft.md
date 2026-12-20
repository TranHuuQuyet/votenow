# BẢNG TEST CASE & REGRESSION REPORT — VOTING & UX (SPRINT 1)

> **Thông tin tài liệu:**
> - **Dự án:** VoteNow (Let'sVote)
> - **Mã Jira:** `VN-23`
> - **Sprint:** `Sprint 1`
> - **Tên tài liệu:** Bộ Test Case Voting & UX
> - **Ảnh chụp minh chứng (Evidence):** Dán trực tiếp (`Ctrl+V`) vào **Comment trên thẻ Jira (`VN-23`)** và mục **4. Evidence trong Pull Request** (KHÔNG commit file ảnh chụp màn hình vào Git).

---

## 1. Bảng Test Case (Sprint 1 — Voting & UX)

| TC_ID | Module | SRS / BR Ref | Kỹ thuật thiết kế | Tên Test Case | Tiền điều kiện (Precondition) | Dữ liệu đầu vào (Test Data) | Các bước thực hiện (Steps) | Kết quả mong đợi (Expected Result) | Kết quả thực tế (Actual Result) | Trạng thái (Status) | Bug ID | Bằng chứng (Evidence) |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| `TC-01` | Voting / Auth | `FR-AUTH-02`, `FR-VOTE-01`, `FR-VOTE-07`, `BR-03` | `ST` | Dùng tài khoản Visitor để đăng nhập và vote bài thi | FE và BE chạy thành công; chiến dịch đang `Active` (Vai trò: Visitor và Voter) | Demo Voter, CT Innovation Awards 2026, Smart Campus Assistant | 1. Truy cập trang web<br>2. Bấm "View in to vote"<br>4. Bấm "Sign in to vote"<br>4. Đăng nhập bằng Demo Voter<br>5. Bấm vote bài thi | 1. Thấy danh sách các cuộc thi có thể bình chọn<br>2. Thấy các bài dự thi, Visitor không vote được và được hướng dẫn đăng nhập để vote<br>3. Chuyển đến trang đăng nhập<br>4. Quay lại đúng trang cuộc thi đang xem<br>5. Vote thành công, có thông báo vote và số lượt vote của bài thi tăng thêm 1 | *(Điền sau khi chạy)* | `Not Run` | - | *(Link/ảnh trên Jira)* |
| `TC-02` | Voting | `FR-VOTE-02`, `FR-VOTE-06`, `FR-VOTE-07`, `BR-07`, `BR-12` | `ST` | Phiếu vẫn được ghi nhận sau khi tải lại trang và đăng nhập lại | FE và BE chạy thành công; tài khoản Demo Voter chưa vote bài Smart Campus Assistant (Vai trò: Voter) | Demo Voter, CT Innovation Awards 2026, Smart Campus Assistant | 1. Đăng nhập bằng Demo Voter<br>2. Mở cuộc thi CT Innovation Awards 2026<br>3. Bấm vote bài thi<br>4. Ấn F5 để tải lại trang web<br>5. Sign out tài khoản Demo Voter rồi Sign in lại | 1. Đăng nhập thành công<br>2. Thấy bài Smart Campus Assistant có nút Vote<br>3. Vote thành công và có thông báo vote<br>4. Vẫn hiện nhãn Voted và tổng số vote giữ nguyên<br>5. Vẫn hiện nhãn Voted và tổng số vote giữ nguyên | *(Điền sau khi chạy)* | `Not Run` | - | *(Link/ảnh trên Jira)* |
| `TC-03` | Voting | `FR-VOTE-02`, `FR-VOTE-08`, `BR-01`, `BR-08`, `BR-09` | `EP` (Invalid) | Không cho phép vote cùng 1 bài thi 2 lần | FE và BE chạy thành công (Vai trò: Voter) | Demo Voter, CT Innovation Awards 2026, Smart Campus Assistant | 1. Đăng nhập bằng Demo Voter<br>2. Mở cuộc thi CT Innovation Awards 2026<br>3. Bấm vote bài thi<br>4. Ấn F5 để tải lại trang web<br>5. Gửi lại request vote cho bài thi qua API/tab khác | 1. Đăng nhập thành công<br>2. Thấy bài Smart Campus Assistant có nút Vote<br>3. Vote thành công và có thông báo vote<br>4. Hiện nhãn Voted, nút Vote không còn bấm được<br>5. Backend từ chối với lỗi trùng bình chọn | *(Điền sau khi chạy)* | `Not Run` | - | *(Link/ảnh trên Jira)* |
| `TC-04` | Auth / UX | `FR-AUTH-02`, `NFR-USE` | `DT` | Thông báo lỗi khi đăng nhập lúc BE không hoạt động | FE chạy thành công, đang ở vai trò Visitor | Demo Voter | 1. Mở trang Sign in<br>2. Tắt BE (Ctrl+C ở terminal chạy BE), không F5 trang<br>3. Sign in bằng tài khoản Demo Voter<br>4. Bật lại BE, F5 trang | 1. Trang hiển thị<br>2. Trang vẫn hiển thị<br>3. Có thông báo lỗi dễ hiểu, không treo web hoặc trắng trang<br>4. Đăng nhập thành công | *(Điền sau khi chạy)* | `Not Run` | - | *(Link/ảnh trên Jira)* |
| `TC-05` | Organization / Security | Mục `2.3`, `FR-ORG-03`, `FR-ORG-04`, `FR-ORG-05`, `BR-11` | `SEC` | Trang web nhận diện đúng vai trò người dùng | FE và BE chạy thành công, đã đăng xuất (Vai trò: Voter, Organizer, Owner) | Demo Voter, Organizer, Owner, CT Tech Club | 1. Mở trang web<br>2. Sign in bằng Demo Voter<br>3. Sign out, sign in bằng Organizer, mở Organizations<br>4. Sign out, sign in bằng Owner, mở Organizations | 1. Hiển thị thành công, có nút Sign In<br>2. Menu hiện vai trò Voter<br>3. CT Tech Club hiện vai trò Organizer; không có quyền sửa Org/quản lý thành viên<br>4. CT Tech Club hiện vai trò Owner; có quyền quản lý Org và thành viên | *(Điền sau khi chạy)* | `Not Run` | - | *(Link/ảnh trên Jira)* |
| `TC-06` | Admin | `FR-ADMIN-02` | `SEC` | Admin xem được dữ liệu ở các tab quản trị | FE và BE chạy thành công, đã đăng xuất (Vai trò: Platform Admin) | Demo Admin | 1. Sign in bằng Demo Admin<br>2. Vào trang Admin, mở tab Campaigns<br>3. Mở tab Users<br>4. Mở tab Organizations<br>5. Mở tab Audit Logs | 1. Đăng nhập thành công<br>2. Hiện danh sách chiến dịch<br>3. Hiện danh sách user<br>4. Hiện danh sách tổ chức<br>5. Hiện nhật ký hệ thống | *(Điền sau khi chạy)* | `Not Run` | - | *(Link/ảnh trên Jira)* |
| `TC-07` | Campaign | `FR-CAM-06`, `FR-CAM-07`, `FR-ADMIN-01`, Mục `4.2`, `BR-14`, `NFR-USE` | `ST` | Chuyển trạng thái chiến dịch có xác nhận | Đăng nhập bằng Demo Organizer thuộc CT Tech Club, có ít nhất 1 bài thi ở trạng thái Published (Vai trò: Organizer) | Demo Organizer, CT Tech Club, chiến dịch nháp tự tạo | 1. Sign in tài khoản Demo Organizer<br>2. Mở tổ chức CT Tech Club<br>3. Tạo chiến dịch nháp và 1 bài thi `Published`<br>4. Bấm Publish chiến dịch<br>5. Bấm End chiến dịch<br>6. Bấm Archive chiến dịch | 1. Sign in thành công<br>2. Truy cập trang quản lý chiến dịch thành công<br>3. Tạo thành công<br>4. Chiến dịch chuyển sang `Active`<br>5. Chiến dịch chuyển sang Ended<br>6. Chiến dịch chuyển sang `Archived` | *(Điền sau khi chạy)* | `Not Run` | - | *(Link/ảnh trên Jira)* |

---

## 2. Bảng theo dõi Regression Testing qua từng Round

> **Bắt buộc theo yêu cầu môn học:** Tại mỗi Round (khi merge `sprint-X` vào `main`), phải chạy lại **toàn bộ Test Case cũ + Test Case mới** và cập nhật bảng kết quả tương ứng.

| Round / Version | Ngày chạy | Commit / Tag trên `main` | Tổng số TC (Cũ + Mới) | PASS | FAIL | BLOCKED | Tỉ lệ Pass (%) | Số Bug mới phát hiện | Số Bug đã đóng | Người xác nhận (Leader) |
|---|---|---|---|---|---|---|---|---|---|---|
| `Round 1 (v1.0)` | YYYY-MM-DD | `v1.0-round1` | 7 | 0 | 0 | 0 | 0% | 0 | 0 | Trần Hữu Quyết |

---

## 3. Quy ước ký hiệu viết tắt
- **Status:** `Not Run` | `PASS` | `FAIL` | `BLOCKED` | `Retest PASS`.
- **Kỹ thuật thiết kế:**
  - `EP`: Equivalence Partitioning (Phân hoạch tương đương)
  - `BVA`: Boundary Value Analysis (Phân tích giá trị biên)
  - `DT`: Decision Table (Bảng quyết định)
  - `ST`: State Transition (Chuyển đổi trạng thái)
  - `SEC`: Security / Authorization (Phân quyền & Bảo mật)
  - `CONC`: Concurrency / Race Condition (Kiểm thử đồng thời)
  - `COMP`: Compatibility / UI Responsive (Tương thích trình duyệt & thiết bị)
