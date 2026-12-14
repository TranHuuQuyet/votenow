# Đặc tả yêu cầu phần mềm (SRS) - VoteNow

- **Mã tài liệu**: SRS-VOTENOW
- **Trạng thái**: bản nháp cơ sở (Baseline Draft)
- **Phiên bản sản phẩm**: MVP v1
- **Ngày cập nhật**: 2026-12-14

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
- Mục 3 đặc tả yêu cầu chức năng, luồng xử lý và quy tắc kiểm tra đầu vào.
- Mục 4 chuẩn hóa quy tắc nghiệp vụ, sơ đồ trạng thái chiến dịch và yêu cầu phi chức năng có tiêu chí đo lường.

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

### 3.5 Chiến dịch, danh mục và bài dự thi (Campaign, Category & Entry)

**Mô hình dữ liệu và trạng thái dùng chung:**
- Campaign thuộc đúng một Organization; có tiêu đề, slug, mô tả, `StartAt`, `EndAt`, trạng thái và thiết lập hiển thị kết quả.
- Category thuộc đúng một Campaign. Entry thuộc đúng một Campaign và có thể thuộc tối đa một Category của chính Campaign đó.
- Trạng thái Entry: `Draft`, `Published` hoặc `Unpublished`. Chỉ Entry `Published` mới nhận bình chọn mới; việc ẩn Entry không xóa các bình chọn đã ghi nhận.
- Các thao tác quản trị Campaign, Category và Entry yêu cầu thành viên tổ chức có vai trò `Owner` hoặc `Organizer`, trừ khi yêu cầu cụ thể giới hạn Owner.

#### FR-CAM-01 — Tạo và chỉnh sửa chiến dịch nháp

**Tác nhân:** Owner hoặc Organizer.

**Tiền điều kiện:** Người dùng đã đăng nhập, tài khoản đang hoạt động và có quyền trong Organization đích.

**Luồng chính:**
1. Người dùng chọn tạo Campaign hoặc mở một Campaign đang ở `Draft` để chỉnh sửa.
2. Người dùng nhập thông tin Campaign và gửi yêu cầu.
3. Backend kiểm tra quyền, dữ liệu và tính duy nhất của slug trong Organization.
4. Backend tạo hoặc cập nhật Campaign ở trạng thái `Draft`, rồi trả về dữ liệu đã chuẩn hóa.

**Luồng phụ / Ngoại lệ:**
- 3a. Không có quyền, Organization không tồn tại hoặc Campaign không thuộc Organization được chọn: từ chối, không thay đổi dữ liệu.
- 3b. Dữ liệu không hợp lệ hoặc slug bị trùng: trả lỗi gắn với trường tương ứng.
- 4a. Lưu thất bại: không lưu một phần thay đổi; Campaign giữ dữ liệu trước đó.
- Campaign không ở `Draft`: yêu cầu sửa cấu hình bị từ chối; thay đổi lịch trình hoặc trạng thái phải theo FR-CAM-07.

**Hậu điều kiện:** Thành công tạo/cập nhật cấu hình Campaign ở `Draft`; thất bại không làm thay đổi cấu hình đã lưu.

**Quy tắc kiểm tra đầu vào:** Áp dụng giới hạn tiêu đề, slug, mô tả, thời gian và thiết lập hiển thị tại FR-CAM-02. ID Organization lấy từ yêu cầu phải được kiểm tra quyền ở Backend.

#### FR-CAM-02 — Trường chiến dịch và kiểm tra cấu hình

**Tác nhân:** Owner hoặc Organizer; Backend kiểm tra dữ liệu.

**Tiền điều kiện:** Campaign đang ở `Draft`, hoặc người dùng đang thực hiện chuyển trạng thái được phép mà cần kiểm tra cấu hình.

**Luồng chính:**
1. Người dùng nhập hoặc cập nhật tiêu đề, slug, mô tả, lịch trình và thiết lập hiển thị kết quả.
2. Backend chuẩn hóa khoảng trắng đầu/cuối, kiểm tra từng trường và chuẩn hóa thời điểm sang UTC.
3. Backend kiểm tra slug duy nhất trong Organization và lưu cấu hình hợp lệ.

**Luồng phụ / Ngoại lệ:**
- 2a. Một hoặc nhiều trường không hợp lệ: trả danh sách lỗi theo trường; không lưu bất kỳ trường nào.
- 3a. Hai yêu cầu đồng thời tạo cùng slug: chỉ một yêu cầu thành công; yêu cầu còn lại nhận lỗi xung đột.
- Thay đổi thiết lập sau khi đã có bình chọn phải tuân theo BR-13 và không được xóa hoặc sửa dữ liệu bình chọn.

**Hậu điều kiện:** Cấu hình hợp lệ được lưu với thời điểm UTC; cấu hình không hợp lệ không làm thay đổi dữ liệu hiện có.

