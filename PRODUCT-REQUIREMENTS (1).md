# Yêu cầu sản phẩm — Let'sVote

- Trạng thái: Bản nháp cơ sở
- Phiên bản sản phẩm: MVP v1
- Cập nhật lần cuối: 2026-11-06

## 1. Tổng quan sản phẩm

Let'sVote là nền tảng bình chọn trực tuyến và quản lý cuộc thi hỗ trợ nhiều chiến dịch. Các tổ chức có thể tạo cuộc thi, quản lý bài dự thi, thu thập lượt bình chọn đã xác thực và công bố kết quả.

**Khẩu hiệu:** Sáng tạo. Tranh tài. Bình chọn.

### Vấn đề
Các tổ chức thường điều phối cuộc thi bằng các biểu mẫu, bảng tính, bài đăng mạng xã hội rời rạc và kiểm đếm thủ công. Điều này khiến việc thiết lập trở nên khó khăn và kết quả khó kiểm tra, đối soát hơn.

### Mục tiêu
Cung cấp một nền tảng thống nhất để tổ chức cấu hình chiến dịch, công bố bài dự thi, thu thập lượt bình chọn từ cộng đồng và xem xét kết quả đáng tin cậy.

### Người dùng mục tiêu
- Trường học, câu lạc bộ, cộng đồng sinh viên, đơn vị tổ chức sự kiện và các tổ chức nhỏ.
- Ban tổ chức cần quản lý cuộc thi mà không phải xây dựng website riêng.
- Người tham gia và người bình chọn cần trải nghiệm bình chọn đơn giản.

## 2. Nguyên tắc sản phẩm
1. Ưu tiên tính toàn vẹn: thực thi quy tắc bình chọn tại backend và cơ sở dữ liệu.
2. Quyền sở hữu rõ ràng: cô lập dữ liệu tổ chức dựa trên tư cách thành viên.
3. MVP đơn giản: hoàn thiện quy trình từ tạo chiến dịch đến bình chọn trước khi bổ sung sự phức tạp của SaaS.
4. Kết quả minh bạch: giải thích những gì được tính và thời điểm mở bình chọn.
5. Hoạt động có thể kiểm toán: ghi lại các thao tác quản trị quan trọng.
6. Trải nghiệm dễ tiếp cận: giao diện thích ứng và dễ sử dụng trên thiết bị di động và máy tính.

## 3. Tác nhân và quyền hạn

| Tác nhân | Phạm vi | Khả năng chính |
|---|---|---|
| Khách truy cập (Visitor) | Công khai | Xem chiến dịch công khai, bài dự thi và kết quả được phép hiển thị |
| Người bình chọn (Voter) | Tài khoản cá nhân | Đăng nhập và thực hiện lượt bình chọn hợp lệ |
| Chủ sở hữu tổ chức (Organization Owner) | Tổ chức | Quản lý tổ chức, thành viên, chiến dịch và bài dự thi |
| Người tổ chức (Organizer) | Tổ chức được phân công | Quản lý các chiến dịch và bài dự thi được cấp quyền |
| Quản trị viên nền tảng (Platform Admin) | Toàn bộ nền tảng | Kiểm duyệt người dùng, tổ chức, chiến dịch và hồ sơ kiểm toán |

Các vai trò tổ chức trong MVP: Owner và Organizer. Platform Admin là quyền riêng biệt ở cấp nền tảng.

## 4. Phạm vi MVP

### Trải nghiệm công khai
- Trang đích và khám phá chiến dịch.
- Chi tiết chiến dịch gồm trạng thái, lịch trình, mô tả và danh mục.
- Danh sách bài dự thi có bộ lọc theo danh mục và chức năng tìm kiếm.
- Chi tiết bài dự thi.
- Bình chọn có xác thực.
- Bảng xếp hạng/kết quả theo thiết lập hiển thị.
- Đăng ký, đăng nhập, đăng xuất và hồ sơ cá nhân cơ bản.

