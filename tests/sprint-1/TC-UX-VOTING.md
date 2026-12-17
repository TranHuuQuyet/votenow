# Test Case: Voting & UX (Sprint 1)

## Thông tin tài liệu

| Trường thông tin | Nội dung |
|---|---|
| Dự án | VoteNow |
| Mã Jira | VN-23 |
| Sprint | Sprint 1 |
| Tên tài liệu | Bộ Test Case Voting & UX |
| Người viết | |
| Phiên bản | 1.0 |
| Trạng thái tài liệu | Bản nháp |
| Cập nhật lần cuối | |

## Tổng hợp

| Mã | Tiêu đề | Liên kết SRS | Kết quả |
|---|---|---|---|
| TC-01 | Visitor đăng nhập rồi vote | FR-AUTH-02, FR-VOTE-01, BR-03 | |
| TC-02 | Phiếu được giữ sau khi tải lại và đăng nhập lại | FR-VOTE-02, BR-07, BR-12 | |
| TC-03 | Không vote trùng | FR-VOTE-02, FR-VOTE-08, BR-01 | |
| TC-04 | Báo lỗi khi BE tắt | FR-AUTH-02, NFR-USE | |
| TC-05 | Nhận diện đúng vai trò | Mục 2.3, FR-ORG-05, BR-11 | |
| TC-06 | Admin xem dữ liệu quản trị | FR-ADMIN-02 | |
| TC-07 | Chuyển trạng thái chiến dịch | FR-CAM-06, FR-CAM-07, BR-14 | |

---

## TC-01: Dùng tài khoản Visitor để đăng nhập và vote bài thi

- **Liên kết SRS:** `FR-AUTH-02`, `FR-VOTE-01`, `FR-VOTE-07`, `BR-03`
- **Vai trò:** Visitor và Voter
- **Tiền điều kiện:** FE và BE chạy thành công; chiến dịch đang `Active`
- **Dữ liệu test:** Demo Voter, CT Innovation Awards 2026, Smart Campus Assistant

| # | Bước thực hiện | Kết quả mong đợi |
|---|---|---|
| 1 | Truy cập trang web | Thấy danh sách các cuộc thi có thể bình chọn |
| 2 | Bấm "View in to vote" | Thấy các bài dự thi, Visitor không vote được và được hướng dẫn đăng nhập để vote |
| 3 | Bấm "Sign in to vote" | Chuyển đến trang đăng nhập |
| 4 | Đăng nhập bằng Demo Voter | Quay lại đúng trang cuộc thi đang xem |
| 5 | Bấm vote bài thi | Vote thành công, có thông báo vote và số lượt vote của bài thi tăng thêm 1 |

- **Kết quả thực tế:**
- **Trạng thái:**
- **Bằng chứng:**

---

## TC-02: Phiếu vẫn được ghi nhận sau khi tải lại trang và đăng nhập lại

- **Liên kết SRS:** `FR-VOTE-02`, `FR-VOTE-06`, `FR-VOTE-07`, `BR-07`, `BR-12`
- **Vai trò:** Voter
- **Tiền điều kiện:** FE và BE chạy thành công; tài khoản Demo Voter chưa vote bài Smart Campus Assistant
- **Dữ liệu test:** Demo Voter, CT Innovation Awards 2026, Smart Campus Assistant

| # | Bước thực hiện | Kết quả mong đợi |
|---|---|---|
| 1 | Đăng nhập bằng Demo Voter | Đăng nhập thành công |
| 2 | Mở cuộc thi CT Innovation Awards 2026 | Thấy bài Smart Campus Assistant có nút Vote |
| 3 | Bấm vote bài thi | Vote thành công và có thông báo vote |
| 4 | Ấn F5 để tải lại trang web | Vẫn hiện nhãn Voted và tổng số vote giữ nguyên |
| 5 | Sign out tài khoản Demo Voter rồi Sign in lại | Vẫn hiện nhãn Voted và tổng số vote giữ nguyên |

- **Kết quả thực tế:**
- **Trạng thái:**
- **Bằng chứng:**

---

## TC-03: Không cho phép vote cùng 1 bài thi 2 lần

- **Liên kết SRS:** `FR-VOTE-02`, `FR-VOTE-08`, `BR-01`, `BR-08`, `BR-09`
- **Vai trò:** Voter
- **Tiền điều kiện:** FE và BE chạy thành công
- **Dữ liệu test:** Demo Voter, CT Innovation Awards 2026, Smart Campus Assistant