**Quy tắc kiểm tra đầu vào:**
- Tiêu đề bắt buộc, dài 3–120 ký tự sau khi trim; không chấp nhận nội dung chỉ gồm khoảng trắng hoặc ký tự điều khiển.
- Slug bắt buộc, dài 1–80 ký tự, chỉ gồm chữ thường ASCII, chữ số và dấu gạch nối; không bắt đầu/kết thúc bằng dấu gạch nối và không có hai dấu gạch nối liên tiếp. Regex: `^[a-z0-9]+(?:-[a-z0-9]+)*$`. Slug duy nhất trong cùng Organization.
- Mô tả tùy chọn, tối đa 5.000 ký tự sau khi trim.
- `StartAt` và `EndAt` bắt buộc trước khi công bố; đầu vào theo ISO 8601/RFC 3339 có `Z` hoặc offset rõ ràng, Backend chuẩn hóa và lưu UTC. Không chấp nhận thời gian không có múi giờ.
- `EndAt` phải sau `StartAt`; thời điểm công bố phải trước `EndAt`. Khoảng bình chọn hợp lệ là `StartAt <= now_UTC < EndAt`.
- Thiết lập hiển thị kết quả chỉ nhận `Live`, `AfterEnd` hoặc `Hidden`; giá trị mặc định là `Live` nếu người tạo không chọn.

#### FR-CAM-03 — Quản lý danh mục

**Tác nhân:** Owner hoặc Organizer.

**Tiền điều kiện:** Người dùng có quyền quản lý Campaign chứa Category; Campaign tồn tại và chưa ở `Archived`.

**Luồng chính:**
1. Người dùng tạo, chỉnh sửa, sắp xếp hoặc xóa Category trong Campaign.
2. Backend kiểm tra quyền, quan hệ Campaign–Category và dữ liệu đầu vào.
3. Backend lưu thao tác và trả về danh sách Category thuộc Campaign.

**Luồng phụ / Ngoại lệ:**
- 2a. Category tham chiếu Campaign khác hoặc người dùng không có quyền: từ chối thao tác.
- 2b. Tên Category trùng sau chuẩn hóa trong cùng Campaign: trả lỗi xung đột.
- 2c. Xóa Category đang được Entry tham chiếu: từ chối; người dùng phải chuyển hoặc bỏ liên kết Category khỏi Entry trước.
- 3a. Lưu thất bại: giữ nguyên Category và thứ tự trước thao tác.

**Hậu điều kiện:** Category chỉ được tạo/sửa/xóa trong Campaign sở hữu nó; không có Category mồ côi hoặc Entry bị mất liên kết ngoài ý muốn.

**Quy tắc kiểm tra đầu vào:** Tên bắt buộc, 2–80 ký tự sau khi trim; mô tả tùy chọn tối đa 500 ký tự; thứ tự hiển thị là số nguyên không âm. Tên duy nhất trong Campaign sau khi trim và so sánh không phân biệt hoa/thường.

#### FR-CAM-04 — Quản lý bài dự thi và quan hệ danh mục

**Tác nhân:** Owner hoặc Organizer.

**Tiền điều kiện:** Người dùng có quyền quản lý Campaign; Campaign tồn tại và chưa ở `Archived`.

**Luồng chính:**
1. Người dùng tạo hoặc chỉnh sửa Entry, chọn Campaign và tùy chọn một Category của Campaign đó.
2. Backend xác thực quyền, kiểm tra quan hệ, nội dung và slug Entry.
3. Backend lưu Entry mặc định ở `Draft` khi tạo mới và trả dữ liệu đã lưu.

**Luồng phụ / Ngoại lệ:**
- 2a. Category không thuộc Campaign của Entry, Campaign không tồn tại hoặc người dùng không có quyền: từ chối và không lưu.
- 2b. Slug Entry đã được dùng trong Campaign: trả lỗi xung đột.
- 2c. Entry đã có bình chọn: không cho xóa cứng hoặc chuyển sang Campaign khác; có thể chỉnh nội dung theo quyền và giữ nguyên lịch sử bình chọn.
- 3a. Lưu thất bại: không tạo Entry dở dang hoặc thay đổi một phần.

**Hậu điều kiện:** Entry gắn với đúng một Campaign và không quá một Category hợp lệ; Entry mới ở trạng thái `Draft`.

**Quy tắc kiểm tra đầu vào:** Tiêu đề bắt buộc, 3–150 ký tự sau khi trim; slug bắt buộc, 1–80 ký tự và tuân theo regex `^[a-z0-9]+(?:-[a-z0-9]+)*$`, duy nhất trong Campaign. Mô tả tùy chọn tối đa 5.000 ký tự. URL nội dung đa phương tiện, nếu có, phải là HTTPS và tối đa 2.048 ký tự. Campaign ID và Category ID phải được kiểm tra quan hệ ở Backend.

