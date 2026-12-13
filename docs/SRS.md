# Đặc tả yêu cầu phần mềm (SRS) - VoteNow

- **Mã tài liệu**: SRS-VOTENOW
- **Trạng thái**: bản nháp cơ sở (Baseline Draft)
- **Phiên bản sản phẩm**: MVP v1
- **Ngày cập nhật**: 2026-12-13

## 1. Giới thiệu (Introduction)

### 1.1 Mục đích tài liệu
- Tài liệu này mô tả đầy đủ các yêu cầu chức năng và phi chức năng của hệ thống VoteNow (MVP v1). Đối tượng đọc bao gồm đội ngũ phát triển phần mềm (Frontend/Backend), đội kiểm thử (QA/QC), quản lý dự án và các bên liên quan nghiệm thu sản phẩm.

### 1.2 Phạm vi (Scope)
- **Tên dự án**: VoteNow — Nền tảng bình chọn trực tuyến và quản lý cuộc thi đa chiến dịch (*Khẩu hiệu: Sáng tạo. Tranh tài. Bình chọn*).
- **Chức năng cốt lõi**: Cho phép các tổ chức khởi tạo không gian làm việc, thiết lập cuộc thi (chiến dịch), quản lý danh mục và bài dự thi, thu thập lượt bình chọn có xác thực và công bố bảng xếp hạng minh bạch.
- **Lợi ích và Mục tiêu**: Thay thế quy trình tổ chức thi thủ công rời rạc (biểu mẫu, bảng tính, mạng xã hội) bằng một hệ thống tập trung, đảm bảo tính toàn vẹn dữ liệu và dễ dàng kiểm toán.

### 1.2.1 Trong phạm vi (In-Scope - MVP v1)
- **Không gian công khai**: Khám phá chiến dịch, xem chi tiết chiến dịch/danh mục, lọc và tìm kiếm bài dự thi, bình chọn có xác thực, xem bảng xếp hạng theo cấu hình hiển thị, đăng ký/xác minh email/đăng nhập/quản lý hồ sơ cá nhân.
- **Không gian làm việc của tổ chức**: Tạo/cập nhật tổ chức, phân quyền thành viên, quản lý vòng đời chiến dịch (tạo, sửa, công bố, tạm dừng, tiếp tục, kết thúc, lưu trữ), quản lý danh mục, quản lý bài dự thi và xem thống kê tổng hợp.
- **Quản trị nền tảng**: Giám sát tổ chức/người dùng/chiến dịch, đình chỉ hoặc kích hoạt lại tài khoản, tra cứu nhật ký kiểm toán (audit logs).

### 1.2.2 Ngoài phạm vi (Out-of-Scope - MVP v1)
- Thanh toán, gói dịch vụ (subscription) và lập hóa đơn.
- Bình chọn ẩn danh (không đăng nhập) hoặc cho phép sửa/hủy/chuyển nhượng lượt bình chọn sau khi gửi.
- Cập nhật kết quả thời gian thực qua WebSocket.
- Kiến trúc Microservices, event streaming, hoặc bộ nhớ đệm Redis (chỉ bổ sung khi có số liệu đo lường thực tế chứng minh cần thiết).
- Ứng dụng di động native (iOS/Android).
- Xác minh danh tính nâng cao (eKYC) hoặc ràng buộc 1 người thực = 1 tài khoản.
- Ma trận phân quyền tùy chỉnh phức tạp và tính năng gửi lời mời tham gia tổ chức qua email.

### 1.3 Định nghĩa, thuật ngữ và từ viết tắt (Definitions, Acronyms, and Abbreviations)
- SRS: Software Requirements Specification (Đặc tả yêu cầu phần mềm).
- MVP: Minimum Viable Product (Sản phẩm khả dụng tối thiểu).
- Organization (Tổ chức): Đơn vị quản lý không gian làm việc độc lập chứa các chiến dịch bình chọn.
- Campaign (Chiến dịch): Một cuộc thi cụ thể có thời gian bắt đầu (StartAt) và kết thúc (EndAt).
- Submission (Bài dự thi): Đối tượng tham gia tranh tài trong một chiến dịch để nhận lượt bình chọn.
- UTC: Coordinated Universal Time (Giờ phối hợp quốc tế — chuẩn thời gian lưu trữ của hệ thống).

### 1.4 Tài liệu tham khảo (References)
- IEEE Std 830-1998, *IEEE Recommended Practice for Software Requirements Specifications*.

### 1.5 Cấu trúc tài liệu (Document Overview)
- Mục 1 giới thiệu mục đích, phạm vi, thuật ngữ và tài liệu tham khảo.
- Mục 2 mô tả bối cảnh, người dùng, ràng buộc, giả định và phụ thuộc của sản phẩm.
- Mục 3 đặc tả giao diện, yêu cầu chức năng, yêu cầu phi chức năng và các ràng buộc kỹ thuật.
- Mục 4 chứa bảng ánh xạ quy tắc nghiệp vụ và sơ đồ trạng thái chiến dịch.

## 2. Mô tả tổng thể (Overall Description)

### 2.1 Bối cảnh và kiến trúc sản phẩm (Product Perspective)
VoteNow là ứng dụng web theo mô hình Client–Server, gồm ba thành phần chính:

