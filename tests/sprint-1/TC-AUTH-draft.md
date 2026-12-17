# TEST CASE — MODULE AUTH (VN-18 / SPRINT 1)

> **Phạm vi:** `FR-AUTH-01` (Đăng ký), `FR-AUTH-02` (Đăng nhập), `FR-AUTH-04` (Đổi mật khẩu), `NFR-SEC` (Giới hạn đăng nhập sai).  
> **Kỹ thuật thiết kế áp dụng:** `EP` (Phân hoạch tương đương) & `BVA` (Phân tích giá trị biên).

---

### TC-AUTH-001 — Đăng ký tài khoản mới hợp lệ và gửi liên kết xác minh email
- **Mã số:** `TC-AUTH-001` — Đăng ký tài khoản mới hợp lệ và gửi liên kết xác minh email
- **Module / Tham chiếu SRS:** Auth (`FR-AUTH-01`)
- **Kỹ thuật thiết kế:** `EP` (Phân hoạch tương đương — dữ liệu hợp lệ)
- **Mục đích kiểm tra:** Đảm bảo khách truy cập có thể đăng ký tài khoản mới khi nhập email và mật khẩu hợp lệ; hệ thống tạo tài khoản ở trạng thái `PendingVerification` và gửi liên kết xác minh có hiệu lực 24 giờ.
- **Điều kiện ban đầu:** Người dùng chưa đăng nhập; email `newvoter01@votenow.local` chưa tồn tại trong hệ thống; dịch vụ gửi email (Mailpit/SMTP local) đang hoạt động.
- **Dữ liệu nhập vào:**
  - Ô Email (bắt buộc, đúng định dạng, tối đa 254 ký tự): `"newvoter01@votenow.local"`
  - Ô Password (bắt buộc, 8–64 ký tự): `"ValidPass123"` (12 ký tự, nằm trong khoảng 8–64 ký tự)
- **Các bước thực hiện:**
  1. Mở trang đăng ký `/register`.
  2. Nhập Email và Password theo dữ liệu đầu vào ở trên.
  3. Bấm nút **Register** để gửi yêu cầu đăng ký.
  4. Kiểm tra thông báo trên giao diện và hộp thư đến trên Mailpit.
- **Kết quả mong muốn:** Hệ thống trả về thành công (`201 Created`), hiển thị thông báo yêu cầu kiểm tra email để xác minh tài khoản; tài khoản mới được tạo ở trạng thái `PendingVerification` (mật khẩu được băm, không lưu dạng rõ); Mailpit nhận được email chứa liên kết xác minh dùng 1 lần có hiệu lực 24 giờ.

---

### TC-AUTH-002 — Đăng ký thất bại khi email sai định dạng
- **Mã số:** `TC-AUTH-002` — Đăng ký thất bại khi email sai định dạng
- **Module / Tham chiếu SRS:** Auth (`FR-AUTH-01`, Mục 3.1)
- **Kỹ thuật thiết kế:** `EP` (Phân hoạch tương đương — dữ liệu không hợp lệ)
- **Mục đích kiểm tra:** Đảm bảo Backend kiểm tra cấu trúc email và từ chối đăng ký nếu email không đúng định dạng chuẩn.
- **Điều kiện ban đầu:** Người dùng chưa đăng nhập; đang ở trang đăng ký `/register`.
- **Dữ liệu nhập vào:**
  - Ô Email (sai định dạng, thiếu ký tự `@`): `"newvoter01.votenow.local"`
  - Ô Password (8–64 ký tự): `"ValidPass123"` (12 ký tự, hợp lệ)
- **Các bước thực hiện:**
  1. Mở trang đăng ký `/register`.
  2. Nhập Email sai định dạng và Password hợp lệ như trên.
  3. Bấm nút **Register** (hoặc gửi request trực tiếp qua Postman nếu trình duyệt chặn validate HTML5).
- **Kết quả mong muốn:** Hệ thống từ chối tạo tài khoản (`400 Bad Request`), hiển thị thông báo lỗi định dạng email gắn với trường Email; không có bản ghi tài khoản hoặc token xác minh nào được tạo trong cơ sở dữ liệu.

---