#### FR-CAM-05 — Công bố và ẩn bài dự thi

**Tác nhân:** Owner hoặc Organizer.

**Tiền điều kiện:** Người dùng có quyền quản lý Entry; Entry thuộc Campaign chưa ở `Archived`.

**Luồng chính:**
1. Người dùng yêu cầu công bố hoặc ẩn Entry.
2. Backend xác minh quyền, kiểm tra nội dung bắt buộc và trạng thái Campaign.
3. Backend chuyển trạng thái Entry sang `Published` hoặc `Unpublished`, rồi ghi nhận thao tác kiểm toán khi thuộc phạm vi FR-ADMIN-01.

**Luồng phụ / Ngoại lệ:**
- 2a. Entry thiếu tiêu đề hoặc nội dung bắt buộc, đã bị xóa, hoặc không thuộc Campaign: từ chối công bố.
- 2b. Campaign đã `Archived`: từ chối thay đổi trạng thái Entry.
- 3a. Không thể lưu trạng thái hoặc nhật ký kiểm toán: rollback thay đổi.
- Ẩn Entry đã có bình chọn không xóa lượt bình chọn; lượt đã ghi vẫn được tính theo BR-12.

**Hậu điều kiện:** Entry `Published` có thể được hiển thị theo chính sách công khai và đủ điều kiện nhận bình chọn khi các điều kiện FR-VOTE đều thỏa mãn; Entry bị ẩn không nhận bình chọn mới.

**Quy tắc kiểm tra đầu vào:** Trạng thái chỉ nhận `Draft`, `Published` hoặc `Unpublished`; không nhận trạng thái tùy ý từ Client. Mọi kiểm tra được thực hiện tại Backend.

#### FR-CAM-06 — Công bố chiến dịch

**Tác nhân:** Owner hoặc Organizer.

**Tiền điều kiện:** Người dùng có quyền quản lý Campaign; Campaign đang ở `Draft`; thời điểm hiện tại lấy từ đồng hồ Backend UTC.

**Luồng chính:**
1. Người dùng yêu cầu công bố Campaign.
2. Backend kiểm tra cấu hình theo FR-CAM-02, bảo đảm `EndAt > now_UTC` và có ít nhất một Entry `Published`.
3. Backend kiểm tra các quan hệ và điều kiện toàn vẹn; ghi sự kiện kiểm toán.
4. Nếu `StartAt > now_UTC`, chuyển Campaign sang `Scheduled`; nếu `StartAt <= now_UTC < EndAt`, chuyển sang `Active`.
5. Backend trả trạng thái mới và thời điểm hiệu lực.

**Luồng phụ / Ngoại lệ:**
- 2a. Cấu hình thiếu/sai, chưa có Entry đã công bố hoặc `EndAt <= now_UTC`: từ chối; Campaign giữ `Draft`.
- 3a. Không thể ghi nhật ký hoặc lưu chuyển trạng thái: rollback toàn bộ thay đổi.
- 4a. Hai yêu cầu công bố đồng thời: chỉ một lần chuyển trạng thái được chấp nhận; yêu cầu còn lại nhận lỗi xung đột hoặc trạng thái hiện tại.

**Hậu điều kiện:** Công bố thành công đưa Campaign sang `Scheduled` hoặc `Active`; thất bại giữ nguyên `Draft` và không phát sinh trạng thái nửa chừng.

**Quy tắc kiểm tra đầu vào:** `StartAt` và `EndAt` là thời điểm ISO 8601 có timezone, đã chuẩn hóa UTC; bắt buộc `StartAt < EndAt` và `now_UTC < EndAt`. Không dựa vào đồng hồ Client hoặc job nền để quyết định tính hợp lệ.

#### FR-CAM-07 — Chuyển trạng thái vòng đời chiến dịch

**Tác nhân:** Owner hoặc Organizer; bộ xử lý thời gian của Backend.

**Tiền điều kiện:** Campaign tồn tại; thao tác do thành viên có quyền yêu cầu hoặc phát sinh từ điều kiện thời gian UTC.

**Luồng chính:**
1. Backend đọc trạng thái hiện tại và `now_UTC` từ nguồn thời gian hệ thống.
2. Với thao tác người dùng, Backend xác minh quyền và chuyển đổi được phép theo sơ đồ trạng thái Mục 4.2.
3. Tự động chuyển `Scheduled`/`Active`/`Paused` sang `Ended` khi `now_UTC >= EndAt`, hoặc chuyển `Scheduled` sang `Active` khi `now_UTC >= StartAt` và `now_UTC < EndAt`.
4. Backend lưu trạng thái, thời điểm và tác nhân; ghi nhật ký cho chuyển đổi do người dùng thực hiện.