- **Frontend:** xây dựng bằng React, cung cấp giao diện công khai, khu vực tổ chức và khu vực quản trị nền tảng.
- **Backend:** xây dựng bằng Java, cung cấp REST API để xử lý nghiệp vụ, xác thực người dùng, kiểm tra quyền truy cập và trao đổi dữ liệu với cơ sở dữ liệu.
- **Cơ sở dữ liệu:** sử dụng PostgreSQL, một hệ quản trị cơ sở dữ liệu quan hệ, để lưu tài khoản, tổ chức, thành viên, chiến dịch, bài dự thi, lượt bình chọn và nhật ký kiểm toán.

Luồng xử lý tổng quát: trình duyệt gửi yêu cầu đến Frontend React; Frontend gọi REST API qua HTTPS; Backend Java xác thực yêu cầu, thực thi quy tắc nghiệp vụ và đọc/ghi dữ liệu qua cơ sở dữ liệu. Trình duyệt không kết nối trực tiếp đến cơ sở dữ liệu. Backend là nơi kiểm tra quyền và tính hợp lệ của dữ liệu; không xem trạng thái hiển thị trên Frontend là căn cứ quyết định nghiệp vụ.

### 2.2 Các chức năng chính của sản phẩm (Product Functions)
Ở mức tổng quan, hệ thống hỗ trợ:

- Đăng ký, đăng nhập và quản lý hồ sơ người dùng.
- Tạo tổ chức và quản lý thành viên, vai trò.
- Quản lý chiến dịch, danh mục và bài dự thi.
- Khám phá chiến dịch công khai, bình chọn và xem kết quả theo cấu hình.
- Quản trị người dùng, tổ chức, chiến dịch và nhật ký kiểm toán.

Chi tiết từng chức năng được mô tả tại Mục 3.

### 2.3 Đặc điểm người dùng và tác nhân (User Characteristics)
Hệ thống có các tác nhân sau:

- **Khách truy cập (Visitor):** chưa đăng nhập; xem chiến dịch và nội dung được công khai.
- **Người dùng bình chọn (Voter):** đã đăng nhập; có thể thực hiện các thao tác cá nhân và gửi bình chọn hợp lệ.
- **Chủ sở hữu tổ chức (Organization Owner):** quản lý thông tin tổ chức, thành viên, vai trò và các chiến dịch thuộc tổ chức.
- **Người tổ chức (Organizer):** quản lý chiến dịch, danh mục và bài dự thi theo quyền được cấp; không quản lý thành viên hoặc xóa tổ chức.
- **Quản trị viên nền tảng (Platform Admin):** quản trị ở phạm vi toàn hệ thống, bao gồm tra cứu dữ liệu, xử lý trạng thái tài khoản và xem nhật ký kiểm toán.

Một người dùng có thể đồng thời là Voter và thành viên của một hoặc nhiều tổ chức. Quyền thao tác trong tổ chức phụ thuộc vào tư cách thành viên và vai trò.

### 2.4 Môi trường vận hành (Operating Environment)
- **Phía người dùng:** trình duyệt web hiện đại có hỗ trợ JavaScript và HTTPS trên máy tính hoặc thiết bị di động.
- **Phía máy chủ:** môi trường có thể chạy ứng dụng Backend Java và Frontend React; cấu hình triển khai cụ thể được quy định trong tài liệu triển khai.
- **Cơ sở dữ liệu:** PostgreSQL có hỗ trợ giao dịch và ràng buộc toàn vẹn dữ liệu.
- **Giao tiếp:** Frontend và Backend trao đổi dữ liệu qua REST API, sử dụng JSON trên HTTPS.
- **Môi trường triển khai:** phát triển, kiểm thử và vận hành sử dụng các cấu hình riêng; thông tin bí mật được cung cấp qua cấu hình môi trường, không lưu trong mã nguồn.

### 2.5 Giả định và phụ thuộc (Assumptions and Dependencies)
- Người dùng có kết nối Internet và sử dụng trình duyệt tương thích.
- Dịch vụ máy chủ và cơ sở dữ liệu sẵn sàng trong thời gian hệ thống hoạt động.
- Hệ thống phụ thuộc vào dịch vụ gửi email để gửi liên kết xác minh đăng ký; người dùng cần truy cập được hộp thư đã đăng ký.
- Cơ sở dữ liệu hỗ trợ giao dịch và ràng buộc duy nhất để đảm bảo tính nhất quán khi ghi nhận bình chọn.
- Mọi thời điểm nghiệp vụ được xử lý và lưu trữ theo UTC.
- Người dùng tự bảo vệ thông tin đăng nhập; hệ thống không xác minh một người ngoài đời chỉ sở hữu một tài khoản.

### 2.6 Ràng buộc (Constraints)
- Phiên bản MVP sử dụng kiến trúc Modular Monolith: Backend Java được chia thành các mô-đun theo nghiệp vụ nhưng triển khai như một ứng dụng thống nhất; không triển khai Microservices.
- Các quy tắc nghiệp vụ và quyền truy cập phải được kiểm tra tại Backend; Frontend chỉ hỗ trợ nhập liệu và hiển thị kết quả.
- Lượt bình chọn yêu cầu người dùng đăng nhập; một người dùng không được bình chọn lặp lại cho cùng bài dự thi.
- Dữ liệu bình chọn đã ghi nhận không được sửa, hủy hoặc chuyển nhượng trong MVP.
- Thời gian xử lý bình chọn phải dựa trên thời gian UTC do Backend xác định.
- MVP không bao gồm thanh toán, ứng dụng di động native, WebSocket hoặc bình chọn ẩn danh.

