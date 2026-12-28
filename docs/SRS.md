
# ĐẶC TẢ YÊU CẦU PHẦN MỀM (SRS) — VoteNow

| Thông tin            | Nội dung                                   |
| -------------------- | ------------------------------------------ |
| Tên dự án            | VoteNow — Online Voting & Contest Platform |
| Mã tài liệu          | SRS-VOTENOW                                |
| Phiên bản sản phẩm   | MVP v1                                     |
| Nhóm thực hiện       | CT TEAM                                    |
| Ngày cập nhật        | 23/12/2026                                 |
| Tiêu chuẩn tham khảo | IEEE 830-1998                              |

<a id="intro"></a>

## 1. Giới thiệu (Introduction)

### 1.1. Mục đích tài liệu

Tài liệu đặc tả yêu cầu phần mềm (Software Requirements Specification – SRS) mô tả các yêu cầu chức năng, quy tắc nghiệp vụ, quy tắc kiểm tra dữ liệu và yêu cầu phi chức năng của hệ thống VoteNow.

Tài liệu được sử dụng làm cơ sở cho các hoạt động phát triển, thiết kế test case, kiểm thử, quản lý lỗi và nghiệm thu sản phẩm.

Đối tượng sử dụng gồm Developer, Tester, Project Leader và các bên liên quan.

### 1.2. Phạm vi sản phẩm (Scope)

VoteNow là nền tảng bình chọn trực tuyến cho phép các tổ chức tạo và quản lý cuộc thi, công bố bài dự thi, thu thập lượt bình chọn có xác thực và hiển thị bảng xếp hạng.

VoteNow thay thế quy trình tổ chức thi qua biểu mẫu, bảng tính và mạng xã hội bằng một hệ thống tập trung để bảo toàn dữ liệu và hỗ trợ kiểm toán.

#### 1.2.1. Trong phạm vi (In Scope)

- Đăng ký, xác minh email, đăng nhập, đăng xuất và quản lý hồ sơ cá nhân.
- Khám phá chiến dịch công khai, xem chi tiết chiến dịch và danh mục, tìm kiếm và lọc bài dự thi.
- Quản lý tổ chức, thành viên, phân quyền và xem thống kê tổng hợp.
- Quản lý vòng đời chiến dịch, danh mục và bài dự thi.
- Bình chọn có xác thực và kiểm soát bình chọn trùng.
- Hiển thị bảng xếp hạng theo cấu hình của chiến dịch.
- Quản trị tài khoản, tra cứu tài nguyên và nhật ký kiểm toán.
- Kiểm soát giới hạn đăng nhập và gửi bình chọn.

#### 1.2.2. Ngoài phạm vi (Out of Scope)

- Thanh toán, gói dịch vụ và lập hóa đơn.
- Bình chọn ẩn danh, chỉnh sửa, hủy hoặc chuyển nhượng phiếu.
- Cập nhật kết quả thời gian thực qua WebSocket.
- Ứng dụng di động native trên Android và iOS.
- Xác minh danh tính nâng cao (eKYC) hoặc giới hạn mỗi người ngoài đời chỉ có một tài khoản.
- Kiến trúc Microservices, Redis và event streaming.
- Phân quyền tùy chỉnh phức tạp và gửi lời mời tham gia tổ chức qua email.

### 1.3. Thuật ngữ và từ viết tắt

|Thuật ngữ|Ý nghĩa|
|---|---|
|SRS|Tài liệu đặc tả yêu cầu phần mềm|
|FR|Functional Requirement — Yêu cầu chức năng|
|NFR|Non-functional Requirement — Yêu cầu phi chức năng|
|BR|Business Rule — Quy tắc nghiệp vụ|
|MVP|Minimum Viable Product — Phiên bản sản phẩm khả dụng tối thiểu|
|Organization|Tổ chức quản lý các chiến dịch|
|Campaign|Chiến dịch hoặc cuộc thi bình chọn|
|Category|Danh mục phân loại bài dự thi|
|Entry (Submission)|Bài dự thi thuộc một chiến dịch|
|Vote|Lượt bình chọn của người dùng|
|Leaderboard|Bảng xếp hạng kết quả bình chọn|
|JWT|JSON Web Token — Token phục vụ xác thực|
|UTC|Coordinated Universal Time — Chuẩn thời gian dùng để xử lý và lưu trữ dữ liệu|
|Audit Log|Nhật ký ghi nhận các thao tác quản trị|
|Rate Limit|Giới hạn số lượng yêu cầu trong một khoảng thời gian|
|Mailpit|Công cụ nhận và kiểm tra email trong môi trường local|

### 1.4. Tài liệu tham khảo

- IEEE Std 830-1998 — Recommended Practice for Software Requirements Specifications.

### 1.5. Cấu trúc tài liệu