**Luồng phụ / Ngoại lệ:**
- 2a. Chuyển đổi không có trong sơ đồ, người dùng không đủ quyền hoặc Campaign đã `Archived`: từ chối, không thay đổi trạng thái.
- 2b. Tiếp tục từ `Paused` khi `now_UTC >= EndAt`: chuyển sang `Ended`, không chuyển lại `Active`.
- 3a. Job nền chậm hoặc không chạy: mọi yêu cầu đọc/bình chọn vẫn tính trạng thái hiệu lực từ `now_UTC`; việc chính xác không phụ thuộc job nền.
- 4a. Không lưu được trạng thái hoặc nhật ký bắt buộc: thao tác quản trị bị rollback; điều kiện thời gian vẫn được kiểm tra lại trong yêu cầu kế tiếp.

**Hậu điều kiện:** Trạng thái tuân theo sơ đồ; `Ended` không thể mở lại; `Archived` là trạng thái cuối cùng trong MVP.

**Quy tắc kiểm tra đầu vào:** Chỉ nhận lệnh rõ ràng `publish`, `pause`, `resume`, `end` hoặc `archive`; không cho Client gửi trực tiếp trạng thái đích. So sánh thời gian dùng UTC với biên đóng/mở `StartAt <= now_UTC < EndAt`.

### 3.6 Bình chọn và bảng xếp hạng (Voting & Leaderboard)

#### FR-VOTE-01 — Xác thực điều kiện người bình chọn

**Tác nhân:** Voter; Backend.

**Tiền điều kiện:** Voter gửi yêu cầu bình chọn cho một Entry.

**Luồng chính:**
1. Backend xác thực phiên và lấy User ID từ danh tính đã xác thực.
2. Backend xác nhận tài khoản đang hoạt động và email đã xác minh.
3. Khi đủ điều kiện, Backend tiếp tục kiểm tra Campaign, Entry và tính duy nhất theo FR-VOTE-02–08.

**Luồng phụ / Ngoại lệ:**
- 1a. Chưa đăng nhập hoặc phiên không hợp lệ: từ chối với lỗi chưa xác thực.
- 2a. Tài khoản chưa xác minh, bị đình chỉ hoặc không hoạt động: từ chối, không tạo Vote.
- Client gửi User ID khác với danh tính phiên: bỏ qua giá trị Client hoặc từ chối; tuyệt đối không ghi nhận thay cho tài khoản khác.

**Hậu điều kiện:** Chỉ tài khoản xác thực, đã xác minh và đang hoạt động được tiếp tục quy trình; lỗi không tạo dữ liệu bình chọn.

**Quy tắc kiểm tra đầu vào:** User ID chỉ lấy từ ngữ cảnh xác thực phía Backend; kiểm tra trạng thái tài khoản tại thời điểm ghi Vote.

#### FR-VOTE-02 — Giới hạn một lượt bình chọn cho mỗi Entry

**Tác nhân:** Voter đã đủ điều kiện; Backend.

**Tiền điều kiện:** FR-VOTE-01 hợp lệ; Voter chưa có Vote cho cặp Campaign–Entry mục tiêu.

**Luồng chính:**
1. Backend xác định Campaign của Entry từ dữ liệu lưu trữ, không tin Campaign ID do Client chỉ định.
2. Backend kiểm tra chưa tồn tại Vote của User cho Entry trong Campaign.
3. Backend ghi một Vote gắn với User, Campaign, Entry và thời điểm UTC trong giao dịch.
4. Backend xác nhận thành công một lần.

**Luồng phụ / Ngoại lệ:**
- 2a. Vote đã tồn tại: từ chối yêu cầu trùng theo FR-VOTE-08, không tăng bộ đếm.
- 3a. Yêu cầu đồng thời vượt qua bước kiểm tra ứng dụng: ràng buộc duy nhất tại cơ sở dữ liệu chỉ cho phép một giao dịch thành công.
- 3b. Giao dịch thất bại: không lưu Vote hoặc tăng số liệu một phần.

**Hậu điều kiện:** Tối đa một Vote tồn tại cho mỗi cặp User–Entry; Vote đã lưu không bị sửa/xóa theo FR-VOTE-06.

**Quy tắc kiểm tra đầu vào:** Ràng buộc duy nhất tối thiểu là `(user_id, entry_id)`; Entry xác định duy nhất Campaign của nó. Backend phải kiểm tra Entry thuộc Campaign hợp lệ trước khi ghi.

#### FR-VOTE-03 — Bình chọn nhiều bài dự thi khác nhau

**Tác nhân:** Voter đã đủ điều kiện.

**Tiền điều kiện:** Voter có thể gửi Vote cho một Entry khác trong cùng Campaign; từng Entry phải thỏa các điều kiện FR-VOTE-04 và FR-VOTE-05.