### 2.7 Sơ đồ Use Case tổng quát

Sơ đồ dưới đây thể hiện các tác nhân và nhóm chức năng chính của hệ thống Let'sVote. Chi tiết từng yêu cầu được đặc tả tại các mục tương ứng ở Mục 3.

```mermaid
flowchart LR
    Visitor["Khách truy cập<br/>(Visitor)"]
    Voter["Người bình chọn<br/>(Voter)"]
    Owner["Chủ sở hữu tổ chức<br/>(Organization Owner)"]
    Organizer["Người tổ chức<br/>(Organizer)"]
    Admin["Quản trị viên nền tảng<br/>(Platform Admin)"]

    subgraph System["Hệ thống Let'sVote"]
        direction TB

        subgraph Public["Khám phá công khai"]
            UC_Browse([Xem và tìm kiếm chiến dịch])
            UC_Submissions([Xem bài dự thi])
            UC_Results([Xem bảng xếp hạng và kết quả])
        end

        subgraph Account["Tài khoản"]
            UC_Register([Đăng ký])
            UC_VerifyEmail([Xác minh email])
            UC_ResendVerification([Gửi lại email xác minh])
            UC_Login([Đăng nhập])
            UC_Logout([Đăng xuất])
            UC_Profile([Quản lý hồ sơ và mật khẩu])
            UC_Vote([Gửi bình chọn])
        end

        subgraph Organization["Quản lý tổ chức"]
            UC_CreateOrg([Tạo tổ chức])
            UC_ManageOrg([Cập nhật thông tin tổ chức])
            UC_Members([Quản lý thành viên và vai trò])
            UC_Campaign([Quản lý vòng đời chiến dịch])
            UC_Content([Quản lý danh mục và bài dự thi])
            UC_Stats([Xem thống kê tổ chức])
        end

        subgraph Administration["Quản trị nền tảng"]
            UC_Inspect([Tra cứu người dùng, tổ chức, chiến dịch])
            UC_Suspend([Đình chỉ / kích hoạt tài khoản])
            UC_Audit([Tra cứu nhật ký kiểm toán])
        end
    end

    Visitor --- UC_Browse
    Visitor --- UC_Submissions
    Visitor --- UC_Results
    Visitor --- UC_Register
    Visitor --- UC_VerifyEmail
    Visitor --- UC_ResendVerification
    Visitor --- UC_Login

    Voter --- UC_Login
    Voter --- UC_Logout
    Voter --- UC_Profile
    Voter --- UC_Vote
    Voter --- UC_Browse
    Voter --- UC_Submissions
    Voter --- UC_Results

    Owner --- UC_Login
    Owner --- UC_Logout
    Owner --- UC_CreateOrg
    Owner --- UC_ManageOrg
    Owner --- UC_Members
    Owner --- UC_Campaign
    Owner --- UC_Content
    Owner --- UC_Stats

    Organizer --- UC_Login
    Organizer --- UC_Logout
    Organizer --- UC_Campaign
    Organizer --- UC_Content
    Organizer --- UC_Stats

    Admin --- UC_Login
    Admin --- UC_Logout
    Admin --- UC_Inspect
    Admin --- UC_Suspend
    Admin --- UC_Audit
```

## 3. Đặc tả yêu cầu chức năng chi tiết

### 3.1 Quy ước và quy tắc kiểm tra dùng chung

- Mọi dữ liệu đầu vào phải được kiểm tra tại Backend. Lỗi đầu vào không hợp lệ trả về thông báo gắn với trường hoặc thao tác tương ứng; không lưu thay đổi một phần.
- Email được loại bỏ khoảng trắng ở đầu/cuối và chuẩn hóa không phân biệt chữ hoa/thường trước khi kiểm tra duy nhất. Email tối đa 254 ký tự và phải có cấu trúc địa chỉ email hợp lệ.
- Mật khẩu dài từ 8 đến 64 ký tự; không tự động loại bỏ khoảng trắng trong mật khẩu. Không ghi mật khẩu, token hoặc thông tin xác thực vào nhật ký.
- Tên hiển thị và tên tổ chức dài từ 2 đến 100 ký tự sau khi loại bỏ khoảng trắng ở đầu/cuối. Mô tả tổ chức là tùy chọn, tối đa 1.000 ký tự.
- Vai trò thành viên chỉ nhận một trong các giá trị `Owner` hoặc `Organizer`.
- Với các thao tác quản trị có lý do, lý do dài từ 10 đến 500 ký tự sau khi loại bỏ khoảng trắng ở đầu/cuối.
- Đăng ký yêu cầu xác minh email. Tài khoản ở trạng thái `PendingVerification` cho đến khi liên kết xác minh hợp lệ được sử dụng; liên kết chỉ dùng một lần và hết hạn sau 24 giờ. Người dùng có thể yêu cầu gửi lại liên kết; liên kết mới làm mất hiệu lực liên kết cũ.
- Tài khoản chưa xác minh không thể đăng nhập. Email không được thay đổi tại chức năng cập nhật hồ sơ; nếu cần đổi email, phải bổ sung luồng xác minh riêng.