### Không gian làm việc của tổ chức
- Tạo/cập nhật tổ chức và xem tổng quan.
- Quản lý thành viên và vai trò.
- Tạo, chỉnh sửa, công bố, tạm dừng, tiếp tục, kết thúc và lưu trữ chiến dịch.
- Quản lý danh mục.
- Tạo, chỉnh sửa, công bố và hủy công bố bài dự thi.
- Xem số liệu tổng hợp của chiến dịch và bảng xếp hạng.

### Quản trị nền tảng
- Xem tổ chức, người dùng và chiến dịch.
- Đình chỉ/kích hoạt lại tài khoản khi cần thiết.
- Xem xét các sự kiện kiểm toán.

### Các chức năng không thuộc phạm vi
- Thanh toán, đăng ký gói dịch vụ và lập hóa đơn.
- Bình chọn ẩn danh.
- Chỉnh sửa, hủy hoặc chuyển lượt bình chọn.
- Cập nhật thời gian thực bằng WebSocket.
- Microservices và truyền luồng sự kiện (event streaming).
- Redis trước khi kết quả đo lường chứng minh sự cần thiết.
- Ứng dụng di động native.
- Xác minh danh tính nâng cao hoặc khẳng định mỗi tài khoản tương ứng với một người thực.
- Ma trận phân quyền phức tạp.
- Lời mời qua email trong phiên bản đầu tiên.

## 5. Quy trình nghiệp vụ cốt lõi

### Quy trình của tổ chức
1. Người dùng đăng ký và đăng nhập.
2. Người dùng tạo tổ chức; người tạo trở thành Owner.
3. Owner tạo chiến dịch ở trạng thái Draft (bản nháp).
4. Owner/Organizer tạo danh mục và bài dự thi.
5. Các bài dự thi đủ điều kiện được công bố.
6. Chiến dịch được kiểm tra tính hợp lệ và công bố.
7. Chiến dịch chuyển sang Scheduled hoặc Active tùy thuộc vào StartAt.
8. Người bình chọn thực hiện bình chọn trong khoảng thời gian hợp lệ.
9. Tại EndAt, các yêu cầu bình chọn bị từ chối ngay lập tức và kết quả trở thành kết quả cuối cùng.
10. Tổ chức có thể lưu trữ chiến dịch.

### Quy trình của người bình chọn
1. Khách truy cập xem các chiến dịch đang diễn ra/sắp diễn ra.
2. Khách truy cập khám phá danh mục và bài dự thi.
3. Người bình chọn đăng nhập.
4. Người bình chọn chọn nút Vote (Bình chọn) trên bài dự thi đủ điều kiện.
5. Backend kiểm tra chiến dịch, bài dự thi, tài khoản và quy tắc chống bình chọn trùng lặp.
6. Lượt bình chọn được lưu vào cơ sở dữ liệu và được tính.
7. Người bình chọn thấy thông báo xác nhận và kết quả được phép hiển thị.

## 6. Yêu cầu chức năng

### Định danh và xác thực
- FR-AUTH-01: Đăng ký bằng email duy nhất và mật khẩu.
- FR-AUTH-02: Đăng nhập và đăng xuất.
- FR-AUTH-03: Xem/cập nhật các trường hồ sơ cá nhân được phép.
- FR-AUTH-04: Đổi mật khẩu.
- FR-AUTH-05: Tài khoản bị vô hiệu hóa không thể xác thực hoặc bình chọn.

### Tổ chức
- FR-ORG-01: Người dùng đã xác thực có thể tạo tổ chức.
- FR-ORG-02: Người tạo được cấp tư cách thành viên với vai trò Owner.
- FR-ORG-03: Owner có thể cập nhật thông tin tổ chức.
- FR-ORG-04: Owner có thể thêm/xóa thành viên và gán các vai trò được hỗ trợ.
- FR-ORG-05: Người không phải thành viên không thể truy cập dữ liệu quản lý riêng tư.