**Luồng chính:**
1. Voter gửi yêu cầu bình chọn cho một Entry khác chưa từng bình chọn.
2. Backend kiểm tra điều kiện của Campaign và Entry.
3. Backend ghi Vote riêng cho Entry đó theo FR-VOTE-02.

**Luồng phụ / Ngoại lệ:**
- 1a. Entry đã được Voter bình chọn: từ chối riêng yêu cầu này; các Vote hợp lệ trước đó không bị ảnh hưởng.
- 2a. Entry thuộc Campaign khác, không công khai hoặc không đủ điều kiện: từ chối.

**Hậu điều kiện:** Một Voter được có Vote cho nhiều Entry khác nhau trong một Campaign; mỗi Entry vẫn giới hạn tối đa một Vote của Voter.

**Quy tắc kiểm tra đầu vào:** Không áp dụng giới hạn tổng số Entry được bình chọn trong Campaign ở MVP; từng Vote vẫn phải qua đầy đủ kiểm tra độc lập.

#### FR-VOTE-04 — Kiểm tra trạng thái và thời gian chiến dịch

**Tác nhân:** Voter; Backend.

**Tiền điều kiện:** Voter đã qua FR-VOTE-01; Campaign của Entry tồn tại.

**Luồng chính:**
1. Backend đọc trạng thái Campaign và `StartAt`, `EndAt` từ cơ sở dữ liệu.
2. Backend đọc thời gian hiện tại UTC từ đồng hồ máy chủ.
3. Backend chỉ cho phép tiếp tục nếu trạng thái hiệu lực là `Active` và `StartAt <= now_UTC < EndAt`.

**Luồng phụ / Ngoại lệ:**
- 3a. Campaign ở `Draft`, `Scheduled`, `Paused`, `Ended` hoặc `Archived`: từ chối, không ghi Vote.
- 3b. `now_UTC < StartAt` hoặc `now_UTC >= EndAt`: từ chối; tại đúng `EndAt`, bình chọn không còn hợp lệ.
- Nếu trạng thái lưu là `Scheduled` nhưng `StartAt <= now_UTC < EndAt`, Backend xử lý trạng thái hiệu lực là `Active` mà không cần chờ job nền; nếu `now_UTC >= EndAt`, trạng thái hiệu lực là `Ended` và phải từ chối.

**Hậu điều kiện:** Chỉ Vote trong cửa sổ UTC hợp lệ của Campaign `Active` mới được ghi.

**Quy tắc kiểm tra đầu vào:** `now_UTC` do Backend xác định; thời điểm request từ Client không được dùng làm căn cứ. Mọi dữ liệu thời gian được lưu/so sánh theo UTC.

#### FR-VOTE-05 — Kiểm tra trạng thái và quan hệ bài dự thi

**Tác nhân:** Voter; Backend.

**Tiền điều kiện:** Voter đã qua FR-VOTE-01 và Campaign qua FR-VOTE-04.

**Luồng chính:**
1. Backend tra Entry và Campaign sở hữu Entry.
2. Backend xác nhận Entry ở trạng thái `Published`, không bị ẩn/xóa và thuộc Campaign đang được kiểm tra.
3. Backend tiếp tục ghi Vote theo FR-VOTE-02.

**Luồng phụ / Ngoại lệ:**
- 1a. Entry hoặc Campaign không tồn tại/không công khai: trả lỗi không tìm thấy hoặc không đủ điều kiện, không tiết lộ dữ liệu quản trị.
- 2a. Entry ở `Draft` hoặc `Unpublished`, hay Entry không thuộc Campaign mục tiêu: từ chối và không ghi Vote.
- Entry bị ẩn sau khi Vote đã ghi: Vote cũ vẫn được giữ và tính vào kết quả theo BR-12.

**Hậu điều kiện:** Không có Vote cho Entry chưa công bố hoặc sai Campaign; Vote hợp lệ tham chiếu Entry và Campaign nhất quán.

**Quy tắc kiểm tra đầu vào:** Entry ID bắt buộc và phải tham chiếu Entry hiện hữu; Campaign được suy ra từ Entry hoặc phải khớp quan hệ lưu trữ. Không tin Campaign ID do Client gửi.

#### FR-VOTE-06 — Bất biến của lượt bình chọn

**Tác nhân:** Voter; Owner/Organizer; Backend.

**Tiền điều kiện:** Vote đã được ghi nhận thành công.

**Luồng chính:**
1. Người dùng yêu cầu xem trạng thái Vote hoặc thử sửa, xóa, hủy hay chuyển nhượng Vote.
2. Backend cho phép đọc thông tin Vote trong phạm vi được phép.
3. Backend từ chối mọi thao tác thay đổi Vote; kết quả phản hồi nêu rõ Vote không thể thay đổi trong MVP.