### 3.2 Định danh, xác thực và hồ sơ (Auth & Profile)

#### FR-AUTH-01 — Đăng ký tài khoản

**Tác nhân:** Khách truy cập.

**Tiền điều kiện:**
- Người dùng chưa đăng nhập.
- Đăng ký mới: email chưa được sử dụng bởi tài khoản khác.
- Gửi lại liên kết: tài khoản tương ứng đang ở trạng thái `PendingVerification`.

**Luồng chính:**
1. Người dùng nhập email và mật khẩu.
2. Hệ thống kiểm tra định dạng email, tính duy nhất của email và chính sách mật khẩu.
3. Hệ thống băm mật khẩu bằng thuật toán an toàn, tạo tài khoản ở trạng thái `PendingVerification` và phát hành liên kết xác minh dùng một lần, có hiệu lực 24 giờ. Token phải khó đoán và không được ghi vào log.
4. Hệ thống gửi liên kết xác minh đến email đăng ký và thông báo người dùng cần xác minh để kích hoạt tài khoản.
5. Người dùng mở liên kết xác minh.
6. Hệ thống kiểm tra liên kết chưa hết hạn, chưa được sử dụng và thuộc tài khoản đang chờ xác minh; sau đó đánh dấu email đã xác minh và chuyển tài khoản sang trạng thái hoạt động.
7. Hệ thống thông báo xác minh thành công.

**Luồng gửi lại liên kết xác minh:**
1. Người dùng yêu cầu gửi lại và nhập email đăng ký.
2. Nếu tài khoản đang ở trạng thái `PendingVerification`, hệ thống phát hành liên kết mới, vô hiệu hóa liên kết cũ và gửi email mới.
3. Hệ thống luôn trả cùng một thông báo chung, không tiết lộ email có tài khoản hay trạng thái tài khoản hay không.

**Luồng phụ / Ngoại lệ:**
- 2a. Email hoặc mật khẩu không hợp lệ: hệ thống trả lỗi tương ứng và không tạo tài khoản.
- 2b. Email đã được đăng ký: hệ thống không tạo tài khoản trùng; phản hồi không tiết lộ trạng thái tài khoản. Người dùng có thể dùng luồng gửi lại liên kết xác minh.
- 3a. Không thể tạo tài khoản hoặc liên kết xác minh: hệ thống báo lỗi và không để lại tài khoản hoặc token ở trạng thái dở dang.
- 4a. Không gửi được email: tài khoản tiếp tục ở trạng thái `PendingVerification`; người dùng có thể yêu cầu gửi lại liên kết.
- 5a. Liên kết sai, hết hạn hoặc đã sử dụng: hệ thống từ chối xác minh và không kích hoạt tài khoản; người dùng có thể yêu cầu liên kết mới nếu tài khoản vẫn chờ xác minh.
- 6a. Không thể lưu trạng thái xác minh: tài khoản vẫn ở trạng thái `PendingVerification`; hệ thống báo lỗi và cho phép thử lại bằng liên kết còn hiệu lực.
- Gửi lại 2a. Email không thuộc tài khoản đang chờ xác minh hoặc tài khoản đã hoạt động: vẫn trả thông báo chung như luồng gửi lại thành công; không gửi email.
- Gửi lại 2b. Không gửi được email mới: tài khoản vẫn ở trạng thái `PendingVerification`; liên kết cũ đã bị vô hiệu hóa, người dùng có thể yêu cầu gửi lại sau.

**Hậu điều kiện:**
- Trước khi xác minh: tài khoản tồn tại ở trạng thái `PendingVerification`, không thể đăng nhập hoặc thực hiện thao tác cần xác thực.
- Xác minh thành công: email được xác minh và tài khoản chuyển sang trạng thái hoạt động.
- Thất bại khi tạo tài khoản: không tạo tài khoản hoặc liên kết xác minh dở dang; chỉ giá trị băm của mật khẩu được lưu.

**Quy tắc kiểm tra đầu vào:**
- Email bắt buộc, đúng cấu trúc địa chỉ email, tối đa 254 ký tự.
- Mật khẩu bắt buộc, dài 8–64 ký tự.
- Token xác minh phải khớp tài khoản, chưa được sử dụng và chưa quá 24 giờ kể từ lúc phát hành.
- Email trong yêu cầu gửi lại phải được chuẩn hóa và kiểm tra theo cùng quy tắc email đăng ký.
- Khi gửi lại, liên kết mới vô hiệu hóa mọi liên kết xác minh trước đó của tài khoản.

#### FR-AUTH-02 — Đăng nhập và đăng xuất

**Tác nhân:** Khách truy cập; người dùng đã đăng nhập khi đăng xuất.

**Tiền điều kiện:**
- Đăng nhập: tài khoản đã tồn tại, email đã xác minh và tài khoản không bị đình chỉ.
- Đăng xuất: người dùng có phiên đăng nhập hợp lệ.