| # | Bước thực hiện | Kết quả mong đợi |
|---|---|---|
| 1 | Đăng nhập bằng Demo Voter | Đăng nhập thành công |
| 2 | Mở cuộc thi CT Innovation Awards 2026 | Thấy bài Smart Campus Assistant có nút Vote |
| 3 | Bấm vote bài thi | Vote thành công và có thông báo vote |
| 4 | Ấn F5 để tải lại trang web | Hiện nhãn Voted, nút Vote không còn bấm được |
| 5 | Gửi lại request vote cho bài thi qua API/tab khác | Backend từ chối với lỗi trùng bình chọn |

- **Kết quả thực tế:**
- **Trạng thái:**
- **Bằng chứng:**

---

## TC-04: Thông báo lỗi khi đăng nhập lúc BE không hoạt động

- **Liên kết SRS:** `FR-AUTH-02`, `NFR-USE`
- **Vai trò:** Visitor
- **Tiền điều kiện:** FE chạy thành công, đang ở vai trò Visitor
- **Dữ liệu test:** Demo Voter

| # | Bước thực hiện | Kết quả mong đợi |
|---|---|---|
| 1 | Mở trang Sign in | Trang hiển thị |
| 2 | Tắt BE (Ctrl+C ở terminal chạy BE), không F5 trang | Trang vẫn hiển thị |
| 3 | Sign in bằng tài khoản Demo Voter | Có thông báo lỗi dễ hiểu, không treo web hoặc trắng trang |
| 4 | Bật lại BE, F5 trang | Đăng nhập thành công |

- **Kết quả thực tế:**
- **Trạng thái:**
- **Bằng chứng:**

---

## TC-05: Trang web nhận diện đúng vai trò người dùng

- **Liên kết SRS:** Mục `2.3`, `FR-ORG-03`, `FR-ORG-04`, `FR-ORG-05`, `BR-11`
- **Vai trò:** Voter, Organizer, Owner
- **Tiền điều kiện:** FE và BE chạy thành công, đã đăng xuất
- **Dữ liệu test:** Demo Voter, Organizer, Owner, CT Tech Club

| # | Bước thực hiện | Kết quả mong đợi |
|---|---|---|
| 1 | Mở trang web | Hiển thị thành công, có nút Sign In |
| 2 | Sign in bằng Demo Voter | Menu hiện vai trò Voter |
| 3 | Sign out, sign in bằng Organizer, mở Organizations | CT Tech Club hiện vai trò Organizer; không có quyền sửa Org/quản lý thành viên |
| 4 | Sign out, sign in bằng Owner, mở Organizations | CT Tech Club hiện vai trò Owner; có quyền quản lý Org và thành viên |

- **Kết quả thực tế:**
- **Trạng thái:**
- **Bằng chứng:**

---

## TC-06: Admin xem được dữ liệu ở các tab quản trị

- **Liên kết SRS:** `FR-ADMIN-02`
- **Vai trò:** Platform Admin
- **Tiền điều kiện:** FE và BE chạy thành công, đã đăng xuất
- **Dữ liệu test:** Demo Admin

| # | Bước thực hiện | Kết quả mong đợi |
|---|---|---|
| 1 | Sign in bằng Demo Admin | Đăng nhập thành công |
| 2 | Vào trang Admin, mở tab Campaigns | Hiện danh sách chiến dịch |
| 3 | Mở tab Users | Hiện danh sách user |
| 4 | Mở tab Organizations | Hiện danh sách tổ chức |
| 5 | Mở tab Audit Logs | Hiện nhật ký hệ thống |

- **Kết quả thực tế:**
- **Trạng thái:**
- **Bằng chứng:**

---

## TC-07: Chuyển trạng thái chiến dịch có xác nhận

- **Liên kết SRS:** `FR-CAM-06`, `FR-CAM-07`, `FR-ADMIN-01`, Mục `4.2`, `BR-14`, `NFR-USE`
- **Vai trò:** Organizer
- **Tiền điều kiện:** Đăng nhập bằng Demo Organizer thuộc CT Tech Club, có ít nhất 1 bài thi ở trạng thái Published
- **Dữ liệu test:** Demo Organizer, CT Tech Club, chiến dịch nháp tự tạo

| # | Bước thực hiện | Kết quả mong đợi |
|---|---|---|
| 1 | Sign in tài khoản Demo Organizer | Sign in thành công |
| 2 | Mở tổ chức CT Tech Club | Truy cập trang quản lý chiến dịch thành công |
| 3 | Tạo chiến dịch nháp và 1 bài thi `Published` | Tạo thành công |
| 4 | Bấm Publish chiến dịch | Chiến dịch chuyển sang `Active` |
| 5 | Bấm End chiến dịch | Chiến dịch chuyển sang Ended |
| 6 | Bấm Archive chiến dịch | Chiến dịch chuyển sang `Archived` |

- **Kết quả thực tế:**
- **Trạng thái:**
- **Bằng chứng:**