|Mục|Nội dung|
|---|---|
|[1. Giới thiệu](#intro)|Phạm vi, thuật ngữ và tài liệu tham khảo|
|[2. Mô tả tổng thể](#overview)|Kiến trúc, tác nhân, môi trường và [sơ đồ Use Case](#usecase)|
|[3. Yêu cầu chức năng](#functions)|[Kiểm tra dữ liệu](#validation) · [Tài khoản](#auth) · [Tổ chức](#org) · [Quản trị](#admin) · [Chiến dịch](#campaign) · [Bình chọn](#vote)|
|[4. Nghiệp vụ và chất lượng](#rules)|[Quy tắc nghiệp vụ](#br) · [Trạng thái chiến dịch](#states) · [Yêu cầu phi chức năng](#nfr)|

---

<a id="overview"></a>

## 2. Mô tả tổng thể (Overall Description)

### 2.1. Bối cảnh và kiến trúc hệ thống

VoteNow được xây dựng theo mô hình Client–Server với Backend sử dụng kiến trúc Modular Monolith.

|Thành phần|Công nghệ|Chức năng|
|---|---|---|
|Frontend|React 19, TypeScript, Vite|Hiển thị giao diện và tiếp nhận thao tác người dùng|
|Backend|Java 21, Spring Boot|Xử lý nghiệp vụ, xác thực và cung cấp REST API|
|Database|PostgreSQL 16|Lưu trữ và đảm bảo tính toàn vẹn dữ liệu|
|Authentication|JWT, Bearer Token|Xác thực và kiểm soát truy cập|
|Email Service|SMTP, Mailpit|Nhận email xác minh trong môi trường local|
|Infrastructure|Docker Compose|Khởi tạo các dịch vụ hỗ trợ|

Trình duyệt gửi yêu cầu qua Frontend React. Frontend gọi REST API của Backend bằng JSON qua HTTPS. Backend xác thực, kiểm tra quyền, thực thi quy tắc nghiệp vụ và truy cập PostgreSQL. Trình duyệt không kết nối trực tiếp đến cơ sở dữ liệu.

### 2.2. Các chức năng chính

|Module|Chức năng|
|---|---|
|Auth & Profile|Đăng ký, xác minh email, đăng nhập, đăng xuất và quản lý hồ sơ|
|Organization & Members|Quản lý tổ chức, thành viên và vai trò|
|Khám phá công khai|Xem chiến dịch và danh mục, tìm kiếm và lọc bài dự thi|
|Campaign|Quản lý cấu hình và vòng đời chiến dịch|
|Category & Entry|Quản lý danh mục và bài dự thi|
|Voting|Ghi nhận và kiểm soát lượt bình chọn|
|Leaderboard|Tính toán và hiển thị kết quả|
|Platform Admin|Quản lý tài khoản, tài nguyên và nhật ký hệ thống|

### 2.3. Đặc điểm người dùng và tác nhân

|Tác nhân|Quyền hạn|
|---|---|
|Visitor|Xem nội dung công khai, đăng ký, xác minh email và đăng nhập|
|Voter|Quản lý hồ sơ, bình chọn, xem lịch sử bình chọn và bảng xếp hạng|
|Owner|Quản lý tổ chức, thành viên, chiến dịch và bài dự thi|
|Organizer|Quản lý chiến dịch, danh mục, bài dự thi và xem thống kê theo quyền|
|Platform Admin|Quản lý tài khoản, tra cứu tài nguyên và nhật ký toàn nền tảng|
|Mailpit|Nhận email xác minh trong môi trường kiểm thử|

Một tài khoản có thể vừa là Voter vừa là thành viên của nhiều tổ chức với các vai trò khác nhau. Quyền quản trị nền tảng và quyền quản trị tổ chức được kiểm tra độc lập.

### 2.4. Môi trường vận hành

Người dùng truy cập trên máy tính hoặc thiết bị di động bằng trình duyệt hỗ trợ JavaScript và HTTPS. Máy chủ chạy Backend Java và phục vụ Frontend React. Môi trường phát triển, kiểm thử và vận hành có cấu hình riêng. Các thông tin bí mật được cung cấp qua cấu hình môi trường.

|Dịch vụ|Địa chỉ mặc định trong môi trường local|
|---|---|
|Frontend|`http://localhost:5173`|
|Backend|`http://localhost:8080`|
|PostgreSQL|`localhost:5432`|
|Mailpit SMTP|`localhost:1025`|
|Mailpit Web UI|`http://localhost:8025`|
|Swagger UI|`http://localhost:8080/swagger-ui.html`|
|Health Check|`http://localhost:8080/api/health`|

### 2.5. Giả định và phụ thuộc

- Người dùng có kết nối mạng và trình duyệt tương thích.
- Backend và PostgreSQL hoạt động ổn định.
- Dịch vụ gửi email hoạt động và người dùng truy cập được hộp thư đã đăng ký.
- Thời gian nghiệp vụ được xử lý và lưu trữ theo UTC.
- PostgreSQL hỗ trợ giao dịch và ràng buộc duy nhất.
- Người dùng chịu trách nhiệm bảo vệ thông tin đăng nhập.

### 2.6. Ràng buộc hệ thống

- Phiên bản MVP sử dụng kiến trúc Modular Monolith. Backend Java được chia thành các mô-đun theo nghiệp vụ và triển khai như một ứng dụng thống nhất.
- Backend chịu trách nhiệm kiểm tra dữ liệu, xác thực, phân quyền và thực thi các quy tắc nghiệp vụ. Frontend chỉ hỗ trợ nhập liệu, tương tác và hiển thị kết quả.
- Người dùng phải đăng nhập để bình chọn. Mỗi người dùng chỉ được bình chọn một lần cho mỗi bài dự thi.
- Lượt bình chọn đã ghi nhận không được sửa, hủy hoặc chuyển nhượng trong MVP.
- Thời gian xử lý bình chọn phải dựa trên thời gian UTC do Backend xác định.
- Các thao tác thay đổi dữ liệu liên quan phải đảm bảo tính nhất quán của giao dịch.
- Thông tin xác thực và cấu hình bí mật không được công khai trong mã nguồn.

<a id="usecase"></a>

### 2.7. Sơ đồ Use Case tổng quát

**Khám phá, tài khoản và bình chọn**

```mermaid
flowchart LR
    G["Visitor"] --- Browse
    V["Voter"] --- Browse
    subgraph Public["VoteNow · Chức năng công khai"]
        Browse(["Xem chiến dịch và danh mục, tìm và lọc bài dự thi"])
        Board(["Xem bảng xếp hạng theo quyền"])
    end
    subgraph Account["VoteNow · Tài khoản"]
        Register(["Đăng ký"])
        Verify(["Xác minh email"])
        Resend(["Gửi lại email xác minh"])
        Login(["Đăng nhập"])
        Logout(["Đăng xuất"])
        Profile(["Quản lý hồ sơ và đổi mật khẩu"])
        Vote(["Bình chọn và xem lịch sử"])
        Create(["Tạo tổ chức"])
    end
    G --- Board
    G --- Register
    G --- Verify
    G --- Resend
    G --- Login
    V --- Board
    V --- Logout
    V --- Profile
    V --- Vote
    V --- Create
    Register --- Mail["SMTP / Mailpit khi kiểm thử"]
    Resend --- Mail
```

**Quản lý tổ chức và quản trị nền tảng**

```mermaid
flowchart LR
    O["Owner"] --- Info
    R["Organizer"] --- Manage
    A["Platform Admin"] --- Lookup
    subgraph Org["VoteNow · Tổ chức"]
        Info(["Cập nhật tổ chức"])
        Members(["Quản lý thành viên và vai trò"])
        Manage(["Quản lý chiến dịch"])
        Content(["Quản lý danh mục và bài dự thi"])
        Stats(["Xem thống kê"])
    end
    subgraph Admin["VoteNow · Quản trị nền tảng"]
        Lookup(["Tra cứu người dùng, tổ chức và chiến dịch"])
        Status(["Đình chỉ hoặc kích hoạt tài khoản"])
        Logs(["Tra cứu nhật ký kiểm toán"])
    end
    O --- Members
    O --- Manage
    O --- Content
    O --- Stats
    R --- Content
    R --- Stats
    A --- Status
    A --- Logs
```

<a id="functions"></a>

## 3. Yêu cầu chức năng (Functional Requirements)

<a id="validation"></a>

### 3.1. Quy tắc kiểm tra dữ liệu (Validation Rules)

Backend phải kiểm tra dữ liệu trước khi thực hiện thao tác nghiệp vụ. Các yêu cầu không hợp lệ phải được từ chối và trả về thông báo lỗi phù hợp. Lỗi phải gắn với trường hoặc thao tác tương ứng. Hệ thống không lưu một phần thay đổi.

Các trường văn bản bắt buộc được loại bỏ khoảng trắng đầu và cuối, không được để trống hoặc chứa ký tự điều khiển. Mô tả tùy chọn để trống được chuyển thành `null`. Mật khẩu được giữ nguyên khoảng trắng.

#### 3.1.1. Auth & Profile

|Trường dữ liệu|Bắt buộc|Quy tắc|
|---|---|---|
|`email`|Có|Tối đa 254 ký tự, đúng định dạng email, trim và chuyển thành chữ thường|
|`password` khi đăng ký|Có|8–64 ký tự, không tự động trim|
|`password` khi đăng nhập|Có|Không được null hoặc là chuỗi rỗng|
|`displayName` khi đăng ký|Không|Nếu cung cấp giá trị không rỗng, dài 2–100 ký tự sau khi loại bỏ khoảng trắng đầu và cuối|
|`displayName` khi cập nhật|Có|2–100 ký tự sau khi loại bỏ khoảng trắng đầu và cuối|
|`currentPassword`|Có|Phải khớp mật khẩu hiện tại|
|`newPassword`|Có|8–64 ký tự và khác mật khẩu hiện tại|
|`token` xác minh|Có|Khớp tài khoản, chưa sử dụng, chưa bị vô hiệu hóa và chưa hết hạn|

Nếu không nhập tên hiển thị khi đăng ký, hệ thống tự tạo tên từ email.

**Regex kiểm tra email**

```text
^[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$
```

#### 3.1.2. Organization & Members

|Trường dữ liệu|Bắt buộc|Quy tắc|
|---|---|---|
|`name`|Có|2–100 ký tự sau khi loại bỏ khoảng trắng đầu và cuối|
|`description`|Không|Tối đa 1.000 ký tự|
|`role`|Có|`OWNER` hoặc `ORGANIZER`|
|`userId` hoặc `email`|Có khi thêm thành viên|Tham chiếu tài khoản đã tồn tại, hoạt động và được xác minh|

#### 3.1.3. Campaign

|Trường dữ liệu|Bắt buộc khi tạo|Quy tắc|
|---|---|---|
|`title`|Có|3–120 ký tự|
|`slug`|Có|1–80 ký tự, duy nhất trong Organization|
|`description`|Không|Tối đa 5.000 ký tự|
|`startAt`|Có|ISO 8601/RFC 3339 có `Z` hoặc độ lệch múi giờ|
|`endAt`|Có|ISO 8601/RFC 3339 có `Z` hoặc độ lệch múi giờ và phải sau `startAt`|
|`resultVisibility`|Không|`LIVE`, `AFTER_END`, `HIDDEN`. Mặc định `LIVE`|

#### 3.1.4. Category & Entry

|Đối tượng|Trường dữ liệu|Quy tắc|
|---|---|---|
|Category|`name`|Bắt buộc, 2–80 ký tự, duy nhất trong Campaign sau khi loại bỏ khoảng trắng đầu và cuối, không phân biệt hoa/thường|
|Category|`description`|Tối đa 500 ký tự|
|Category|`displayOrder`|Số nguyên không âm, mặc định 0|
|Entry|`title`|Bắt buộc, 3–150 ký tự|
|Entry|`slug`|Bắt buộc, 1–80 ký tự, duy nhất trong Campaign|
|Entry|`description`|Tối đa 5.000 ký tự|
|Entry|`mediaUrl`|Tối đa 2.048 ký tự, HTTPS và có host hợp lệ|
|Entry|`categoryId`|Tùy chọn, phải thuộc Campaign tương ứng nếu được cung cấp|

**Regex kiểm tra slug của Campaign và Entry**

```text
^[a-z0-9]+(?:-[a-z0-9]+)*$
```

Slug chỉ được chứa chữ thường ASCII, chữ số và dấu gạch nối. Không chấp nhận dấu gạch nối liên tiếp hoặc nằm ở đầu và cuối chuỗi.

#### 3.1.5. Voting, Admin và quy tắc dùng chung

|Trường dữ liệu|Quy tắc|
|---|---|
|`entryId`|Bắt buộc khi bình chọn, tham chiếu Entry tồn tại|
|`campaignId`|Nếu cung cấp khi bình chọn, phải khớp Campaign của Entry|
|`userId`|Nếu cung cấp khi bình chọn, phải khớp người dùng đang xác thực|
|`reason`|10–500 ký tự sau khi loại bỏ khoảng trắng đầu và cuối, bắt buộc khi Admin thay đổi trạng thái tài khoản|
|`status` của tài khoản khi quản trị|`ACTIVE` hoặc `SUSPENDED`|
|`page`|Số nguyên từ 1 trở lên|
|`size`|Số nguyên từ 1 đến 100|
|`q`|Từ khóa tìm kiếm tối đa 100 ký tự|
|`from`, `to`|Có múi giờ hợp lệ và `from <= to` nếu cung cấp cả hai|

<a id="auth"></a>

### 3.2. Định danh, xác thực và hồ sơ (Auth & Profile)

#### FR-AUTH-01 — Đăng ký và xác minh email

**Tác nhân** · Visitor.

**Tiền điều kiện**

- Người dùng chưa đăng nhập.
- Email đăng ký chưa tồn tại đối với trường hợp tạo tài khoản mới.

**Luồng chính**

1. Người dùng nhập email, mật khẩu và tên hiển thị nếu có.
2. Backend kiểm tra dữ liệu theo mục 3.1.1.
3. Hệ thống băm mật khẩu đăng ký bằng bcrypt với cost 12 theo NFR-SEC.
4. Hệ thống tạo tài khoản ở trạng thái `PENDING_VERIFICATION`.
5. Hệ thống tạo token khó đoán có hiệu lực 24 giờ và gửi liên kết xác minh qua SMTP.
6. Trong môi trường local, người dùng mở Mailpit để nhận email.
7. Người dùng mở liên kết xác minh.
8. Backend kiểm tra token và cập nhật tài khoản sang `ACTIVE`.
9. Hệ thống thông báo xác minh thành công.

**Luồng gửi lại liên kết**

1. Người dùng nhập email đã đăng ký.
2. Backend kiểm tra trạng thái tài khoản.
3. Nếu tài khoản đang ở trạng thái `PENDING_VERIFICATION`, hệ thống vô hiệu hóa các token xác minh cũ, phát hành token mới và gửi lại email.
4. Hệ thống trả thông báo chung để tránh tiết lộ thông tin tài khoản.

**Luồng phụ và ngoại lệ**

|Trường hợp|Kết quả|
|---|---|
|Email hoặc mật khẩu không hợp lệ|Từ chối và trả lỗi validation|
|Email đã tồn tại|Không tạo tài khoản trùng, trả thông báo chung|
|Không thể tạo tài khoản hoặc token|Hủy toàn bộ giao dịch, không để lại tài khoản hoặc token dở dang|
|Gửi email lần đầu thất bại|Giữ tài khoản ở `PENDING_VERIFICATION` và cho phép gửi lại|
|Token sai, hết hạn, đã dùng hoặc bị vô hiệu hóa|Trả `400 INVALID_TOKEN`. Tài khoản còn chờ xác minh có thể yêu cầu liên kết mới|
|Không lưu được trạng thái xác minh|Giữ `PENDING_VERIFICATION` và cho phép thử lại bằng liên kết còn hiệu lực|
|Email gửi lại không thuộc tài khoản đang chờ xác minh|Trả thông báo chung và không gửi email|
|Không gửi được email mới|Tài khoản vẫn chờ xác minh, liên kết cũ đã mất hiệu lực. Người dùng có thể yêu cầu gửi lại sau|

**Hậu điều kiện**

- Tài khoản chưa xác minh không được đăng nhập.
- Token xác minh chỉ được sử dụng một lần.
- Token hết hiệu lực tại đúng thời điểm hết hạn.
- Tài khoản đã xác minh được cập nhật thời điểm xác minh email và chuyển sang `ACTIVE`.

**API liên quan**

|Method|Endpoint|Thành công|
|---|---|---|
|POST|`/api/v1/auth/register`|`202 Accepted`|
|POST|`/api/v1/auth/verify-email`|`200 OK`|
|GET|`/api/v1/auth/verify-email`|`200 OK`|
|POST|`/api/v1/auth/resend-verification`|`202 Accepted`|

#### FR-AUTH-02 — Đăng nhập, đăng xuất và giới hạn đăng nhập

**Tác nhân** · Visitor, người dùng đã đăng nhập.

**Tiền điều kiện** · Tài khoản đã xác minh email và đang hoạt động để đăng nhập thành công. Đăng xuất áp dụng cho phiên hiện tại.

**Luồng chính**

1. Người dùng nhập email và mật khẩu.
2. Backend chuẩn hóa email và kiểm tra giới hạn đăng nhập.
3. Backend kiểm tra thông tin đăng nhập và trạng thái tài khoản. Nếu thông tin sai, hệ thống ghi nhận lần thất bại theo email đã chuẩn hóa.
4. Nếu thông tin hợp lệ và tài khoản đủ điều kiện, hệ thống tạo phiên xác thực và trả access token.
5. Khi người dùng đăng xuất, hệ thống vô hiệu hóa phiên hiện tại.

**Quy định giới hạn đăng nhập**

|Thuộc tính|Quy định|
|---|---|
|Đối tượng giới hạn|Email đã chuẩn hóa|
|Số lần thất bại tối đa|5 lần|
|Cửa sổ thời gian|900 giây, tương đương 15 phút|
|Cơ chế|Cửa sổ thời gian trượt|
|Lần bắt đầu bị chặn|Lần thứ 6 khi vẫn còn đủ 5 lần thất bại trong cửa sổ|
|HTTP Status|`429 Too Many Requests`|
|Error Code|`LOGIN_RATE_LIMITED`|
|Response Header|`Retry-After`|

**Luồng phụ và ngoại lệ**

|Tình huống|Phản hồi|
|---|---|
|Email không tồn tại hoặc sai mật khẩu lần 1–5|`401 INVALID_CREDENTIALS`. Thông báo chung không tiết lộ tài khoản có tồn tại hay không.|
|Đăng nhập lần thứ 6 khi đang bị giới hạn|`429 LOGIN_RATE_LIMITED`|
|Nhập đúng mật khẩu trong thời gian bị giới hạn|`429 LOGIN_RATE_LIMITED`|
|Tài khoản chưa xác minh, mật khẩu đúng|`403 EMAIL_NOT_VERIFIED`. Cho phép yêu cầu gửi lại liên kết|
|Tài khoản bị đình chỉ, mật khẩu đúng|`403 ACCOUNT_SUSPENDED`|
|Đăng xuất khi phiên đã hết hạn hoặc bị vô hiệu hóa|Xác nhận phiên không còn hiệu lực, không tạo phiên mới|

**Thông báo khi vượt giới hạn đăng nhập**

> Too many failed login attempts. Please try again later.

**Hậu điều kiện** · Mỗi lần thất bại hết hiệu lực độc lập khi đủ 900 giây. Đăng nhập thành công sẽ xóa lịch sử thất bại của email tương ứng. Phiên gắn với tài khoản và hết hiệu lực sau khi đăng xuất.

#### FR-AUTH-03 — Xem và cập nhật hồ sơ cá nhân

**Tác nhân** · Người dùng đã đăng nhập.

**Tiền điều kiện** · Phiên hợp lệ và hồ sơ thuộc tài khoản đang đăng nhập.

**Luồng chính**

1. Người dùng yêu cầu xem hồ sơ.
2. Hệ thống trả về các trường hồ sơ được phép hiển thị, không bao gồm mật khẩu hoặc giá trị xác thực.
3. Người dùng cập nhật tên hiển thị.
4. Hệ thống kiểm tra dữ liệu, lưu thay đổi và trả về hồ sơ mới.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Phiên không hợp lệ|Hệ thống từ chối với lỗi chưa xác thực.|
|Gửi trường không được phép sửa, bao gồm email, quyền hoặc trạng thái tài khoản|Từ chối thay đổi trường đó.|
|Tên hiển thị không hợp lệ|Hệ thống trả lỗi và giữ nguyên hồ sơ cũ.|

**Hậu điều kiện** · Chỉ tên hiển thị hợp lệ được cập nhật. Khi thất bại, hồ sơ giữ nguyên.

#### FR-AUTH-04 — Đổi mật khẩu

**Tác nhân** · Người dùng đã đăng nhập.

**Tiền điều kiện** · Tài khoản đang hoạt động và có phiên hợp lệ.

**Luồng chính**

1. Người dùng nhập mật khẩu hiện tại và mật khẩu mới.
2. Hệ thống xác minh mật khẩu hiện tại.
3. Hệ thống kiểm tra mật khẩu mới theo chính sách chung.
4. Hệ thống băm và lưu mật khẩu mới.
5. Hệ thống vô hiệu hóa các phiên đăng nhập khác của tài khoản và thông báo thành công.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Mật khẩu hiện tại không đúng|Hệ thống từ chối và không thay đổi mật khẩu.|
|Mật khẩu mới không hợp lệ hoặc trùng mật khẩu hiện tại|Trả lỗi tại trường mật khẩu mới.|
|Không thể lưu mật khẩu|Hệ thống báo lỗi và giữ mật khẩu cũ.|

**Hậu điều kiện** · Mật khẩu mới có hiệu lực và các phiên khác bị thu hồi. Nếu thất bại, mật khẩu cũ tiếp tục có hiệu lực.

#### FR-AUTH-05 — Chặn tài khoản bị đình chỉ

**Tác nhân** · Người dùng có tài khoản bị đình chỉ và hệ thống xác thực.

**Tiền điều kiện** · Tài khoản ở trạng thái `SUSPENDED` và người dùng thử đăng nhập hoặc thực hiện thao tác cần xác thực.

**Luồng chính**

1. Hệ thống nhận yêu cầu đăng nhập hoặc yêu cầu cần xác thực.
2. Backend kiểm tra trạng thái tài khoản trên mỗi yêu cầu, không dựa vào trạng thái do Client cung cấp.
3. Hệ thống từ chối yêu cầu và không thực hiện thao tác nghiệp vụ.
4. Hệ thống vô hiệu hóa phiên đang hoạt động của tài khoản nếu phát hiện trạng thái đình chỉ.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Không tìm thấy tài khoản hoặc phiên không hợp lệ|Hệ thống từ chối theo quy tắc xác thực chung.|
|Phiên đã bị vô hiệu hóa|Tiếp tục từ chối yêu cầu. Không phát sinh thay đổi dữ liệu.|
|Truy cập nội dung công khai|Cho phép xem nội dung không yêu cầu đăng nhập.|

**Hậu điều kiện** · Không tạo phiên mới hoặc Vote mới. Dữ liệu và các Vote đã ghi nhận được bảo toàn.

<a id="org"></a>

### 3.3. Tổ chức và thành viên (Organization & Members)

**Quy tắc phân quyền**

|Chức năng|Owner|Organizer|
|---|---|---|
|Xem thông tin tổ chức của mình|Có|Có|
|Cập nhật thông tin tổ chức|Có|Không|
|Quản lý thành viên|Có|Không|
|Quản lý chiến dịch|Có|Có|
|Quản lý danh mục và bài dự thi|Có|Có|
|Xem thống kê chiến dịch|Có|Có|

#### FR-ORG-01 — Tạo tổ chức

**Tác nhân** · Người dùng đã đăng nhập.

**Tiền điều kiện** · Người dùng có phiên xác thực hợp lệ và tài khoản đang hoạt động.

**Luồng chính**

1. Người dùng nhập tên tổ chức và mô tả tùy chọn.
2. Hệ thống kiểm tra dữ liệu đầu vào.
3. Hệ thống tạo tổ chức và thực hiện gán người tạo làm Owner theo FR-ORG-02 trong cùng giao dịch.
4. Hệ thống trả thông tin tổ chức vừa tạo.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Tên hoặc mô tả không hợp lệ|Hệ thống báo lỗi và không tạo tổ chức.|
|Không thể tạo tổ chức hoặc tư cách Owner|Hệ thống hủy toàn bộ giao dịch, không để lại tổ chức chưa có Owner.|

**Hậu điều kiện** · Tổ chức và tư cách Owner của người tạo được lưu cùng nhau hoặc cùng bị hủy.

#### FR-ORG-02 — Gán Owner cho người tạo

**Tác nhân** · Hệ thống trong giao dịch FR-ORG-01.

**Tiền điều kiện** · Yêu cầu tạo tổ chức hợp lệ. Tổ chức vừa được tạo trong giao dịch và người tạo đã xác thực, đang hoạt động.

**Luồng chính**

1. Hệ thống tạo bản ghi thành viên liên kết người tạo với tổ chức mới.
2. Hệ thống gán `OWNER` cho người tạo. Client không được tự chọn vai trò này.
3. Hệ thống xác nhận việc tạo tổ chức và tư cách Owner trong cùng giao dịch.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Bản ghi thành viên không thể được tạo|Hệ thống hủy việc tạo tổ chức.|
|Vai trò không hợp lệ|Hệ thống hủy toàn bộ giao dịch.|

**Hậu điều kiện** · Mỗi tổ chức mới có ít nhất một Owner.

#### FR-ORG-03 — Cập nhật thông tin tổ chức

**Tác nhân** · Owner.

**Tiền điều kiện** · Người dùng đã đăng nhập và là Owner của tổ chức cần sửa.

**Luồng chính**

1. Owner chọn tổ chức và gửi thông tin cần cập nhật.
2. Hệ thống xác minh tư cách Owner tại Backend.
3. Hệ thống kiểm tra tên và mô tả.
4. Hệ thống lưu thay đổi và trả thông tin mới.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Người dùng không phải Owner|Hệ thống từ chối, không thay đổi dữ liệu.|
|Dữ liệu không hợp lệ|Hệ thống trả lỗi tương ứng.|
|Tổ chức không tồn tại hoặc không thuộc phạm vi truy cập|Hệ thống từ chối yêu cầu.|
|Client yêu cầu đổi ID tổ chức, chủ sở hữu hệ thống hoặc dữ liệu kiểm toán|Từ chối thay đổi những trường này.|

**Hậu điều kiện** · Chỉ các trường hợp lệ được cập nhật. Nếu thất bại, thông tin tổ chức giữ nguyên.

#### FR-ORG-04 — Quản lý thành viên và vai trò

**Tác nhân** · Owner.

**Tiền điều kiện** · Người dùng đã đăng nhập và là Owner của tổ chức.

**Luồng chính**

1. Owner chọn thao tác thêm thành viên, xóa thành viên hoặc đổi vai trò.
2. Hệ thống xác minh Owner và kiểm tra thành viên mục tiêu.
3. Khi thêm, Owner xác định tài khoản có sẵn bằng `userId` hoặc `email` và chọn `OWNER` hoặc `ORGANIZER`. Hệ thống không gửi lời mời tạo tài khoản.
4. Khi đổi vai trò, hệ thống cập nhật vai trò thành viên.
5. Khi xóa, hệ thống gỡ tư cách thành viên của tài khoản mục tiêu.
6. Hệ thống lưu thay đổi, ghi nhật ký thay đổi vai trò theo FR-ADMIN-01 và thông báo kết quả.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Người thực hiện không phải Owner|Hệ thống từ chối.|
|Tài khoản không tồn tại, chưa xác minh, bị đình chỉ hoặc đã là thành viên|Từ chối thêm thành viên.|
|Xóa hoặc hạ quyền Owner đang hoạt động cuối cùng|Từ chối để tổ chức luôn còn Owner hoạt động.|
|Vai trò không thuộc danh sách cho phép|Hệ thống từ chối.|
|Không lưu được thay đổi hoặc nhật ký bắt buộc|Hủy giao dịch và giữ nguyên tư cách thành viên cùng vai trò hiện tại.|

**Hậu điều kiện** · Tư cách thành viên và vai trò phản ánh thao tác đã xác nhận. Tổ chức luôn còn ít nhất một Owner đang hoạt động.

#### FR-ORG-05 — Kiểm soát truy cập dữ liệu tổ chức

**Tác nhân** · Người dùng và Backend.

**Tiền điều kiện** · Người dùng gửi yêu cầu truy cập dữ liệu quản trị thuộc một tổ chức.

**Luồng chính**

1. Backend xác thực người dùng.
2. Với mỗi yêu cầu, Backend kiểm tra ID tổ chức, tư cách thành viên và vai trò cần thiết từ dữ liệu hệ thống.
3. Nếu đủ quyền, Backend thực hiện thao tác và chỉ trả dữ liệu thuộc phạm vi tổ chức đó.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Chưa đăng nhập hoặc phiên không hợp lệ|Từ chối với lỗi chưa xác thực.|
|Không phải thành viên hoặc không đủ vai trò|Từ chối với lỗi không đủ quyền. Không trả dữ liệu quản trị của tổ chức.|
|Tổ chức không tồn tại|Từ chối yêu cầu. Không thực hiện thay đổi dữ liệu.|
|Xem nội dung công khai|Áp dụng quy tắc công khai, không cấp quyền truy cập dữ liệu quản trị.|

**Hậu điều kiện** · Chỉ tổ chức được cấp quyền chịu tác động. Yêu cầu trái quyền không đọc hoặc thay đổi dữ liệu nội bộ.

<a id="admin"></a>

### 3.4. Quản trị nền tảng (Platform Admin)

#### FR-ADMIN-01 — Ghi nhật ký kiểm toán

**Tác nhân** · Hệ thống.

**Tiền điều kiện** · Người dùng yêu cầu thao tác cần kiểm toán, gồm công bố, tạm dừng, tiếp tục hoặc lưu trữ chiến dịch, thay đổi vai trò thành viên, đình chỉ hoặc kích hoạt lại tài khoản.

**Luồng chính**

1. Hệ thống xác thực tác nhân và kiểm tra quyền thực hiện thao tác.
2. Hệ thống thực hiện thao tác nghiệp vụ.
3. Hệ thống ghi sự kiện kiểm toán gồm tác nhân, hành động, đối tượng, thời điểm UTC, kết quả và lý do nếu có.
4. Hệ thống chỉ trả kết quả thành công sau khi lưu được cả thay đổi nghiệp vụ và nhật ký.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Tác nhân không đủ quyền|Từ chối thao tác. Không ghi sự kiện thành công.|
|Thao tác nghiệp vụ thất bại|Không ghi sự kiện thành công. Có thể ghi nhận sự kiện thất bại nếu chính sách logging hỗ trợ.|
|Không lưu được nhật ký|Hủy toàn bộ giao dịch để tránh thay đổi quản trị thiếu nhật ký.|

**Hậu điều kiện** · Nhật ký và thay đổi nghiệp vụ được lưu nhất quán. Người dùng không thể sửa hoặc xóa nhật ký qua giao diện.

**Dữ liệu kiểm toán** · Tác nhân và đối tượng phải xác định được. Lý do, nếu có, dài 10–500 ký tự sau khi loại bỏ khoảng trắng đầu và cuối. Không ghi mật khẩu, token, bí mật xác thực hoặc dữ liệu nhạy cảm không cần thiết.

#### FR-ADMIN-02 — Tra cứu tài nguyên và nhật ký toàn nền tảng

**Tác nhân** · Platform Admin.

**Tiền điều kiện** · Admin đã đăng nhập bằng tài khoản đang hoạt động.

**Luồng chính**

1. Admin chọn tra cứu người dùng, tổ chức, chiến dịch hoặc nhật ký kiểm toán.
2. Admin nhập bộ lọc và thông tin phân trang nếu cần.
3. Backend xác minh quyền và kiểm tra bộ lọc theo mục 3.1.5. Khoảng thời gian được xử lý theo UTC.
4. Hệ thống trả danh sách trong phạm vi toàn nền tảng, chỉ gồm trường được phép xem.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Người dùng không phải Platform Admin hoặc tài khoản bị đình chỉ|Từ chối truy cập.|
|Bộ lọc không hợp lệ|Trả lỗi đầu vào. Không thực hiện truy vấn.|
|Không có kết quả|Trả danh sách rỗng, không coi là lỗi hệ thống.|

**Hậu điều kiện** · Truy vấn chỉ đọc dữ liệu. Kết quả không chứa mật khẩu, token hoặc bí mật xác thực. Người không có quyền không nhận được dữ liệu quản trị.

#### FR-ADMIN-03 — Đình chỉ hoặc kích hoạt lại tài khoản

**Tác nhân** · Platform Admin.

**Tiền điều kiện** · Admin đã đăng nhập bằng tài khoản Platform Admin đang hoạt động. ID tài khoản mục tiêu là bắt buộc.

**Luồng chính**

1. Admin chọn tài khoản và thao tác đình chỉ hoặc kích hoạt lại.
2. Admin nhập lý do và xác nhận thao tác.
3. Hệ thống kiểm tra quyền, tài khoản đích, lý do và trạng thái theo mục 3.1.5.
4. Hệ thống cập nhật trạng thái tài khoản sang `SUSPENDED` hoặc `ACTIVE`.
5. Khi đình chỉ, hệ thống vô hiệu hóa các phiên đăng nhập hiện có của tài khoản mục tiêu.
6. Hệ thống ghi nhật ký theo FR-ADMIN-01 và trả kết quả.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Người thực hiện không phải Platform Admin|Từ chối.|
|Tài khoản mục tiêu không tồn tại|Trả lỗi không tìm thấy.|
|Thao tác sẽ đình chỉ chính người thực hiện hoặc Platform Admin hoạt động cuối cùng|Từ chối.|
|Thao tác sẽ đình chỉ Owner hoạt động cuối cùng của một tổ chức|Từ chối cho đến khi tổ chức có Owner hoạt động khác.|
|Tài khoản đã ở trạng thái đích|Trả kết quả không thay đổi trạng thái và không tạo sự kiện thay đổi trùng lặp.|
|Không thể cập nhật trạng thái hoặc ghi nhật ký|Hủy giao dịch và hoàn tác thay đổi.|

**Hậu điều kiện** · Khi đình chỉ, hệ thống thu hồi toàn bộ phiên, chặn đăng nhập và giữ nguyên dữ liệu tài khoản. Khi kích hoạt lại, người dùng có thể đăng nhập mới, các phiên cũ không được khôi phục.

<a id="campaign"></a>

### 3.5. Chiến dịch, danh mục và bài dự thi

Mỗi Campaign thuộc đúng một Organization. Category và Entry đều thuộc đúng một Campaign. Mỗi Entry có thể gắn với tối đa một Category của chính Campaign đó.

**Trạng thái bài dự thi**

|Trạng thái|Ý nghĩa|Nhận Vote mới|
|---|---|---|
|`DRAFT`|Bài dự thi đang soạn thảo|Không|
|`PUBLISHED`|Bài dự thi đã công bố|Có, khi đủ điều kiện|
|`UNPUBLISHED`|Bài dự thi đã bị ẩn|Không|

#### FR-CAM-01 — Tạo và chỉnh sửa chiến dịch nháp

**Tác nhân** · Owner hoặc Organizer.

**Tiền điều kiện** · Người dùng đã đăng nhập, tài khoản đang hoạt động và có quyền trong Organization đích.

**Luồng chính**

1. Người dùng chọn tạo Campaign hoặc mở một Campaign đang ở `DRAFT` để chỉnh sửa.
2. Người dùng nhập cấu hình. Khi tạo Campaign, người dùng phải cung cấp cả `startAt` và `endAt` theo mục 3.1.3. Khi sửa bản nháp, hệ thống giữ nguyên giá trị của trường thời gian được bỏ qua.
3. Backend kiểm tra quyền, dữ liệu và tính duy nhất của slug trong Organization.
4. Backend tạo hoặc cập nhật Campaign ở trạng thái `DRAFT`, rồi trả về dữ liệu đã chuẩn hóa.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Không có quyền, Organization không tồn tại hoặc Campaign không thuộc Organization được chọn|Từ chối, không thay đổi dữ liệu.|
|Dữ liệu không hợp lệ hoặc slug bị trùng|Trả lỗi gắn với trường tương ứng.|
|Campaign không còn ở `DRAFT`|Từ chối sửa cấu hình. Các lệnh chuyển trạng thái tuân theo FR-CAM-07.|
|Lưu thất bại|Không lưu một phần thay đổi. Campaign giữ dữ liệu trước đó.|

**Hậu điều kiện** · Thành công tạo hoặc cập nhật bản nháp. Nếu thất bại, cấu hình đã lưu không thay đổi.

#### FR-CAM-02 — Trường chiến dịch và kiểm tra cấu hình

**Tác nhân** · Owner hoặc Organizer.

**Tiền điều kiện** · Campaign đang ở `DRAFT` hoặc đang được kiểm tra trước một thao tác chuyển trạng thái hợp lệ.

**Luồng chính**

1. Người dùng nhập hoặc cập nhật tiêu đề, slug, mô tả, lịch trình và thiết lập hiển thị kết quả.
2. Backend kiểm tra từng trường theo mục 3.1.3, chuẩn hóa thời gian sang UTC và kiểm tra `startAt < endAt`.
3. Backend kiểm tra slug duy nhất trong Organization và lưu cấu hình hợp lệ.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Một hoặc nhiều trường không hợp lệ|Trả danh sách lỗi theo trường. Không lưu bất kỳ trường nào.|
|Hai yêu cầu đồng thời tạo cùng slug|Chỉ một yêu cầu thành công. Yêu cầu còn lại nhận lỗi xung đột.|

**Hậu điều kiện** · Cấu hình hợp lệ được lưu theo UTC. Dữ liệu không hợp lệ không làm thay đổi cấu hình hiện có.

#### FR-CAM-03 — Quản lý danh mục

**Tác nhân** · Owner hoặc Organizer.

**Tiền điều kiện** · Người dùng có quyền quản lý Campaign chứa Category. Campaign tồn tại và chưa ở `ARCHIVED`.

**Luồng chính**

1. Người dùng tạo, chỉnh sửa, sắp xếp hoặc xóa Category trong Campaign.
2. Backend kiểm tra quyền, quan hệ Campaign–Category và dữ liệu đầu vào.
3. Backend lưu thao tác và trả về danh sách Category thuộc Campaign.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Category tham chiếu Campaign khác hoặc người dùng không có quyền|Từ chối thao tác.|
|Tên Category trùng sau chuẩn hóa trong cùng Campaign|Trả lỗi xung đột.|
|Xóa Category đang được Entry tham chiếu|Từ chối. Người dùng phải chuyển hoặc bỏ liên kết Category khỏi Entry trước.|
|Lưu thất bại|Giữ nguyên Category và thứ tự trước thao tác.|

**Hậu điều kiện** · Mỗi Category thuộc đúng Campaign quản lý. Các Entry không bị mất liên kết ngoài ý muốn.

#### FR-CAM-04 — Quản lý bài dự thi và quan hệ danh mục

**Tác nhân** · Owner hoặc Organizer.

**Tiền điều kiện** · Người dùng có quyền quản lý Campaign. Campaign tồn tại và chưa ở `ARCHIVED`.

**Luồng chính**

1. Người dùng chọn tạo, sửa hoặc xóa Entry. Khi tạo hoặc sửa, người dùng có thể chọn một Category của Campaign.
2. Backend xác thực quyền, kiểm tra quan hệ, nội dung và slug Entry.
3. Backend lưu thao tác và trả kết quả. Entry mới có trạng thái `DRAFT`.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Category không thuộc Campaign của Entry, Campaign không tồn tại hoặc người dùng không có quyền|Từ chối và không lưu.|
|Slug Entry đã được dùng trong Campaign|Trả lỗi xung đột.|
|Entry đã có bình chọn|Không cho xóa cứng hoặc chuyển sang Campaign khác. Có thể chỉnh nội dung theo quyền và giữ nguyên lịch sử bình chọn.|
|Lưu thất bại|Không tạo Entry dở dang hoặc thay đổi một phần.|

**Hậu điều kiện** · Entry còn tồn tại phải thuộc đúng một Campaign và có tối đa một Category hợp lệ. Lịch sử bình chọn được giữ nguyên.

#### FR-CAM-05 — Công bố và ẩn bài dự thi

**Tác nhân** · Owner hoặc Organizer.

**Tiền điều kiện** · Người dùng có quyền quản lý Entry. Entry thuộc Campaign chưa ở `ARCHIVED`.

**Luồng chính**

1. Người dùng yêu cầu công bố hoặc ẩn Entry.
2. Backend xác minh quyền, kiểm tra nội dung bắt buộc và trạng thái Campaign.
3. Backend chuyển Entry sang `PUBLISHED` hoặc `UNPUBLISHED` và ghi nhật ký nếu thuộc phạm vi FR-ADMIN-01.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Entry thiếu tiêu đề hoặc nội dung bắt buộc, đã bị xóa, hoặc không thuộc Campaign|Từ chối công bố.|
|Campaign đã `ARCHIVED`|Từ chối thay đổi trạng thái Entry.|
|Không thể lưu trạng thái hoặc nhật ký kiểm toán|Hủy giao dịch và hoàn tác thay đổi.|

**Hậu điều kiện** · Entry đã công bố có thể nhận Vote khi đủ điều kiện. Entry bị ẩn không nhận Vote mới. Các Vote đã ghi vẫn được tính theo BR-13.

#### FR-CAM-06 — Công bố chiến dịch

**Tác nhân** · Owner hoặc Organizer.

**Tiền điều kiện** · Campaign ở `DRAFT` và người dùng có quyền quản lý.

**Luồng chính**

1. Người dùng yêu cầu công bố Campaign.
2. Backend kiểm tra cấu hình, quan hệ dữ liệu, `now_UTC < endAt` và ít nhất một Entry ở `PUBLISHED`.
3. Backend chuyển Campaign sang `SCHEDULED` nếu chưa đến `startAt` hoặc `ACTIVE` nếu đã trong thời gian bình chọn.
4. Hệ thống lưu chuyển trạng thái cùng nhật ký theo FR-ADMIN-01 và trả trạng thái mới kèm thời điểm hiệu lực.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Cấu hình thiếu/sai, chưa có Entry đã công bố hoặc `endAt <= now_UTC`|Từ chối. Campaign giữ `DRAFT`.|
|Không thể ghi nhật ký hoặc lưu chuyển trạng thái|Hủy giao dịch và hoàn tác toàn bộ thay đổi.|
|Hai yêu cầu công bố đồng thời|Chỉ một lần chuyển trạng thái được chấp nhận. Yêu cầu còn lại nhận lỗi xung đột hoặc trạng thái hiện tại.|

**Hậu điều kiện** · Chỉ một lần công bố được ghi nhận. Giao dịch thất bại không để lại thay đổi một phần.

#### FR-CAM-07 — Chuyển trạng thái vòng đời chiến dịch

**Tác nhân** · Owner, Organizer hoặc bộ xử lý thời gian của Backend.

**Tiền điều kiện** · Campaign tồn tại. Thao tác do thành viên có quyền yêu cầu hoặc phát sinh từ điều kiện thời gian UTC.

**Luồng chính**

1. Backend đọc trạng thái hiện tại và `now_UTC` từ nguồn thời gian hệ thống.
2. Với lệnh `publish`, `pause`, `resume`, `end` hoặc `archive`, Backend kiểm tra quyền và đối chiếu mục 4.2. Client không được gửi trực tiếp trạng thái đích.
3. Backend xác định trạng thái hiệu lực theo thời gian UTC, kể cả khi tác vụ nền chưa cập nhật dữ liệu.
4. Backend lưu trạng thái, thời điểm và tác nhân. Ghi nhật ký cho chuyển đổi do người dùng thực hiện.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Chuyển đổi không có trong sơ đồ, người dùng không đủ quyền hoặc Campaign đã `ARCHIVED`|Từ chối, không thay đổi trạng thái.|
|Tiếp tục từ `PAUSED` khi `now_UTC >= endAt`|Chuyển sang `ENDED`, không chuyển lại `ACTIVE`.|
|Tác vụ nền chạy trễ hoặc không chạy|Mỗi yêu cầu đọc hoặc bình chọn vẫn xác định trạng thái hiệu lực theo `now_UTC`.|
|Không lưu được trạng thái hoặc nhật ký bắt buộc|Thao tác quản trị bị hủy và các thay đổi được hoàn tác. Điều kiện thời gian vẫn được kiểm tra lại trong yêu cầu kế tiếp.|

**Hậu điều kiện** · Chiến dịch `ENDED` không thể mở lại. `ARCHIVED` là trạng thái cuối cùng, không cho phép sửa hoặc công bố lại.

<a id="vote"></a>

### 3.6. Bình chọn và bảng xếp hạng

**Luồng gửi bình chọn**

1. Voter chọn Campaign và Entry rồi gửi yêu cầu bình chọn.
2. Backend xác thực phiên, kiểm tra tài khoản và giới hạn gửi yêu cầu.
3. Backend kiểm tra trạng thái hiệu lực, thời gian của Campaign và quan hệ giữa Entry với Campaign.
4. Backend kiểm tra lịch sử, ghi Vote trong giao dịch và chỉ xác nhận sau khi lưu thành công.

**Phản hồi khi từ chối yêu cầu**

|Trường hợp|Phản hồi|
|---|---|
|Thiếu `entryId`|`400 VALIDATION_ERROR`|
|Bình chọn thay người khác|`403 IDENTITY_MISMATCH`|
|Tài khoản không đủ điều kiện tại bước xử lý bình chọn|`403 VOTER_NOT_ELIGIBLE`|
|Entry không thuộc Campaign được cung cấp|`400 CAMPAIGN_ENTRY_MISMATCH`|
|Entry chưa công bố|`409 ENTRY_NOT_PUBLISHED`|
|Campaign không mở bình chọn|`409 CAMPAIGN_NOT_OPEN`|
|Bình chọn trùng|`409 VOTE_ALREADY_EXISTS`|
|Vượt giới hạn gửi Vote|`429 VOTE_RATE_LIMITED`|

#### FR-VOTE-01 — Xác thực điều kiện người bình chọn

**Tác nhân** · Voter và Backend.

**Tiền điều kiện** · Voter gửi yêu cầu bình chọn cho một Entry.

**Luồng chính**

1. Backend xác thực phiên và lấy User ID từ danh tính đã xác thực.
2. Backend xác nhận tài khoản đang hoạt động và email đã xác minh.
3. Backend kiểm tra giới hạn gửi yêu cầu theo User ID trước khi kiểm tra Campaign, Entry và tính duy nhất của Vote.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Chưa đăng nhập hoặc phiên không hợp lệ|Từ chối với lỗi chưa xác thực.|
|Tài khoản chưa xác minh, bị đình chỉ hoặc không hoạt động|Từ chối, không tạo Vote.|
|`userId` do Client gửi khác danh tính phiên|Từ chối yêu cầu. Không ghi Vote thay người khác.|
|Vượt giới hạn gửi yêu cầu|Trả lỗi giới hạn và dừng xử lý.|

**Hậu điều kiện** · Chỉ tài khoản đủ điều kiện được tiếp tục. Backend kiểm tra trạng thái tài khoản tại thời điểm ghi Vote.

**Giới hạn gửi bình chọn**

|Thuộc tính|Quy định|
|---|---|
|Đối tượng giới hạn|User ID|
|Số lượng yêu cầu|Tối đa 30 request|
|Cửa sổ thời gian|60 giây|

Giới hạn được áp dụng cho các yêu cầu đến bước kiểm tra rate limit, bao gồm cả những yêu cầu sau đó bị từ chối do vi phạm quy tắc nghiệp vụ.

#### FR-VOTE-02 — Giới hạn một lượt bình chọn cho mỗi Entry

**Tác nhân** · Voter và Backend.

**Tiền điều kiện** · Danh tính hợp lệ theo FR-VOTE-01. Campaign và Entry đáp ứng FR-VOTE-04 và FR-VOTE-05.

**Luồng chính**

1. Backend xác định Campaign của Entry từ dữ liệu lưu trữ, không tin Campaign ID do Client chỉ định.
2. Backend kiểm tra chưa tồn tại Vote của User cho Entry trong Campaign.
3. Backend ghi một Vote gắn với User, Campaign, Entry và thời điểm UTC trong giao dịch.
4. Backend xác nhận thành công một lần.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Vote đã tồn tại|Từ chối yêu cầu trùng theo FR-VOTE-08, không tăng bộ đếm.|
|Yêu cầu đồng thời vượt qua bước kiểm tra ứng dụng|Ràng buộc duy nhất tại cơ sở dữ liệu chỉ cho phép một giao dịch thành công.|
|Giao dịch thất bại|Không lưu Vote hoặc tăng số liệu một phần.|

**Hậu điều kiện** · Mỗi cặp User–Entry có tối đa một Vote. Dữ liệu đã lưu tuân theo FR-VOTE-06.

#### FR-VOTE-03 — Bình chọn nhiều bài dự thi khác nhau

**Tác nhân** · Voter.

**Tiền điều kiện** · Voter đã đủ điều kiện và chọn bài dự thi khác trong cùng Campaign.

**Luồng chính**

1. Voter gửi yêu cầu bình chọn cho một Entry khác chưa từng bình chọn.
2. Backend kiểm tra điều kiện của Campaign và Entry.
3. Backend ghi Vote riêng cho Entry đó theo FR-VOTE-02.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Entry đã được Voter bình chọn|Từ chối riêng yêu cầu này. Các Vote hợp lệ trước đó không bị ảnh hưởng.|
|Entry thuộc Campaign khác, không công khai hoặc không đủ điều kiện|Từ chối.|

**Hậu điều kiện** · MVP không giới hạn tổng số Entry khác nhau mà Voter được bình chọn trong một Campaign. Mỗi Entry vẫn áp dụng FR-VOTE-02.

#### FR-VOTE-04 — Kiểm tra trạng thái và thời gian chiến dịch

**Tác nhân** · Voter và Backend.

**Tiền điều kiện** · Voter đã qua FR-VOTE-01. Campaign của Entry tồn tại.

**Luồng chính**

1. Backend đọc trạng thái Campaign và `startAt`, `endAt` từ cơ sở dữ liệu.
2. Backend dùng đồng hồ máy chủ UTC và xác định trạng thái hiệu lực theo mục 4.2.
3. Backend chỉ cho phép tiếp tục nếu trạng thái hiệu lực là `ACTIVE` và `startAt <= now_UTC < endAt`.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Trạng thái hiệu lực khác `ACTIVE`|Từ chối bình chọn, kể cả khi Campaign đang tạm dừng.|
|`now_UTC < startAt` hoặc `now_UTC >= endAt`|Từ chối bình chọn, kể cả tại đúng `endAt`.|

**Hậu điều kiện** · Backend chỉ cho phép ghi Vote trong khoảng hợp lệ. Đồng hồ Client không quyết định tính hợp lệ.

#### FR-VOTE-05 — Kiểm tra trạng thái và quan hệ bài dự thi

**Tác nhân** · Voter và Backend.

**Tiền điều kiện** · Voter đã qua FR-VOTE-01 và Campaign qua FR-VOTE-04.

**Luồng chính**

1. Backend tra Entry và Campaign sở hữu Entry.
2. Backend xác nhận Entry ở trạng thái `PUBLISHED`, không bị ẩn/xóa và thuộc Campaign đang được kiểm tra.
3. Backend tiếp tục ghi Vote theo FR-VOTE-02.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Entry hoặc Campaign không tồn tại/không công khai|Trả lỗi không tìm thấy hoặc không đủ điều kiện, không tiết lộ dữ liệu quản trị.|
|Entry ở `DRAFT` hoặc `UNPUBLISHED`, hay Entry không thuộc Campaign mục tiêu|Từ chối và không ghi Vote.|
|Entry bị ẩn sau khi đã ghi Vote|Giữ Vote cũ và tiếp tục tính vào kết quả.|

**Hậu điều kiện** · Mỗi Vote hợp lệ tham chiếu đúng Entry và Campaign sở hữu Entry đó.

#### FR-VOTE-06 — Bất biến của lượt bình chọn

**Tác nhân** · Voter, Owner, Organizer và Backend.

**Tiền điều kiện** · Vote đã được ghi nhận thành công.

**Luồng chính**

1. Người dùng yêu cầu xem trạng thái hoặc lịch sử bình chọn.
2. Backend cho phép đọc thông tin Vote trong phạm vi được phép.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Yêu cầu sửa, xóa, hủy hoặc chuyển nhượng Vote|Từ chối với mọi vai trò. API không cung cấp các thao tác này trong MVP.|
|Gửi lại yêu cầu thay đổi hoặc gửi User ID hay thời điểm mới|Tiếp tục từ chối, không cập nhật số phiếu, người sở hữu hoặc thời điểm tạo.|

**Hậu điều kiện** · Vote và lịch sử liên quan không thay đổi.

#### FR-VOTE-07 — Tính và hiển thị bảng xếp hạng

**Tác nhân** · Visitor, Voter, Owner hoặc Organizer.

**Tiền điều kiện** · Campaign tồn tại và có cấu hình hiển thị kết quả.

**Luồng chính**

1. Người dùng yêu cầu bảng xếp hạng của Campaign.
2. Backend kiểm tra thiết lập hiển thị và quyền người xem.
3. Backend kiểm tra ID Campaign bắt buộc, phân trang theo mục 3.1.5 và bộ lọc Category thuộc Campaign. Chỉ chấp nhận các trường phân trang và sắp xếp được phép.
4. Backend đếm các Vote đã ghi nhận, nhóm theo Entry, áp dụng bộ lọc/phân trang được phép và trả số liệu cùng thời điểm chụp UTC.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Người xem không đủ quyền theo chế độ hiển thị|Không trả số liệu xếp hạng.|
|Có Entry đã công bố nhưng chưa có Vote|Hiển thị Entry với 0 phiếu.|
|Không có Entry đủ điều kiện|Trả danh sách rỗng.|

**Hậu điều kiện** · Kết quả phản ánh số liệu tại thời điểm truy vấn UTC. Truy vấn không sửa Vote và không cam kết cập nhật theo thời gian thực.

**Quyền xem bảng xếp hạng**

|Chế độ|Người xem công khai|Owner hoặc Organizer có quyền quản lý Campaign|
|---|---|---|
|`LIVE`|Khi Campaign đủ điều kiện hiển thị|Được xem|
|`AFTER_END`|Khi Campaign ở `ENDED` hoặc `ARCHIVED`|Được xem số liệu nội bộ trước khi kết thúc|
|`HIDDEN`|Không được xem|Được xem|

**Quy tắc xếp hạng**

- Số phiếu được tổng hợp từ các Vote đã ghi nhận.
- Các Entry được sắp xếp theo số phiếu giảm dần.
- Các Entry bằng số phiếu có cùng thứ hạng.
- Các Entry đồng hạng được sắp xếp ổn định theo tiêu đề và ID.
- Entry bị ẩn sau khi đã có Vote vẫn được tính vào kết quả.

#### FR-VOTE-08 — Chống bình chọn trùng và xử lý đồng thời

**Tác nhân** · Voter, Backend và PostgreSQL.

**Tiền điều kiện** · Một hoặc nhiều yêu cầu bình chọn cùng cặp User–Entry đã qua các bước kiểm tra trước khi ghi.

**Luồng chính**

1. Backend ghi Vote trong giao dịch dựa trên ràng buộc duy nhất tại cơ sở dữ liệu.
2. PostgreSQL áp dụng ràng buộc duy nhất trên `(user_id, entry_id)`. Chỉ một giao dịch được phép tạo Vote.
3. Backend xác nhận thành công cho yêu cầu đã ghi Vote. Những yêu cầu trùng đến bước ghi sẽ nhận lỗi xung đột.

**Luồng phụ và ngoại lệ**

|Tình huống|Xử lý của hệ thống|
|---|---|
|Vi phạm ràng buộc duy nhất|Trả `409 VOTE_ALREADY_EXISTS`, không trả lỗi máy chủ chung và không tăng số phiếu lần hai.|
|Lỗi giao dịch/cơ sở dữ liệu|Hủy toàn bộ giao dịch. Không xác nhận Vote đã ghi.|
|Gửi lại sau khi hết thời gian chờ|Nếu Vote đã tồn tại, trả lỗi trùng bình chọn. Không tạo bản ghi mới.|

**Hậu điều kiện** · Vote, thời điểm UTC và số liệu dẫn xuất được lưu hoặc hủy cùng nhau. Có tối đa một Vote cho mỗi cặp User–Entry.

<a id="rules"></a>

## 4. Quy tắc nghiệp vụ và yêu cầu phi chức năng

<a id="br"></a>

### 4.1. Quy tắc nghiệp vụ (Business Rules)

| ID | Quy tắc nghiệp vụ | Yêu cầu liên quan |
|---|---|---|
| BR-01 | Một User chỉ được ghi nhận tối đa một Vote cho mỗi Entry trong một Campaign. | FR-VOTE-02, FR-VOTE-08 |
| BR-02 | Một User được bình chọn cho nhiều Entry khác nhau trong cùng Campaign. BR-01 vẫn áp dụng riêng cho từng Entry. | FR-VOTE-03 |
| BR-03 | Chỉ người dùng đã xác thực và có phiên hợp lệ mới được gửi Vote. | FR-VOTE-01 |
| BR-04 | Tài khoản bình chọn phải đang hoạt động và đã xác minh email. Tài khoản bị đình chỉ không được xác thực hoặc bình chọn. | FR-AUTH-05, FR-VOTE-01 |
| BR-05 | Vote chỉ hợp lệ khi Campaign ở trạng thái `ACTIVE` và `startAt <= now_UTC < endAt`. Tại đúng `endAt`, Vote bị từ chối. | FR-CAM-07, FR-VOTE-04 |
| BR-06 | Entry phải ở trạng thái `PUBLISHED`, chưa bị ẩn hoặc xóa và thuộc đúng Campaign mục tiêu. | FR-CAM-05, FR-VOTE-05 |
| BR-07 | Vote đã ghi nhận là bất biến. MVP không hỗ trợ sửa, hủy hoặc chuyển nhượng Vote. | FR-VOTE-06 |
| BR-08 | Backend quyết định tính hợp lệ cuối cùng của xác thực, phân quyền, thời gian và dữ liệu nghiệp vụ. Không tin trạng thái do Frontend cung cấp. | FR-ORG-05, FR-VOTE-01–08 |
| BR-09 | PostgreSQL phải có ràng buộc duy nhất trên cặp `(user_id, entry_id)` để chống Vote trùng. Kiểm tra tại tầng ứng dụng không thay thế ràng buộc này. | FR-VOTE-02, FR-VOTE-08 |
| BR-10 | Mọi thời điểm nghiệp vụ phải có múi giờ rõ ràng, được chuẩn hóa và lưu theo UTC. Thời gian bình chọn do Backend xác định. | FR-CAM-02, FR-VOTE-04 |
| BR-11 | Các thao tác quản lý Organization, Campaign, Category và Entry yêu cầu tư cách thành viên và vai trò phù hợp. Dữ liệu giữa các tổ chức phải được cô lập. | FR-ORG-05, FR-CAM-01–07 |
| BR-12 | Vote đã lưu là nguồn dữ liệu chuẩn để tính kết quả bình chọn. Không sử dụng bộ đếm do Client cung cấp. | FR-VOTE-07 |
| BR-13 | Thay đổi cấu hình hoặc ẩn Entry không được làm mất, sửa hoặc vô hiệu hóa các Vote đã ghi nhận. Các Vote cũ tiếp tục được tính vào kết quả. | FR-CAM-05, FR-VOTE-05–07 |
| BR-14 | Campaign đã chuyển sang trạng thái `ENDED` không được tiếp tục hoặc mở lại trong MVP. Campaign chỉ có thể chuyển tiếp sang `ARCHIVED`. | FR-CAM-07 |

<a id="states"></a>

### 4.2. Sơ đồ trạng thái Campaign

|Trạng thái|Ý nghĩa|Cho phép bình chọn|
|---|---|---|
|`DRAFT`|Đang chuẩn bị|Không|
|`SCHEDULED`|Đã công bố, chưa đến thời gian bắt đầu|Không|
|`ACTIVE`|Đang diễn ra|Có, khi đủ điều kiện|
|`PAUSED`|Tạm dừng|Không|
|`ENDED`|Đã kết thúc|Không|
|`ARCHIVED`|Đã lưu trữ|Không|

```mermaid
stateDiagram-v2
    [*] --> DRAFT
    DRAFT --> SCHEDULED : publish trước startAt
    DRAFT --> ACTIVE : publish trong thời gian bình chọn
    SCHEDULED --> ACTIVE : đến startAt
    SCHEDULED --> PAUSED : pause
    ACTIVE --> PAUSED : pause
    PAUSED --> SCHEDULED : resume trước startAt
    PAUSED --> ACTIVE : resume trong thời gian bình chọn
    SCHEDULED --> ENDED : end hoặc đến endAt
    ACTIVE --> ENDED : end hoặc đến endAt
    PAUSED --> ENDED : end hoặc đến endAt
    ENDED --> ARCHIVED : archive
    ARCHIVED --> [*]
```

**Điều kiện chuyển trạng thái**

|Trạng thái hiện tại|Sự kiện|Điều kiện|Trạng thái hiệu lực|
|---|---|---|---|
|`DRAFT`|`publish`|Đủ điều kiện FR-CAM-06, `now_UTC < startAt`|`SCHEDULED`|
|`DRAFT`|`publish`|Đủ điều kiện FR-CAM-06, `startAt <= now_UTC < endAt`|`ACTIVE`|
|`SCHEDULED`|Tự động|`startAt <= now_UTC < endAt`|`ACTIVE`|
|`SCHEDULED`, `ACTIVE`|`pause`|`now_UTC < endAt`|`PAUSED`|
|`PAUSED`|`resume`|`now_UTC < startAt`|`SCHEDULED`|
|`PAUSED`|`resume`|`startAt <= now_UTC < endAt`|`ACTIVE`|
|`SCHEDULED`, `ACTIVE`, `PAUSED`|`end`|Thành viên có quyền kết thúc sớm|`ENDED`|
|`SCHEDULED`, `ACTIVE`, `PAUSED`|Tự động|`now_UTC >= endAt`, kể cả khi có yêu cầu `resume`|`ENDED`|
|`ENDED`|`archive`|Thành viên có quyền lưu trữ|`ARCHIVED`|

Frontend và Backend phải sử dụng trạng thái hiệu lực của Campaign. Việc kiểm tra thời gian bình chọn không phụ thuộc vào thời điểm thực thi của tác vụ nền.

<a id="nfr"></a>

### 4.3. Yêu cầu phi chức năng (Non-functional Requirements)

#### NFR-PERF — Hiệu năng

- Với môi trường nghiệm thu tối thiểu 2 vCPU/4 GB RAM, PostgreSQL cùng vùng mạng và tập dữ liệu 10.000 Campaign, 100.000 Entry, 1.000.000 Vote, các API đọc danh sách/chi tiết Campaign và bảng xếp hạng phải đạt p95 không quá 2 giây, p99 không quá 4 giây ở tải 100 người dùng đồng thời và 20 request/giây trong 15 phút.
- API gửi Vote phải đạt p95 không quá 1 giây và p99 không quá 2 giây ở tải 100 request/giây trong 5 phút. Tỷ lệ lỗi máy chủ 5xx dưới 1%, không tính lỗi nghiệp vụ 4xx và request bị từ chối do trùng.
- Bài kiểm thử với ít nhất 100 yêu cầu đồng thời cho cùng một cặp User–Entry đủ điều kiện và chưa có Vote phải tạo đúng một Vote. Điều kiện này được đánh giá độc lập với thời gian phản hồi.
- Thời gian đo là từ lúc Backend nhận request đến khi trả response, loại trừ độ trễ mạng trình duyệt. Báo cáo nghiệm thu phải ghi cấu hình, tải, p50/p95/p99 và tỷ lệ lỗi.

#### NFR-SEC — Bảo mật

- 100% endpoint quản trị và endpoint gửi Vote phải có kiểm thử tự động xác thực và phân quyền. Mọi trường hợp không có quyền hoặc sai Organization phải bị từ chối và không làm thay đổi dữ liệu.
- Toàn bộ lưu lượng trình duyệt–Backend phải dùng HTTPS/TLS 1.2 trở lên. Cookie phiên (nếu dùng) phải bật `Secure`, `HttpOnly`, `SameSite` phù hợp và token không được lưu trong URL hoặc log.
- Mật khẩu phải được băm bằng Argon2id (tham số tối thiểu 19 MiB memory, 2 iterations, parallelism 1) hoặc bcrypt cost từ 12 trở lên. Không lưu/ghi log mật khẩu dạng rõ.
- API đăng nhập áp dụng cửa sổ trượt 900 giây theo email đã chuẩn hóa. Sau 5 lần thất bại, yêu cầu tiếp theo trong cửa sổ bị chặn theo FR-AUTH-02. API bình chọn giới hạn 30 yêu cầu trong 60 giây cho mỗi User ID theo FR-VOTE-01. Các giới hạn này không thay thế xác thực hoặc ràng buộc duy nhất.
- Kiểm tra đầu vào và quyền phải thực hiện ở Backend. Truy vấn dữ liệu phải dùng tham số hóa/ORM an toàn. Các kiểm thử bảo mật phải xác nhận không lộ mật khẩu, token hoặc dữ liệu quản trị trái quyền.

#### NFR-USE — Tính dễ sử dụng

- Trong kiểm thử với ít nhất 10 người tham gia đại diện cho Voter mới, tối thiểu 90% phải hoàn thành các tác vụ tìm Campaign, mở Entry và gửi một Vote hợp lệ mà không cần trợ giúp. Thời gian trung vị cho luồng Vote không quá 3 phút.
- Với ít nhất 90% lỗi biểu mẫu kiểm thử, thông báo phải xuất hiện cạnh trường hoặc thao tác liên quan, nêu cách khắc phục và giữ lại dữ liệu hợp lệ đã nhập. Thông báo thành công/thất bại phải được hiển thị trong vòng 1 giây sau response.
- Các thao tác chính của Voter (khám phá Campaign, xem Entry, bình chọn, xem bảng xếp hạng) phải hoàn thành bằng bàn phím. Focus nhìn thấy được, nhãn biểu mẫu có thể nhận diện và tương phản văn bản đạt WCAG 2.1 AA (tối thiểu 4.5:1 cho văn bản thường, 3:1 cho văn bản lớn).
- Trạng thái Campaign, thời điểm bắt đầu/kết thúc và kết quả có thể xem phải được trình bày bằng văn bản. Không dùng màu sắc đơn lẻ làm dấu hiệu duy nhất.

#### NFR-COMPAT — Tương thích

- Hỗ trợ phiên bản stable hiện tại và phiên bản major ngay trước đó của Google Chrome, Mozilla Firefox, Microsoft Edge và Apple Safari tại thời điểm phát hành. Bật JavaScript và cookie cần thiết.
- Các luồng công khai và quản trị cốt lõi phải hoạt động ở viewport từ 360 × 640 CSS pixel trở lên. Kiểm tra tối thiểu tại 360 × 640, 390 × 844, 768 × 1024, 1280 × 720 và 1920 × 1080.
- Ở mọi kích thước trên, không có cuộn ngang toàn trang trong các màn hình chính. Nội dung, biểu mẫu và bảng xếp hạng phải đọc được, thao tác được mà không che khuất nút gửi hoặc trạng thái lỗi.
- Bố cục desktop phải hỗ trợ chiều rộng 1280 CSS pixel trở lên. Bố cục di động từ 360 CSS pixel trở lên. Độ phóng đại trình duyệt 200% không làm mất nội dung hoặc chức năng chính.