**Luồng chính:**
1. Đăng nhập: người dùng nhập email và mật khẩu.
2. Hệ thống tìm tài khoản, kiểm tra trạng thái và so sánh mật khẩu với giá trị băm đã lưu.
3. Hệ thống tạo phiên xác thực và thông báo đăng nhập thành công.
4. Đăng xuất: người dùng yêu cầu đăng xuất.
5. Hệ thống vô hiệu hóa phiên hiện tại và xác nhận đăng xuất.

**Luồng phụ / Ngoại lệ:**
- 2a. Email hoặc mật khẩu không đúng: hệ thống từ chối đăng nhập với thông báo chung, không tiết lộ tài khoản nào tồn tại.
- 2b. Tài khoản bị đình chỉ: hệ thống từ chối đăng nhập.
- 2c. Tài khoản chưa xác minh email: hệ thống từ chối đăng nhập và cho phép yêu cầu gửi lại liên kết xác minh.
- 5a. Phiên đã hết hạn hoặc đã bị vô hiệu hóa: hệ thống xác nhận phiên không còn hiệu lực; không tạo phiên mới.

**Hậu điều kiện:**
- Đăng nhập thành công tạo phiên xác thực gắn với tài khoản.
- Đăng xuất thành công khiến phiên hiện tại không thể tiếp tục được sử dụng.

**Quy tắc kiểm tra đầu vào:**
- Email bắt buộc, đúng cấu trúc và tối đa 254 ký tự.
- Mật khẩu bắt buộc; không tự động cắt hoặc chuẩn hóa khoảng trắng.

#### FR-AUTH-03 — Xem và cập nhật hồ sơ cá nhân

**Tác nhân:** Người dùng đã đăng nhập.

**Tiền điều kiện:**
- Người dùng có phiên xác thực hợp lệ.
- Hồ sơ thuộc về chính tài khoản đang đăng nhập.

**Luồng chính:**
1. Người dùng yêu cầu xem hồ sơ.
2. Hệ thống trả về các trường hồ sơ được phép hiển thị, không bao gồm mật khẩu hoặc giá trị xác thực.
3. Người dùng cập nhật tên hiển thị.
4. Hệ thống kiểm tra dữ liệu, lưu thay đổi và trả về hồ sơ mới.

**Luồng phụ / Ngoại lệ:**
- 2a. Phiên không hợp lệ: hệ thống từ chối với lỗi chưa xác thực.
- 3a. Người dùng gửi trường không được phép sửa, bao gồm email hoặc trạng thái tài khoản: hệ thống từ chối thay đổi trường đó.
- 4a. Tên hiển thị không hợp lệ: hệ thống trả lỗi và giữ nguyên hồ sơ cũ.

**Hậu điều kiện:**
- Thành công: chỉ các trường được phép cập nhật được lưu.
- Thất bại: hồ sơ không thay đổi.

**Quy tắc kiểm tra đầu vào:**
- Tên hiển thị bắt buộc, dài 2–100 ký tự sau khi loại bỏ khoảng trắng đầu/cuối.
- Không chấp nhận nội dung chỉ gồm khoảng trắng hoặc ký tự điều khiển.

#### FR-AUTH-04 — Đổi mật khẩu

**Tác nhân:** Người dùng đã đăng nhập.

**Tiền điều kiện:**
- Người dùng có phiên xác thực hợp lệ.
- Tài khoản đang hoạt động.

**Luồng chính:**
1. Người dùng nhập mật khẩu hiện tại và mật khẩu mới.
2. Hệ thống xác minh mật khẩu hiện tại.
3. Hệ thống kiểm tra mật khẩu mới theo chính sách chung.
4. Hệ thống băm và lưu mật khẩu mới.
5. Hệ thống vô hiệu hóa các phiên đăng nhập khác của tài khoản và thông báo thành công.

**Luồng phụ / Ngoại lệ:**
- 2a. Mật khẩu hiện tại không đúng: hệ thống từ chối và không thay đổi mật khẩu.
- 3a. Mật khẩu mới không đạt chính sách: hệ thống trả lỗi tại trường mật khẩu mới.
- 4a. Không thể lưu mật khẩu: hệ thống báo lỗi và giữ mật khẩu cũ.

**Hậu điều kiện:**
- Thành công: mật khẩu mới có hiệu lực; các phiên khác bị vô hiệu hóa.
- Thất bại: mật khẩu cũ tiếp tục có hiệu lực.

**Quy tắc kiểm tra đầu vào:**
- Mật khẩu hiện tại và mật khẩu mới đều bắt buộc.
- Mật khẩu mới dài 8–64 ký tự và không được giống mật khẩu hiện tại.

#### FR-AUTH-05 — Chặn tài khoản bị đình chỉ

**Tác nhân:** Người dùng có tài khoản bị đình chỉ; hệ thống xác thực.

**Tiền điều kiện:**
- Tài khoản ở trạng thái `Suspended`.
- Người dùng thử đăng nhập hoặc gọi thao tác yêu cầu tài khoản hoạt động, bao gồm gửi bình chọn.

**Luồng chính:**
1. Hệ thống nhận yêu cầu đăng nhập hoặc yêu cầu cần xác thực.
2. Hệ thống kiểm tra trạng thái tài khoản ở Backend.
3. Hệ thống từ chối yêu cầu và không thực hiện thao tác nghiệp vụ.
4. Hệ thống vô hiệu hóa phiên đang hoạt động của tài khoản nếu phát hiện trạng thái đình chỉ.