### TC-AUTH-003 — Đăng ký thất bại khi mật khẩu dài 7 ký tự (dưới biên tối thiểu)
- **Mã số:** `TC-AUTH-003` — Đăng ký thất bại khi mật khẩu dài 7 ký tự (dưới biên tối thiểu)
- **Module / Tham chiếu SRS:** Auth (`FR-AUTH-01`, Mục 3.1)
- **Kỹ thuật thiết kế:** `BVA` (Phân tích giá trị biên — biên dưới - 1: `7 < 8`)
- **Mục đích kiểm tra:** Đảm bảo hệ thống từ chối mật khẩu có độ dài nhỏ hơn giới hạn tối thiểu 8 ký tự theo chính sách mật khẩu.
- **Điều kiện ban đầu:** Người dùng chưa đăng nhập; email `newvoter02@votenow.local` chưa tồn tại trong hệ thống.
- **Dữ liệu nhập vào:**
  - Ô Email (hợp lệ): `"newvoter02@votenow.local"`
  - Ô Password (8–64 ký tự): `"Pass123"` (7 ký tự — dưới biên tối thiểu 1 ký tự)
- **Các bước thực hiện:**
  1. Mở trang đăng ký `/register`.
  2. Nhập Email hợp lệ và Password 7 ký tự như trên.
  3. Bấm nút **Register** (hoặc gửi request qua Postman để kiểm tra trực tiếp Backend).
- **Kết quả mong muốn:** Backend từ chối yêu cầu (`400 Bad Request`), trả về thông báo lỗi vi phạm chính sách độ dài mật khẩu (tối thiểu 8 ký tự); không tạo tài khoản mới trong hệ thống.

---

### TC-AUTH-004 — Đăng ký thất bại khi mật khẩu dài 65 ký tự (vượt biên tối đa)
- **Mã số:** `TC-AUTH-004` — Đăng ký thất bại khi mật khẩu dài 65 ký tự (vượt biên tối đa)
- **Module / Tham chiếu SRS:** Auth (`FR-AUTH-01`, Mục 3.1)
- **Kỹ thuật thiết kế:** `BVA` (Phân tích giá trị biên — biên trên + 1: `65 > 64`)
- **Mục đích kiểm tra:** Đảm bảo hệ thống từ chối mật khẩu vượt quá giới hạn tối đa 64 ký tự theo chính sách mật khẩu.
- **Điều kiện ban đầu:** Người dùng chưa đăng nhập; email `newvoter03@votenow.local` chưa tồn tại trong hệ thống.
- **Dữ liệu nhập vào:**
  - Ô Email (hợp lệ): `"newvoter03@votenow.local"`
  - Ô Password (8–64 ký tự): `"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa1"` (65 ký tự — vượt biên tối đa 1 ký tự)
- **Các bước thực hiện:**
  1. Mở trang đăng ký `/register`.
  2. Nhập Email hợp lệ và Password 65 ký tự như trên.
  3. Bấm nút **Register** (hoặc gửi request qua Postman).
- **Kết quả mong muốn:** Backend từ chối yêu cầu (`400 Bad Request`), trả về thông báo lỗi vi phạm chính sách độ dài mật khẩu (tối đa 64 ký tự); không tạo tài khoản mới trong hệ thống.

---

### TC-AUTH-005 — Đăng nhập thành công với tài khoản đã xác minh và đang hoạt động
- **Mã số:** `TC-AUTH-005` — Đăng nhập thành công với tài khoản đã xác minh và đang hoạt động
- **Module / Tham chiếu SRS:** Auth (`FR-AUTH-02`, `BR-04`)
- **Kỹ thuật thiết kế:** `EP` (Phân hoạch tương đương — dữ liệu & trạng thái tài khoản hợp lệ)
- **Mục đích kiểm tra:** Đảm bảo người dùng có tài khoản đã xác minh email và đang ở trạng thái hoạt động có thể đăng nhập thành công và nhận phiên xác thực hợp lệ.
- **Điều kiện ban đầu:** Người dùng chưa đăng nhập; tài khoản demo `voter@votenow.local` đã xác minh email và ở trạng thái `ACTIVE`.
- **Dữ liệu nhập vào:**
  - Ô Email: `"voter@votenow.local"`
  - Ô Password: `"Voter@123456"`
- **Các bước thực hiện:**
  1. Mở trang đăng nhập `/login`.
  2. Nhập Email và Password của tài khoản demo như trên.
  3. Bấm nút **Sign In / Đăng nhập**.
- **Kết quả mong muốn:** Backend trả về `200 OK` và tạo phiên xác thực (token/cookie hợp lệ) gắn với tài khoản `voter@votenow.local`; giao diện chuyển hướng vào trang chính và hiển thị trạng thái đã đăng nhập.

---