**Luồng phụ / Ngoại lệ:** Yêu cầu lặp lại thao tác thay đổi vẫn bị từ chối; không cập nhật bộ đếm, người sở hữu hoặc thời điểm tạo Vote.

**Hậu điều kiện:** Vote và lịch sử liên quan không thay đổi; yêu cầu sửa/hủy/chuyển nhượng không tạo tác dụng phụ.

**Quy tắc kiểm tra đầu vào:** API không cung cấp thao tác update/delete/transfer Vote cho vai trò nào trong MVP; không nhận trường User ID hoặc timestamp để sửa bản ghi đã tạo.

#### FR-VOTE-07 — Tính và hiển thị bảng xếp hạng

**Tác nhân:** Visitor, Voter, Owner hoặc Organizer theo quyền xem; Backend.

**Tiền điều kiện:** Campaign tồn tại và người yêu cầu được phép xem theo thiết lập kết quả `Live`, `AfterEnd` hoặc `Hidden`.

**Luồng chính:**
1. Người dùng yêu cầu bảng xếp hạng của Campaign.
2. Backend kiểm tra thiết lập hiển thị và quyền người xem.
3. Backend đếm các Vote đã ghi nhận, nhóm theo Entry, áp dụng bộ lọc/phân trang được phép và trả số liệu cùng thời điểm chụp UTC.
4. Bảng xếp hạng sắp xếp theo số Vote giảm dần; các Entry đồng số Vote có cùng hạng. Thứ tự hiển thị trong cùng hạng được ổn định theo tiêu đề rồi Entry ID.

**Luồng phụ / Ngoại lệ:**
- 2a. `Hidden`: chỉ Owner/Organizer có quyền Campaign được xem; Visitor/Voter bị từ chối hoặc không nhận dữ liệu kết quả.
- 2b. `AfterEnd` khi Campaign chưa `Ended`: người xem công khai không nhận số liệu xếp hạng; quản trị viên Campaign vẫn được xem số liệu nội bộ.
- 3a. Không có Vote/Entry: trả danh sách rỗng hoặc các Entry đủ điều kiện với số Vote bằng 0; không báo lỗi.
- Số liệu là ảnh chụp tại thời điểm truy vấn, không cam kết cập nhật thời gian thực.

**Hậu điều kiện:** Kết quả được suy ra từ Vote đã lưu, không từ bộ đếm do Client gửi; truy vấn không sửa dữ liệu bình chọn.

**Quy tắc kiểm tra đầu vào:** Campaign ID bắt buộc; page bắt đầu từ 1; page size 1–100; bộ lọc Category phải thuộc Campaign. Phân trang và sắp xếp chỉ nhận trường cho phép.

#### FR-VOTE-08 — Chống bình chọn trùng và xử lý đồng thời

**Tác nhân:** Voter; Backend và cơ sở dữ liệu.

**Tiền điều kiện:** Hai hoặc nhiều yêu cầu có thể đồng thời gửi Vote cho cùng cặp User–Entry.

**Luồng chính:**
1. Backend thực hiện các kiểm tra xác thực, Campaign, Entry và thời gian.
2. Backend ghi Vote trong giao dịch dựa trên ràng buộc duy nhất tại cơ sở dữ liệu.
3. Một yêu cầu tạo bản ghi và nhận xác nhận thành công; các yêu cầu cùng cặp khóa còn lại nhận lỗi xung đột.

**Luồng phụ / Ngoại lệ:**
- 2a. Vi phạm ràng buộc duy nhất: ánh xạ thành lỗi trùng bình chọn ổn định; không trả lỗi máy chủ chung và không tăng bộ đếm lần hai.
- 2b. Lỗi giao dịch/cơ sở dữ liệu: rollback toàn bộ; không xác nhận Vote đã ghi.
- Retry sau timeout: nếu Vote đã tồn tại thì trả xung đột/đã bình chọn, tuyệt đối không tạo bản ghi mới.

**Hậu điều kiện:** Với mọi số lượng request đồng thời cho cùng User–Entry, có nhiều nhất một Vote được lưu; kết quả trả về phản ánh việc ghi thành công duy nhất.

**Quy tắc kiểm tra đầu vào:** Ràng buộc duy nhất ở cơ sở dữ liệu là lớp bảo vệ cuối cùng và không thể thay bằng kiểm tra ở Frontend. Vote, timestamp UTC và thay đổi số liệu dẫn xuất phải được commit/rollback nhất quán.

## 4. Quy tắc nghiệp vụ, trạng thái và yêu cầu phi chức năng

### 4.1 Quy tắc nghiệp vụ (Business Rules)