**Luồng phụ / Ngoại lệ:**
- 2a. Không tìm thấy tài khoản hoặc phiên không hợp lệ: hệ thống từ chối theo quy tắc xác thực chung.
- 4a. Phiên đã bị vô hiệu hóa: tiếp tục từ chối yêu cầu; không phát sinh thay đổi dữ liệu.
- Người dùng vẫn có thể truy cập nội dung công khai không yêu cầu đăng nhập.

**Hậu điều kiện:**
- Không có phiên mới hoặc lượt bình chọn nào được tạo cho tài khoản bị đình chỉ.
- Dữ liệu nghiệp vụ hiện có của tài khoản không bị xóa.

**Quy tắc kiểm tra đầu vào:**
- Trạng thái tài khoản phải được đọc từ nguồn dữ liệu Backend, không tin trạng thái gửi từ Client.
- Mọi thao tác cần tài khoản hoạt động phải kiểm tra trạng thái; không chỉ kiểm tra tại thời điểm đăng nhập.

### 3.3 Tổ chức và thành viên (Organization & Members)

#### FR-ORG-01 — Tạo tổ chức

**Tác nhân:** Người dùng đã đăng nhập.

**Tiền điều kiện:**
- Người dùng có phiên xác thực hợp lệ và tài khoản đang hoạt động.

**Luồng chính:**
1. Người dùng nhập tên tổ chức và mô tả tùy chọn.
2. Hệ thống kiểm tra dữ liệu đầu vào.
3. Hệ thống tạo tổ chức và thực hiện gán người tạo làm Owner theo FR-ORG-02 trong cùng giao dịch.
4. Hệ thống trả thông tin tổ chức vừa tạo.

**Luồng phụ / Ngoại lệ:**
- 2a. Tên hoặc mô tả không hợp lệ: hệ thống báo lỗi và không tạo tổ chức.
- 3a. Không thể tạo tổ chức hoặc tư cách Owner: hệ thống hủy toàn bộ giao dịch, không để lại tổ chức chưa có Owner.

**Hậu điều kiện:**
- Thành công: tổ chức tồn tại và người tạo là Owner.
- Thất bại: không phát sinh tổ chức hoặc tư cách thành viên dở dang.

**Quy tắc kiểm tra đầu vào:**
- Tên tổ chức bắt buộc, dài 2–100 ký tự.
- Mô tả tùy chọn, tối đa 1.000 ký tự.

#### FR-ORG-02 — Gán Owner cho người tạo

**Tác nhân:** Hệ thống; được kích hoạt khi tạo tổ chức thành công.

**Tiền điều kiện:**
- Yêu cầu tạo tổ chức hợp lệ.
- Người tạo là người dùng đã xác thực và đang hoạt động.

**Luồng chính:**
1. Hệ thống tạo bản ghi thành viên liên kết người tạo với tổ chức mới.
2. Hệ thống gán vai trò `Owner`.
3. Hệ thống xác nhận việc tạo tổ chức và tư cách Owner trong cùng giao dịch.

**Luồng phụ / Ngoại lệ:**
- 1a. Bản ghi thành viên không thể được tạo: hệ thống rollback việc tạo tổ chức.
- 2a. Vai trò không hợp lệ: hệ thống rollback toàn bộ giao dịch.

**Hậu điều kiện:**
- Mỗi tổ chức mới có ít nhất một thành viên là Owner.
- Không tạo được tổ chức mới mà không có Owner.

**Quy tắc kiểm tra đầu vào:**
- Tổ chức và người dùng phải tồn tại.
- Vai trò được gán phải là `Owner`; Client không được tự chọn vai trò cho người tạo.

#### FR-ORG-03 — Cập nhật thông tin tổ chức

**Tác nhân:** Organization Owner.

**Tiền điều kiện:**
- Người dùng đã đăng nhập.
- Người dùng là Owner của tổ chức cần cập nhật.

**Luồng chính:**
1. Owner chọn tổ chức và gửi thông tin cần cập nhật.
2. Hệ thống xác minh tư cách Owner tại Backend.
3. Hệ thống kiểm tra tên và mô tả.
4. Hệ thống lưu thay đổi và trả thông tin mới.

**Luồng phụ / Ngoại lệ:**
- 2a. Người dùng không phải Owner: hệ thống từ chối, không thay đổi dữ liệu.
- 3a. Dữ liệu không hợp lệ: hệ thống trả lỗi tương ứng.
- Tổ chức không tồn tại hoặc không thuộc phạm vi truy cập: hệ thống từ chối yêu cầu.

**Hậu điều kiện:**
- Thành công: chỉ các trường hợp lệ được phép sửa của tổ chức được cập nhật.
- Thất bại: thông tin tổ chức được giữ nguyên.

**Quy tắc kiểm tra đầu vào:**
- Tên tổ chức bắt buộc, dài 2–100 ký tự.
- Mô tả tùy chọn, tối đa 1.000 ký tự.
- Không cho phép Client thay đổi ID tổ chức, chủ sở hữu hệ thống hoặc dữ liệu kiểm toán.

#### FR-ORG-04 — Quản lý thành viên và vai trò

**Tác nhân:** Organization Owner.