### Chiến dịch và bài dự thi
- FR-CAM-01: Owner/Organizer có thể tạo và chỉnh sửa chiến dịch ở trạng thái Draft.
- FR-CAM-02: Chiến dịch bao gồm tiêu đề, slug, mô tả, lịch trình, trạng thái, thiết lập hiển thị kết quả và tổ chức.
- FR-CAM-03: Chiến dịch chứa các danh mục và bài dự thi.
- FR-CAM-04: Bài dự thi thuộc đúng một chiến dịch và có thể thuộc một danh mục trong chiến dịch đó.
- FR-CAM-05: Chỉ bài dự thi ở trạng thái Published mới đủ điều kiện bình chọn.
- FR-CAM-06: Việc công bố yêu cầu cấu hình hợp lệ và ít nhất một bài dự thi đã được công bố.
- FR-CAM-07: Các chuyển đổi trạng thái vòng đời tuân theo mục 7.

### Bình chọn và kết quả
- FR-VOTE-01: Bình chọn yêu cầu tài khoản đang hoạt động và đã xác thực.
- FR-VOTE-02: Một người bình chọn được bình chọn tối đa một lần cho mỗi bài dự thi trong một chiến dịch.
- FR-VOTE-03: Một người bình chọn có thể bình chọn cho nhiều bài dự thi khác nhau trong cùng chiến dịch.
- FR-VOTE-04: Chiến dịch phải ở trạng thái Active và thời điểm hiện tại phải thỏa mãn StartAt <= now < EndAt.
- FR-VOTE-05: Bài dự thi phải ở trạng thái Published và thuộc chiến dịch đó.
- FR-VOTE-06: Lượt bình chọn không thể thay đổi trong MVP.
- FR-VOTE-07: Tổng số lượt bình chọn trên bảng xếp hạng được tính từ các lượt bình chọn đã lưu.
- FR-VOTE-08: Yêu cầu bình chọn trùng lặp trả về lỗi xung đột và không tạo thêm bản ghi.

### Kiểm toán/quản trị
- FR-ADMIN-01: Ghi nhật ký kiểm toán các thao tác công bố/tạm dừng/tiếp tục, thay đổi vai trò, đình chỉ tài khoản và lưu trữ.
- FR-ADMIN-02: Platform Admin có thể kiểm tra các tài nguyên trên nền tảng.
- FR-ADMIN-03: Người dùng của một tổ chức không thể truy cập dữ liệu quản lý riêng tư của tổ chức khác.

## 7. Quy tắc nghiệp vụ

| ID | Quy tắc |
|---|---|
| BR-01 | Một người dùng chỉ được bình chọn một lần cho mỗi bài dự thi trong mỗi chiến dịch. |
| BR-02 | Người dùng có thể bình chọn cho các bài dự thi khác nhau trong cùng chiến dịch. |
| BR-03 | Bắt buộc xác thực. |
| BR-04 | Tài khoản phải đang hoạt động. |
| BR-05 | Chiến dịch phải ở trạng thái Active và StartAt <= thời điểm UTC hiện tại < EndAt. |
| BR-06 | Bài dự thi phải ở trạng thái Published và thuộc chiến dịch mục tiêu. |
| BR-07 | Lượt bình chọn không thể thay đổi trong MVP. |
| BR-08 | Bắt buộc kiểm tra tính hợp lệ tại backend; trạng thái frontend không có tính quyết định. |
| BR-09 | Ràng buộc duy nhất tại cơ sở dữ liệu là lớp bảo vệ cuối cùng chống bình chọn trùng lặp. |
| BR-10 | Lưu dấu thời gian theo UTC. |
| BR-11 | Thao tác trong tổ chức yêu cầu tư cách thành viên và vai trò phù hợp. |
| BR-12 | Các lượt bình chọn là nguồn dữ liệu chuẩn để xác định kết quả. |
| BR-13 | Thay đổi cấu hình sau khi đã có lượt bình chọn không được âm thầm làm mất hiệu lực các lượt bình chọn trước đó. |
| BR-14 | Chiến dịch không thể tiếp tục sau EndAt. |