### TC-AUTH-006 — Đăng nhập thất bại khi tài khoản chưa xác minh email (`PendingVerification`)
- **Mã số:** `TC-AUTH-006` — Đăng nhập thất bại khi tài khoản chưa xác minh email (`PendingVerification`)
- **Module / Tham chiếu SRS:** Auth (`FR-AUTH-02`, Mục 3.1)
- **Kỹ thuật thiết kế:** `EP` (Phân hoạch tương đương — trạng thái tài khoản chưa kích hoạt)
- **Mục đích kiểm tra:** Đảm bảo tài khoản mới đăng ký nhưng chưa xác minh email không thể đăng nhập vào hệ thống và có thể yêu cầu gửi lại liên kết xác minh.
- **Điều kiện ban đầu:** Tài khoản `newvoter01@votenow.local` (từ `TC-AUTH-001`) vừa được tạo, chưa bấm liên kết xác minh nên đang ở trạng thái `PendingVerification`.
- **Dữ liệu nhập vào:**
  - Ô Email: `"newvoter01@votenow.local"`
  - Ô Password: `"ValidPass123"` (đúng mật khẩu đã đăng ký)
- **Các bước thực hiện:**
  1. Mở trang đăng nhập `/login`.
  2. Nhập Email và Password của tài khoản chưa xác minh.
  3. Bấm nút **Sign In / Đăng nhập**.
- **Kết quả mong muốn:** Backend từ chối đăng nhập (không cấp phiên xác thực/token), thông báo tài khoản chưa xác minh email và cho phép người dùng yêu cầu gửi lại liên kết xác minh.

---

### TC-AUTH-007 — Đổi mật khẩu thành công khi mật khẩu mới dài đúng 8 ký tự (biên dưới hợp lệ)
- **Mã số:** `TC-AUTH-007` — Đổi mật khẩu thành công khi mật khẩu mới dài đúng 8 ký tự (biên dưới hợp lệ)
- **Module / Tham chiếu SRS:** Auth (`FR-AUTH-04`)
- **Kỹ thuật thiết kế:** `BVA` (Phân tích giá trị biên — tại biên dưới hợp lệ: `8` ký tự)
- **Mục đích kiểm tra:** Đảm bảo người dùng đã đăng nhập có thể đổi mật khẩu thành công khi mật khẩu hiện tại đúng và mật khẩu mới đạt đúng độ dài tối thiểu 8 ký tự (khác mật khẩu cũ), đồng thời vô hiệu hóa các phiên đăng nhập khác.
- **Điều kiện ban đầu:** Tài khoản kiểm thử (ví dụ tài khoản vừa xác minh ở `TC-AUTH-001` hoặc tài khoản test riêng) đang hoạt động và đã đăng nhập thành công (có thể mở thêm 1 phiên đăng nhập ở trình duyệt khác để kiểm tra việc thu hồi phiên).
- **Dữ liệu nhập vào:**
  - Ô Current Password: `"ValidPass123"` (đúng mật khẩu hiện tại)
  - Ô New Password (8–64 ký tự, khác mật khẩu cũ): `"NewPass8"` (đúng 8 ký tự)
- **Các bước thực hiện:**
  1. Đăng nhập vào tài khoản kiểm thử và mở trang Hồ sơ / Đổi mật khẩu.
  2. Nhập mật khẩu hiện tại đúng và mật khẩu mới dài đúng 8 ký tự như trên.
  3. Bấm nút xác nhận Đổi mật khẩu.
  4. Thử đăng xuất và đăng nhập lại bằng mật khẩu mới `"NewPass8"` (và kiểm tra phiên ở trình duyệt khác).
- **Kết quả mong muốn:** Hệ thống trả về `200 OK` và thông báo đổi mật khẩu thành công; mật khẩu mới có hiệu lực khi đăng nhập lại; các phiên đăng nhập khác của tài khoản bị vô hiệu hóa.

---

### TC-AUTH-008 — Đổi mật khẩu thất bại khi mật khẩu mới trùng với mật khẩu hiện tại
- **Mã số:** `TC-AUTH-008` — Đổi mật khẩu thất bại khi mật khẩu mới trùng với mật khẩu hiện tại
- **Module / Tham chiếu SRS:** Auth (`FR-AUTH-04`)
- **Kỹ thuật thiết kế:** `EP` (Phân hoạch tương đương — mật khẩu mới không hợp lệ vì trùng mật khẩu cũ)
- **Mục đích kiểm tra:** Đảm bảo hệ thống từ chối thao tác đổi mật khẩu nếu mật khẩu mới giống hệt mật khẩu hiện tại.
- **Điều kiện ban đầu:** Tài khoản `voter@votenow.local` (mật khẩu `Voter@123456`, trạng thái `ACTIVE`) đã đăng nhập thành công.
- **Dữ liệu nhập vào:**
  - Ô Current Password: `"Voter@123456"`
  - Ô New Password (8–64 ký tự, phải khác mật khẩu hiện tại): `"Voter@123456"` (trùng mật khẩu hiện tại)