**Tiền điều kiện:**
- Người dùng đã đăng nhập và là Owner của tổ chức.
- Tài khoản được thêm vào tổ chức đã đăng ký trong hệ thống; MVP không gửi lời mời qua email.

**Luồng chính:**
1. Owner chọn thao tác thêm thành viên, xóa thành viên hoặc đổi vai trò.
2. Hệ thống xác minh Owner và kiểm tra thành viên mục tiêu.
3. Khi thêm, Owner chọn tài khoản đã tồn tại và vai trò `Owner` hoặc `Organizer`.
4. Khi xóa, hệ thống gỡ tư cách thành viên của tài khoản mục tiêu.
5. Khi đổi vai trò, hệ thống cập nhật vai trò thành viên.
6. Hệ thống lưu thay đổi và thông báo kết quả.

**Luồng phụ / Ngoại lệ:**
- 2a. Người thực hiện không phải Owner: hệ thống từ chối.
- 3a. Tài khoản mục tiêu không tồn tại, đã là thành viên hoặc đang bị đình chỉ: hệ thống từ chối thêm.
- 4a. Thao tác sẽ xóa hoặc hạ quyền Owner cuối cùng: hệ thống từ chối để tổ chức không mất Owner.
- 5a. Vai trò không thuộc danh sách cho phép: hệ thống từ chối.
- 6a. Thay đổi thất bại: giữ nguyên tư cách và vai trò hiện tại.

**Hậu điều kiện:**
- Thành công: tư cách thành viên hoặc vai trò được cập nhật theo đúng yêu cầu.
- Mọi thay đổi vai trò được ghi nhật ký kiểm toán theo FR-ADMIN-01.

**Quy tắc kiểm tra đầu vào:**
- Tài khoản mục tiêu phải là tài khoản đã tồn tại; không nhận địa chỉ email để gửi lời mời.
- Vai trò chỉ nhận `Owner` hoặc `Organizer`.
- Tổ chức phải luôn còn ít nhất một Owner đang hoạt động.

#### FR-ORG-05 — Kiểm soát truy cập dữ liệu tổ chức

**Tác nhân:** Người dùng đã đăng nhập; Backend kiểm tra quyền.

**Tiền điều kiện:**
- Người dùng gửi yêu cầu truy cập dữ liệu quản trị thuộc một tổ chức.

**Luồng chính:**
1. Backend xác thực người dùng.
2. Backend kiểm tra người dùng có tư cách thành viên của đúng tổ chức và vai trò cần thiết cho thao tác hay không.
3. Nếu đủ quyền, Backend thực hiện thao tác và chỉ trả dữ liệu thuộc phạm vi tổ chức đó.

**Luồng phụ / Ngoại lệ:**
- 1a. Chưa đăng nhập hoặc phiên không hợp lệ: từ chối với lỗi chưa xác thực.
- 2a. Không phải thành viên hoặc không đủ vai trò: từ chối với lỗi không đủ quyền; không trả dữ liệu quản trị của tổ chức.
- 2b. Tổ chức không tồn tại: từ chối yêu cầu; không thực hiện thay đổi dữ liệu.

**Hậu điều kiện:**
- Thành công: thao tác chỉ ảnh hưởng dữ liệu thuộc tổ chức được cấp quyền.
- Thất bại: dữ liệu không bị đọc hoặc thay đổi trái phép.

**Quy tắc kiểm tra đầu vào:**
- ID tổ chức lấy từ yêu cầu phải được kiểm tra quyền ở Backend trên mọi thao tác.
- Không tin ID tổ chức, vai trò hoặc tư cách thành viên do Client tự gửi.
- Nội dung công khai được phép xem theo quy tắc công khai; quy tắc này không cấp quyền truy cập dữ liệu quản trị nội bộ.

### 3.4 Quản trị nền tảng (Platform Admin)

> Trong SRS này, FR-ADMIN-03 được dùng cho đình chỉ/kích hoạt tài khoản theo phạm vi công việc. Quy tắc cô lập dữ liệu tổ chức được mô tả ở FR-ORG-05.

#### FR-ADMIN-01 — Ghi nhật ký kiểm toán

**Tác nhân:** Hệ thống; được kích hoạt bởi thao tác nghiệp vụ cần kiểm toán.

**Tiền điều kiện:**
- Một thao tác được bảo vệ đã được người dùng có quyền yêu cầu.
- Thao tác thuộc một trong các loại: công bố/tạm dừng/tiếp tục/lưu trữ chiến dịch, thay đổi vai trò thành viên, đình chỉ/kích hoạt tài khoản.

**Luồng chính:**
1. Hệ thống xác thực tác nhân và kiểm tra quyền thực hiện thao tác.
2. Hệ thống thực hiện thao tác nghiệp vụ.
3. Hệ thống ghi sự kiện kiểm toán gồm tác nhân, hành động, đối tượng, thời điểm UTC, kết quả và lý do nếu có.
4. Hệ thống chỉ trả thành công khi thay đổi nghiệp vụ và sự kiện kiểm toán được lưu thành công.