### Vòng đời chiến dịch
- Draft (Bản nháp) → Scheduled (Đã lên lịch): công bố khi StartAt nằm trong tương lai.
- Draft → Active (Đang hoạt động): công bố trong khoảng thời gian bình chọn.
- Scheduled → Active: khi đến StartAt.
- Scheduled/Active → Paused (Tạm dừng).
- Paused → Active: chỉ khi chưa đến EndAt.
- Scheduled/Active/Paused → Ended (Đã kết thúc).
- Ended → Archived (Đã lưu trữ).

API bình chọn kiểm tra dấu thời gian và trạng thái trên mọi yêu cầu. Tác vụ chạy nền có thể đồng bộ trạng thái hiển thị, nhưng tính đúng đắn của hệ thống không được phụ thuộc vào tác vụ này. Chiến dịch đã kết thúc không thể mở lại trong MVP.

## 8. Yêu cầu phi chức năng
- Bảo mật: xác thực, phân quyền, kiểm tra tính hợp lệ, băm mật khẩu an toàn và quản lý thông tin bí mật.
- Tính toàn vẹn: không phát sinh lượt bình chọn trùng lặp khi có các yêu cầu đồng thời.
- Tính nhất quán: thực thi các mối quan hệ giữa chiến dịch, bài dự thi và lượt bình chọn tại cơ sở dữ liệu.
- Hiệu năng: duy trì khả năng phản hồi nhanh của các truy vấn trong bản demo và đo lường trước khi tối ưu hóa.
- Độ tin cậy: các endpoint kiểm tra tình trạng hệ thống và nhật ký có cấu trúc.
- Khả năng bảo trì: ranh giới giữa các mô-đun rõ ràng và các quyết định được ghi thành tài liệu.
- Khả năng kiểm thử: kiểm thử tự động cho các quy tắc quan trọng.
- Tính dễ sử dụng: bố cục thích ứng và trạng thái rõ ràng.
- Khả năng triển khai: thiết lập môi trường cục bộ có thể tái lập và Docker.
- Khả năng quan sát: chẩn đoán lỗi và các thao tác quản trị quan trọng.

## 9. Tiêu chí nghiệm thu MVP
- Có thể tạo và quản lý tổ chức.
- Owner có thể tạo chiến dịch, danh mục, bài dự thi và công bố chúng.
- Khách truy cập có thể khám phá chiến dịch và bài dự thi.
- Người bình chọn có thể đăng ký/đăng nhập và bình chọn theo các quy tắc đã định nghĩa.
- Các yêu cầu bình chọn trùng lặp đồng thời không thể tạo nhiều hơn một bản ghi bình chọn.
- Lượt bình chọn bị từ chối ngoài khoảng thời gian cho phép hoặc trong chiến dịch đã tạm dừng/kết thúc.
- Ngăn chặn truy cập trái phép giữa các tổ chức.
- Bảng xếp hạng khớp với các lượt bình chọn đã lưu.
- Các quy tắc quan trọng có kiểm thử tự động.
- Có bản triển khai công khai, hướng dẫn thiết lập và thông tin đăng nhập demo.
- Tài liệu phân biệt các chức năng đã triển khai với các chức năng dự kiến.

## 10. Tiêu chí đánh giá thành công của bản demo
- Hoàn thành toàn bộ quy trình từ thiết lập chiến dịch đến bình chọn.
- Không có bản ghi bình chọn trùng lặp trong các bài kiểm thử đồng thời.
- Không rò rỉ dữ liệu giữa các tổ chức trong các bài kiểm thử phân quyền.
- Kết quả chính xác đối với bộ dữ liệu khởi tạo đã biết.
- Quy trình triển khai có thể tái lập và hướng dẫn demo rõ ràng.