- **Các bước thực hiện:**
  1. Đăng nhập bằng `voter@votenow.local` / `Voter@123456`.
  2. Mở trang Hồ sơ / Đổi mật khẩu.
  3. Nhập cả Current Password và New Password đều là `"Voter@123456"`.
  4. Bấm nút xác nhận Đổi mật khẩu.
- **Kết quả mong muốn:** Backend từ chối yêu cầu (`400 Bad Request`), hiển thị thông báo lỗi tại trường mật khẩu mới (mật khẩu mới không được giống mật khẩu hiện tại) và giữ nguyên mật khẩu cũ.

---

### TC-AUTH-009 — Đổi mật khẩu thất bại khi nhập sai mật khẩu hiện tại
- **Mã số:** `TC-AUTH-009` — Đổi mật khẩu thất bại khi nhập sai mật khẩu hiện tại
- **Module / Tham chiếu SRS:** Auth (`FR-AUTH-04`)
- **Kỹ thuật thiết kế:** `EP` (Phân hoạch tương đương — mật khẩu hiện tại không đúng)
- **Mục đích kiểm tra:** Đảm bảo hệ thống từ chối đổi mật khẩu khi người dùng nhập sai mật khẩu hiện tại nhằm bảo vệ tài khoản.
- **Điều kiện ban đầu:** Tài khoản `voter@votenow.local` (mật khẩu `Voter@123456`, trạng thái `ACTIVE`) đã đăng nhập thành công.
- **Dữ liệu nhập vào:**
  - Ô Current Password: `"WrongCurrent123"` (sai so với mật khẩu hiện tại)
  - Ô New Password (8–64 ký tự): `"NewValidPass123"` (15 ký tự, hợp lệ)
- **Các bước thực hiện:**
  1. Đăng nhập bằng `voter@votenow.local` / `Voter@123456`.
  2. Mở trang Hồ sơ / Đổi mật khẩu.
  3. Nhập `Current Password` sai và `New Password` hợp lệ như trên.
  4. Bấm nút xác nhận Đổi mật khẩu.
- **Kết quả mong muốn:** Backend từ chối yêu cầu (`400 Bad Request` hoặc `401/403` theo quy định API), thông báo mật khẩu hiện tại không đúng và giữ nguyên mật khẩu cũ `"Voter@123456"`.

---

### TC-AUTH-010 — Chặn đăng nhập khi nhập sai mật khẩu vượt ngưỡng 5 lần trong 15 phút
- **Mã số:** `TC-AUTH-010` — Chặn đăng nhập khi nhập sai mật khẩu vượt ngưỡng 5 lần trong 15 phút
- **Module / Tham chiếu SRS:** Auth (`FR-AUTH-02`, `NFR-SEC`)
- **Kỹ thuật thiết kế:** `BVA` (Phân tích giá trị biên — vượt biên giới hạn: lần thứ `6 > 5` lần thất bại trong 15 phút)
- **Mục đích kiểm tra:** Đảm bảo API đăng nhập áp dụng giới hạn tần suất (rate limit) tối đa 5 lần đăng nhập thất bại trên mỗi tài khoản trong 15 phút để chống tấn công dò mật khẩu.
- **Điều kiện ban đầu:** Tài khoản kiểm thử đang ở trạng thái `ACTIVE` và chưa có lần đăng nhập sai nào trong 15 phút gần nhất.
- **Dữ liệu nhập vào:**
  - Ô Email: `"newvoter01@votenow.local"` (hoặc tài khoản test riêng đã xác minh)
  - Ô Password (lần 1 đến lần 5): `"WrongPass123"`
  - Ô Password (lần 6 trong vòng 15 phút): `"ValidPass123"` (hoặc `"WrongPass123"`)
- **Các bước thực hiện:**
  1. Mở trang đăng nhập `/login` (hoặc dùng Postman gọi API đăng nhập).
  2. Gửi yêu cầu đăng nhập sai mật khẩu liên tiếp **5 lần** cho cùng email trên.
  3. Ngay sau đó (vẫn trong vòng 15 phút), tiếp tục gửi yêu cầu đăng nhập **lần thứ 6** (kể cả nhập đúng mật khẩu).
- **Kết quả mong muốn:** 5 lần đầu hệ thống từ chối đăng nhập với thông báo sai thông tin chung; từ lần thứ 6 trong vòng 15 phút, hệ thống chặn yêu cầu (`429 Too Many Requests` hoặc thông báo giới hạn số lần thử), nêu rõ lý do giới hạn tần suất và không cấp phiên đăng nhập.