| ID | Quy tắc chuẩn hóa | Áp dụng |
|---|---|---|
| BR-01 | Một User chỉ được có tối đa một Vote cho mỗi Entry trong mỗi Campaign. | FR-VOTE-02, FR-VOTE-08 |
| BR-02 | Một User có thể bình chọn cho nhiều Entry khác nhau trong cùng Campaign; giới hạn BR-01 vẫn áp dụng riêng cho từng Entry. | FR-VOTE-03 |
| BR-03 | Chỉ người dùng đã xác thực và có phiên hợp lệ mới được gửi Vote. | FR-VOTE-01 |
| BR-04 | Tài khoản bình chọn phải đang hoạt động và email đã xác minh; tài khoản bị đình chỉ không được xác thực hoặc bình chọn. | FR-AUTH-05, FR-VOTE-01 |
| BR-05 | Vote chỉ hợp lệ khi Campaign ở `Active` và `StartAt <= now_UTC < EndAt`; tại đúng `EndAt`, Vote bị từ chối. | FR-CAM-07, FR-VOTE-04 |
| BR-06 | Entry phải ở `Published`, không bị ẩn/xóa và thuộc đúng Campaign mục tiêu. | FR-CAM-05, FR-VOTE-05 |
| BR-07 | Vote đã ghi nhận là bất biến; MVP không hỗ trợ sửa, hủy hoặc chuyển nhượng. | FR-VOTE-06 |
| BR-08 | Backend là nguồn quyết định cuối cùng cho xác thực, quyền, thời gian và quy tắc nghiệp vụ; không tin trạng thái do Frontend gửi. | FR-ORG-05, FR-VOTE-01–08 |
| BR-09 | Cơ sở dữ liệu phải có ràng buộc duy nhất chống Vote trùng; kiểm tra ứng dụng không thay thế ràng buộc này. | FR-VOTE-02, FR-VOTE-08 |
| BR-10 | Mọi thời điểm nghiệp vụ được nhận có timezone rõ ràng, chuẩn hóa và lưu theo UTC; thời gian bình chọn do Backend xác định. | FR-CAM-02, FR-VOTE-04 |
| BR-11 | Thao tác quản trị Organization/Campaign/Category/Entry yêu cầu tư cách thành viên và vai trò phù hợp; dữ liệu tổ chức phải được cô lập. | FR-ORG-05, FR-CAM-01–07 |
| BR-12 | Các Vote đã lưu là nguồn dữ liệu chuẩn để tính kết quả; số liệu không được lấy từ bộ đếm do Client cung cấp. | FR-VOTE-07 |
| BR-13 | Thay đổi cấu hình hoặc ẩn Entry sau khi có Vote không được âm thầm xóa, sửa hoặc làm mất hiệu lực các Vote đã ghi; Vote cũ tiếp tục được tính. | FR-CAM-05, FR-VOTE-05–07 |
| BR-14 | Campaign đã đạt `EndAt` và chuyển `Ended` không thể tiếp tục hoặc mở lại trong MVP; chỉ được chuyển tiếp sang `Archived`. | FR-CAM-07 |

### 4.2 Sơ đồ trạng thái chiến dịch

```mermaid
stateDiagram-v2
    [*] --> Draft
    Draft --> Scheduled: publish [StartAt > now_UTC and EndAt > now_UTC]
    Draft --> Active: publish [StartAt <= now_UTC < EndAt]
    Scheduled --> Active: now_UTC >= StartAt and now_UTC < EndAt
    Scheduled --> Paused: pause by authorized member
    Active --> Paused: pause by authorized member
    Paused --> Active: resume [now_UTC < EndAt]
    Scheduled --> Ended: end by authorized member or now_UTC >= EndAt
    Active --> Ended: end by authorized member or now_UTC >= EndAt
    Paused --> Ended: end by authorized member or now_UTC >= EndAt
    Ended --> Archived: archive by authorized member
    Archived --> [*]
```

**Diễn giải chuyển trạng thái:**
- Chỉ Campaign có cấu hình hợp lệ và ít nhất một Entry `Published` mới được công bố từ `Draft`.
- `Scheduled` tự có hiệu lực `Active` từ `StartAt`; hệ thống không phụ thuộc job nền để từ chối Vote trước/sau cửa sổ hợp lệ.
- `Paused` không nhận Vote. Chỉ được tiếp tục khi `now_UTC < EndAt`; nếu đã đến `EndAt`, trạng thái hiệu lực là `Ended`.
- Có thể kết thúc sớm theo yêu cầu của thành viên có quyền. `Ended` và `Archived` không thể quay lại trạng thái trước; `Archived` không thể chỉnh sửa hoặc công bố lại trong MVP.

### 4.3 Yêu cầu phi chức năng (Non-functional Requirements)

#### NFR-PERF — Hiệu năng