**Luồng phụ / Ngoại lệ:**
- 1a. Tác nhân không đủ quyền: từ chối thao tác; không ghi sự kiện thành công.
- 2a. Thao tác nghiệp vụ thất bại: không ghi sự kiện thành công; có thể ghi nhận sự kiện thất bại nếu chính sách logging hỗ trợ.
- 3a. Không lưu được nhật ký: rollback thao tác nghiệp vụ để không xảy ra thay đổi quản trị không thể kiểm toán.

**Hậu điều kiện:**
- Thành công: thao tác và nhật ký tương ứng được lưu nhất quán.
- Nhật ký đã ghi không được sửa hoặc xóa qua giao diện người dùng.

**Quy tắc kiểm tra đầu vào:**
- Thời điểm ghi theo UTC; đối tượng và tác nhân phải xác định được.
- Không ghi mật khẩu, token, bí mật xác thực hoặc dữ liệu nhạy cảm không cần thiết.
- Lý do, nếu được cung cấp, dài 10–500 ký tự.

#### FR-ADMIN-02 — Tra cứu tài nguyên và nhật ký toàn nền tảng

**Tác nhân:** Platform Admin.

**Tiền điều kiện:**
- Người dùng đã đăng nhập bằng tài khoản có vai trò Platform Admin.
- Tài khoản đang hoạt động.

**Luồng chính:**
1. Admin chọn loại dữ liệu cần tra cứu: người dùng, tổ chức, chiến dịch hoặc nhật ký kiểm toán.
2. Admin nhập bộ lọc và thông tin phân trang nếu cần.
3. Hệ thống xác minh quyền Admin và kiểm tra bộ lọc.
4. Hệ thống trả danh sách trong phạm vi toàn nền tảng, chỉ gồm trường được phép xem.

**Luồng phụ / Ngoại lệ:**
- 3a. Người dùng không phải Platform Admin hoặc tài khoản bị đình chỉ: từ chối truy cập.
- 3b. Bộ lọc không hợp lệ: trả lỗi đầu vào; không thực hiện truy vấn.
- 4a. Không có kết quả: trả danh sách rỗng, không coi là lỗi hệ thống.

**Hậu điều kiện:**
- Thành công: dữ liệu chỉ được đọc, không bị thay đổi bởi thao tác tra cứu.
- Thất bại: không tiết lộ dữ liệu quản trị cho người không có quyền.

**Quy tắc kiểm tra đầu vào:**
- Từ khóa tìm kiếm tùy chọn, tối đa 100 ký tự.
- Số trang bắt đầu từ 1; kích thước trang từ 1–100 bản ghi.
- Nếu lọc theo khoảng thời gian, ngày bắt đầu không được sau ngày kết thúc; thời gian được hiểu theo UTC.
- Kết quả không bao gồm mật khẩu, token hoặc bí mật xác thực.

#### FR-ADMIN-03 — Đình chỉ hoặc kích hoạt lại tài khoản

**Tác nhân:** Platform Admin.

**Tiền điều kiện:**
- Admin đã đăng nhập bằng tài khoản Platform Admin đang hoạt động.
- Tài khoản mục tiêu tồn tại.
- Thao tác không làm đình chỉ chính Admin đang thực hiện, Platform Admin hoạt động cuối cùng hoặc Owner đang hoạt động cuối cùng của một tổ chức.

**Luồng chính:**
1. Admin chọn tài khoản và thao tác đình chỉ hoặc kích hoạt lại.
2. Admin nhập lý do và xác nhận thao tác.
3. Hệ thống kiểm tra quyền, trạng thái mục tiêu và lý do.
4. Hệ thống cập nhật trạng thái tài khoản.
5. Khi đình chỉ, hệ thống vô hiệu hóa các phiên đăng nhập hiện có của tài khoản mục tiêu.
6. Hệ thống ghi nhật ký theo FR-ADMIN-01 và trả kết quả.

**Luồng phụ / Ngoại lệ:**
- 3a. Người thực hiện không phải Platform Admin: từ chối.
- 3b. Tài khoản mục tiêu không tồn tại: trả lỗi không tìm thấy.
- 3c. Thao tác sẽ đình chỉ chính người thực hiện hoặc Platform Admin hoạt động cuối cùng: từ chối.
- 3d. Thao tác sẽ đình chỉ Owner hoạt động cuối cùng của một tổ chức: từ chối cho đến khi tổ chức có Owner hoạt động khác.
- 3e. Tài khoản đã ở trạng thái đích: trả kết quả không thay đổi trạng thái và không tạo sự kiện thay đổi trùng lặp.
- 4a. Không thể cập nhật trạng thái hoặc ghi nhật ký: rollback thay đổi.

**Hậu điều kiện:**
- Đình chỉ thành công: tài khoản không thể đăng nhập hoặc thực hiện thao tác yêu cầu tài khoản hoạt động; dữ liệu hiện có không bị xóa.
- Kích hoạt thành công: tài khoản có thể đăng nhập lại; các phiên cũ không tự được khôi phục.
- Thao tác thành công được ghi trong nhật ký kiểm toán.

**Quy tắc kiểm tra đầu vào:**
- ID tài khoản mục tiêu là bắt buộc và phải tham chiếu tài khoản tồn tại.
- Lý do bắt buộc, dài 10–500 ký tự.
- Trạng thái chỉ nhận `Active` hoặc `Suspended`; Client không được tự gửi trạng thái ngoài hai giá trị này.