- Với môi trường nghiệm thu tối thiểu 2 vCPU/4 GB RAM, PostgreSQL cùng vùng mạng và tập dữ liệu 10.000 Campaign, 100.000 Entry, 1.000.000 Vote, các API đọc danh sách/chi tiết Campaign và bảng xếp hạng phải đạt p95 không quá 2 giây, p99 không quá 4 giây ở tải 100 người dùng đồng thời và 20 request/giây trong 15 phút.
- API gửi Vote phải đạt p95 không quá 1 giây và p99 không quá 2 giây ở tải 100 request/giây trong 5 phút; tỷ lệ lỗi máy chủ 5xx dưới 1%, không tính lỗi nghiệp vụ 4xx và request bị từ chối do trùng.
- Bài kiểm thử đồng thời tối thiểu 100 request cùng một User–Entry phải tạo đúng một Vote; điều kiện này được đánh giá độc lập với thời gian phản hồi.
- Thời gian đo là từ lúc Backend nhận request đến khi trả response, loại trừ độ trễ mạng trình duyệt; báo cáo nghiệm thu phải ghi cấu hình, tải, p50/p95/p99 và tỷ lệ lỗi.

#### NFR-SEC — Bảo mật

- 100% endpoint quản trị và endpoint gửi Vote phải có kiểm thử tự động xác thực và phân quyền; mọi trường hợp không có quyền hoặc sai Organization phải bị từ chối và không làm thay đổi dữ liệu.
- Toàn bộ lưu lượng trình duyệt–Backend phải dùng HTTPS/TLS 1.2 trở lên; cookie phiên (nếu dùng) phải bật `Secure`, `HttpOnly`, `SameSite` phù hợp và token không được lưu trong URL hoặc log.
- Mật khẩu phải được băm bằng Argon2id (tham số tối thiểu 19 MiB memory, 2 iterations, parallelism 1) hoặc bcrypt cost từ 12 trở lên; không lưu/ghi log mật khẩu dạng rõ.
- API đăng nhập giới hạn tối đa 5 lần thất bại trên mỗi tài khoản trong 15 phút; API gửi bình chọn giới hạn tối đa 30 request mỗi phút trên mỗi tài khoản, với phản hồi giới hạn rõ ràng. Giới hạn không thay thế xác thực và ràng buộc duy nhất.
- Kiểm tra đầu vào và quyền phải thực hiện ở Backend; truy vấn dữ liệu phải dùng tham số hóa/ORM an toàn. Các kiểm thử bảo mật phải xác nhận không lộ mật khẩu, token hoặc dữ liệu quản trị trái quyền.

#### NFR-USE — Tính dễ sử dụng

- Trong kiểm thử với ít nhất 10 người tham gia đại diện cho Voter mới, tối thiểu 90% phải hoàn thành các tác vụ tìm Campaign, mở Entry và gửi một Vote hợp lệ mà không cần trợ giúp; thời gian trung vị cho luồng Vote không quá 3 phút.
- Với ít nhất 90% lỗi biểu mẫu kiểm thử, thông báo phải xuất hiện cạnh trường hoặc thao tác liên quan, nêu cách khắc phục và giữ lại dữ liệu hợp lệ đã nhập; thông báo thành công/thất bại phải được hiển thị trong vòng 1 giây sau response.
- Các thao tác chính của Voter (khám phá Campaign, xem Entry, bình chọn, xem bảng xếp hạng) phải hoàn thành bằng bàn phím; focus nhìn thấy được, nhãn biểu mẫu có thể nhận diện và tương phản văn bản đạt WCAG 2.1 AA (tối thiểu 4.5:1 cho văn bản thường, 3:1 cho văn bản lớn).
- Trạng thái Campaign, thời điểm bắt đầu/kết thúc và kết quả có thể xem phải được trình bày bằng văn bản; không dùng màu sắc đơn lẻ làm dấu hiệu duy nhất.

#### NFR-COMPAT — Tương thích

- Hỗ trợ phiên bản stable hiện tại và phiên bản major ngay trước đó của Google Chrome, Mozilla Firefox, Microsoft Edge và Apple Safari tại thời điểm phát hành; bật JavaScript và cookie cần thiết.
- Các luồng công khai và quản trị cốt lõi phải hoạt động ở viewport từ 360 × 640 CSS pixel trở lên; kiểm tra tối thiểu tại 360 × 640, 390 × 844, 768 × 1024, 1280 × 720 và 1920 × 1080.
- Ở mọi kích thước trên, không có cuộn ngang toàn trang trong các màn hình chính; nội dung, biểu mẫu và bảng xếp hạng phải đọc được, thao tác được mà không che khuất nút gửi hoặc trạng thái lỗi.
- Bố cục desktop phải hỗ trợ chiều rộng 1280 CSS pixel trở lên; bố cục di động từ 360 CSS pixel trở lên. Độ phóng đại trình duyệt 200% không làm mất nội dung hoặc chức năng chính.
