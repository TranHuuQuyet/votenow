# TEST CASE MODULE ORGANIZATION & MEMBERS — SPRINT 1

## Nhóm 1: Tạo mới và chỉnh sửa tổ chức

### TC-ORG-001 — Tạo tổ chức mới hợp lệ và tự động gán người tạo làm `OWNER`

- **Mã số:** `TC-ORG-001` — Tạo tổ chức mới hợp lệ và tự động gán người tạo làm `OWNER`
- **Module / Tham chiếu SRS:** Organization (`FR-ORG-01`, `FR-ORG-02`)
- **Kỹ thuật thiết kế:** `EP` (Phân hoạch tương đương — dữ liệu hợp lệ)
- **Mục đích kiểm tra:** Đảm bảo người dùng đã đăng nhập tạo được tổ chức mới khi nhập thông tin hợp lệ và máy chủ tự động gán người tạo làm `OWNER` trong cùng một giao dịch.
- **Điều kiện ban đầu:** Tài khoản demo `voter@votenow.local` (mật khẩu `Voter@123456`, trạng thái `ACTIVE`, ban đầu chưa thuộc tổ chức nào) đã đăng nhập thành công.
- **Dữ liệu nhập vào:**
  - Ô `Organization Name (2–100 chars)`: `"CLB Sang Tao VoteNow"` (20 ký tự, nằm trong giới hạn 2–100 ký tự)
  - Ô `Description (optional, max 1000 chars)`: `"Khong gian binh chon du an sinh vien"`
- **Các bước thực hiện:**
  1. Đăng nhập tại trang `/login` bằng tài khoản `voter@votenow.local`.
  2. Bấm mục `Organizations` trên thanh điều hướng để vào trang `My Organizations` (`/organizations`).
  3. Tại khối `Create New Organization`, nhập tên và mô tả như trên.
  4. Bấm nút `Create Organization (Become Owner)` (gọi API `POST /api/v1/organizations`).
  5. Bấm `Open Workspace` trên thẻ tổ chức vừa tạo rồi mở tab `Members (1)` để kiểm tra vai trò.
- **Kết quả mong muốn:** API `POST /api/v1/organizations` trả về `201 Created` (`currentUserRole: "OWNER"`, `memberCount: 1`); trên trang `My Organizations` hiện thẻ tổ chức mới có nhãn `OWNER` và `1 member(s)`; trong tab `Members (1)` ghi nhận `voter@votenow.local` có vai trò `OWNER`.
- **Kết quả thực tế:** _(Điền sau khi chạy)_
- **Trạng thái:** `Not Run`
- **Bug ID:** -
- **Bằng chứng:** Xem ảnh đính kèm Jira: TC-ORG-001.png

### TC-ORG-002 — Chặn tạo hoặc sửa tổ chức khi tên chỉ chứa khoảng trắng hoặc vượt giới hạn độ dài

- **Mã số:** `TC-ORG-002` — Chặn tạo hoặc sửa tổ chức khi tên chỉ chứa khoảng trắng hoặc vượt giới hạn độ dài
- **Module / Tham chiếu SRS:** Organization (`FR-ORG-01`, `FR-ORG-03`, `BR-08`)
- **Kỹ thuật thiết kế:** `BVA` / `EP` (Giá trị biên & Dữ liệu không hợp lệ)
- **Mục đích kiểm tra:** Đảm bảo máy chủ (`ValidationUtils`) tự kiểm tra chặt quy tắc tên tổ chức dài 2–100 ký tự sau khi cắt khoảng trắng đầu/cuối và mô tả tối đa 1.000 ký tự, không để dữ liệu sai lọt vào cơ sở dữ liệu.
- **Điều kiện ban đầu:** Tài khoản `owner@votenow.local` (mật khẩu `Owner@123456`) đã đăng nhập và là `OWNER` của tổ chức mẫu `CT Tech Club`.
- **Dữ liệu nhập vào:**
  - Mẫu 1 (chỉ khoảng trắng): Tên `"   "` (cắt khoảng trắng còn 0 ký tự)
  - Mẫu 2 (dưới biên): Tên `"A"` (1 ký tự, nhỏ hơn 2)
  - Mẫu 3 (vượt biên tên): Tên gồm 101 ký tự `"a"` (lớn hơn 100)
  - Mẫu 4 (vượt biên mô tả): Tên `"Org Hop Le"`, mô tả gồm 1.001 ký tự `"b"` (lớn hơn 1.000)
- **Các bước thực hiện:**
  1. Tại trang `My Organizations` (`/organizations`), khối `Create New Organization`, lần lượt nhập 4 mẫu dữ liệu trên và bấm `Create Organization (Become Owner)` (`POST /api/v1/organizations`).
  2. Bấm `Open Workspace` vào `CT Tech Club` (`/organizations/{orgId}`), chuyển sang tab `Organization Settings` (khối `Update Organization`).
  3. Tại ô `Name`, lần lượt nhập `"   "` và chuỗi 101 ký tự rồi bấm `Save Changes` (`PATCH /api/v1/organizations/{orgId}`).
  4. Kiểm tra thông báo lỗi trên màn hình và tải lại trang để kiểm tra dữ liệu cũ của `CT Tech Club`.
- **Kết quả mong muốn:**
  - Mọi yêu cầu đều bị từ chối với mã `400 Bad Request` và `code: "VALIDATION_ERROR"`.
  - Khi sai tên, hiển thị đúng thông báo: `name must be between 2 and 100 characters`.
  - Khi sai mô tả, hiển thị đúng thông báo: `description must be at most 1000 characters`.
  - Không tạo thêm tổ chức lỗi và giữ nguyên tên, mô tả cũ của `CT Tech Club`.
- **Kết quả thực tế:** _(Điền sau khi chạy)_
- **Trạng thái:** `Not Run`
- **Bug ID:** -
- **Bằng chứng:** Xem ảnh đính kèm Jira: TC-ORG-002.png

### TC-ORG-003 — `OWNER` cập nhật thông tin tổ chức hợp lệ ở biên độ dài và tự động cắt khoảng trắng thừa

- **Mã số:** `TC-ORG-003` — `OWNER` cập nhật thông tin tổ chức hợp lệ ở biên độ dài và tự động cắt khoảng trắng thừa
- **Module / Tham chiếu SRS:** Organization (`FR-ORG-03`)
- **Kỹ thuật thiết kế:** `EP` / `BVA` (Giá trị biên hợp lệ)
- **Mục đích kiểm tra:** Đảm bảo `OWNER` sửa được tên và mô tả tổ chức tại đúng biên tối thiểu 2 ký tự sau khi cắt khoảng trắng đầu/cuối, đồng thời không làm thay đổi mã tổ chức hay vai trò `OWNER`.
- **Điều kiện ban đầu:** Tài khoản `owner@votenow.local` đã đăng nhập và đang là `OWNER` của `CT Tech Club`.
- **Dữ liệu nhập vào:**
  - Ô `Name`: `"  CT  "` (sau khi cắt khoảng trắng đầu/cuối còn đúng 2 ký tự `"CT"`)
  - Ô `Description`: `"Mo ta moi da cap nhat"`
- **Các bước thực hiện:**
  1. Đăng nhập tài khoản `owner@votenow.local` và mở không gian làm việc của `CT Tech Club` (`/organizations/{orgId}`).
  2. Chuyển sang tab `Organization Settings` (khối `Update Organization`).
  3. Nhập `"  CT  "` vào ô `Name` và `"Mo ta moi da cap nhat"` vào ô `Description`.
  4. Bấm nút `Save Changes` (gọi `PATCH /api/v1/organizations/{orgId}`).
  5. Tải lại trang (F5) để xác nhận dữ liệu đã lưu trong cơ sở dữ liệu.
- **Kết quả mong muốn:** API trả về `200 OK`; màn hình hiện banner thông báo xanh `Organization details updated.`; tiêu đề tổ chức hiển thị gọn thành `CT` (không còn khoảng trắng thừa), mô tả cập nhật đúng và vai trò `OWNER` giữ nguyên.
- **Kết quả thực tế:** _(Điền sau khi chạy)_
- **Trạng thái:** `Not Run`
- **Bug ID:** -
- **Bằng chứng:** Xem ảnh đính kèm Jira: TC-ORG-003.png

---

## Nhóm 2: Thêm và xóa thành viên khỏi tổ chức

### TC-ORG-004 — `OWNER` thêm thành viên đã có tài khoản với vai trò `ORGANIZER` và xóa thành viên đó khỏi tổ chức

- **Mã số:** `TC-ORG-004` — `OWNER` thêm thành viên đã có tài khoản với vai trò `ORGANIZER` và xóa thành viên đó khỏi tổ chức
- **Module / Tham chiếu SRS:** Organization (`FR-ORG-04`)
- **Kỹ thuật thiết kế:** `EP` (Phân hoạch tương đương — dữ liệu hợp lệ)
- **Mục đích kiểm tra:** Đảm bảo `OWNER` thêm được tài khoản đang hoạt động (`ACTIVE`) vào tổ chức với vai trò `ORGANIZER`, và khi xóa ra thì tài khoản đó mất quyền truy cập tổ chức ngay lập tức.
- **Điều kiện ban đầu:**
  - `owner@votenow.local` là `OWNER` của `CT Tech Club`.
  - `voter@votenow.local` đang ở trạng thái `ACTIVE` và chưa phải thành viên của `CT Tech Club`.
- **Dữ liệu nhập vào:**
  - Khi thêm: ô `Existing active user email` nhập `voter@votenow.local`, dropdown chọn `ORGANIZER`.
  - Khi xóa: dòng thành viên `voter@votenow.local` trong danh sách thành viên.
- **Các bước thực hiện:**
  1. Đăng nhập `owner@votenow.local`, mở `CT Tech Club` (`/organizations/{orgId}`) và chuyển sang tab `Members (2)`.
  2. Nhập `voter@votenow.local`, chọn `ORGANIZER`, rồi bấm nút `Add Member` (`POST /api/v1/organizations/{orgId}/members`).
  3. Quan sát bảng thành viên mới cập nhật.
  4. Bấm nút `Remove` tại dòng của `voter@votenow.local` (`DELETE /api/v1/organizations/{orgId}/members/{userId}`).
  5. Bấm `Sign Out`, đăng nhập lại bằng `voter@votenow.local` rồi vào `/organizations` và thử truy cập thẳng `/organizations/{orgId}` của `CT Tech Club`.
- **Kết quả mong muốn:**
  - Khi thêm: API trả `201 Created`, banner xanh hiện `Member added to organization.`, số lượng thành viên tăng thành `Members (3)` và dòng `voter@votenow.local` có nhãn `ORGANIZER`.
  - Khi xóa: API trả `204 No Content`, banner xanh hiện `Member removed.`, danh sách về `Members (2)`. Khi `voter@votenow.local` mở thẳng `/organizations/{orgId}` của `CT Tech Club`, màn hình báo lỗi `You do not have access to this organization` (`403 Forbidden`).
- **Kết quả thực tế:** _(Điền sau khi chạy)_
- **Trạng thái:** `Not Run`
- **Bug ID:** -
- **Bằng chứng:** Xem ảnh đính kèm Jira: TC-ORG-004.png

### TC-ORG-005 — Chặn thêm thành viên bị trùng, chưa có tài khoản, chưa kích hoạt/bị khóa hoặc sai vai trò

- **Mã số:** `TC-ORG-005` — Chặn thêm thành viên bị trùng, chưa có tài khoản, chưa kích hoạt/bị khóa hoặc sai vai trò
- **Module / Tham chiếu SRS:** Organization (`FR-ORG-04`)
- **Kỹ thuật thiết kế:** `DT` / `EP` (Bảng quyết định & Dữ liệu không hợp lệ)
- **Mục đích kiểm tra:** Đảm bảo máy chủ từ chối toàn bộ các trường hợp thêm thành viên trái quy định: thêm trùng người đã có trong tổ chức, email chưa tồn tại (MVP không gửi lời mời qua email), tài khoản chưa xác minh/đang bị đình chỉ, hoặc vai trò không phải `OWNER` / `ORGANIZER`.
- **Điều kiện ban đầu:**
  - `owner@votenow.local` là `OWNER` của `CT Tech Club` (trong đó `organizer@votenow.local` đã là `ORGANIZER`).
  - Có sẵn 1 tài khoản mới đăng ký tại `/register` nhưng chưa xác minh email (`pending@test.local`, trạng thái `PENDING_VERIFICATION`) hoặc 1 tài khoản bị Admin khóa (`SUSPENDED`).
  - `unknown@votenow.local` chưa từng đăng ký trên hệ thống.
- **Dữ liệu nhập vào:**
  - Trường hợp 1 (trùng thành viên): `email: "organizer@votenow.local"`, `role: "ORGANIZER"`
  - Trường hợp 2 (chưa có tài khoản): `email: "unknown@votenow.local"`, `role: "ORGANIZER"`
  - Trường hợp 3 (tài khoản chưa `ACTIVE`): `email: "pending@test.local"`, `role: "ORGANIZER"`
  - Trường hợp 4 (sai vai trò qua Postman/API): `email: "voter@votenow.local"`, `role: "SUPER_ADMIN"`
- **Các bước thực hiện:**
  1. Đăng nhập `owner@votenow.local`, vào tab `Members` của `CT Tech Club`.
  2. Lần lượt nhập Trường hợp 1, 2, 3 vào ô `Existing active user email`, chọn `ORGANIZER` và bấm `Add Member`.
  3. Dùng Postman gửi `POST /api/v1/organizations/{orgId}/members` kèm token của `owner@votenow.local` với dữ liệu Trường hợp 4 (`"role": "SUPER_ADMIN"`).
  4. Kiểm tra thông báo lỗi trả về và danh sách thành viên của `CT Tech Club`.
- **Kết quả mong muốn:**
  - Trường hợp 1: trả `409 Conflict` (`MEMBER_ALREADY_EXISTS`), báo lỗi `User is already a member of this organization`.
  - Trường hợp 2: trả `404 Not Found` (`USER_NOT_FOUND`), báo lỗi `Target user account does not exist` và không gửi email mời qua Mailpit.
  - Trường hợp 3: trả `400 Bad Request` (`USER_NOT_ACTIVE`), báo lỗi `Only active verified accounts can be added to an organization`.
  - Trường hợp 4: trả `400 Bad Request` (`MALFORMED_REQUEST`), danh sách thành viên không thay đổi.
- **Kết quả thực tế:** _(Điền sau khi chạy)_
- **Trạng thái:** `Not Run`
- **Bug ID:** -
- **Bằng chứng:** Xem ảnh đính kèm Jira: TC-ORG-005.png

### TC-ORG-006 — Chặn xóa hoặc hạ quyền `OWNER` đang hoạt động cuối cùng của tổ chức

- **Mã số:** `TC-ORG-006` — Chặn xóa hoặc hạ quyền `OWNER` đang hoạt động cuối cùng của tổ chức
- **Module / Tham chiếu SRS:** Organization (`FR-ORG-04`)
- **Kỹ thuật thiết kế:** `DT` / `BVA` (Bảng quyết định & Biên tối thiểu 1 `OWNER` hoạt động)
- **Mục đích kiểm tra:** Đảm bảo một tổ chức luôn phải còn ít nhất 1 `OWNER` đang hoạt động, không thể xóa hoặc hạ cấp `OWNER` duy nhất còn lại.
- **Điều kiện ban đầu:** `CT Tech Club` hiện chỉ có duy nhất 1 `OWNER` đang hoạt động là `owner@votenow.local` (và `organizer@votenow.local` giữ vai trò `ORGANIZER`).
- **Dữ liệu nhập vào:**
  - Thao tác 1: Hạ vai trò của `owner@votenow.local` xuống `ORGANIZER`.
  - Thao tác 2: Xóa `owner@votenow.local` khỏi `CT Tech Club`.
- **Các bước thực hiện:**
  1. Đăng nhập tài khoản `owner@votenow.local`, mở `CT Tech Club` và chọn tab `Members (2)`.
  2. Tại dòng của `owner@votenow.local`, bấm nút `Switch to ORGANIZER` (`PATCH /api/v1/organizations/{orgId}/members/{userId}`).
  3. Tiếp tục tại dòng của `owner@votenow.local`, bấm nút `Remove` (`DELETE /api/v1/organizations/{orgId}/members/{userId}`).
  4. Kiểm tra banner thông báo lỗi và vai trò hiện tại của `owner@votenow.local`.
- **Kết quả mong muốn:**
  - Bước 2 trả `409 Conflict` (`LAST_OWNER_PROTECTED`), banner đỏ hiện: `Cannot demote the last active Owner of this organization`.
  - Bước 3 trả `409 Conflict` (`LAST_OWNER_PROTECTED`), banner đỏ hiện: `Cannot remove the last active Owner of this organization`.
  - `owner@votenow.local` vẫn giữ nguyên vai trò `OWNER` trong `CT Tech Club`.
- **Kết quả thực tế:** _(Điền sau khi chạy)_
- **Trạng thái:** `Not Run`
- **Bug ID:** -
- **Bằng chứng:** Xem ảnh đính kèm Jira: TC-ORG-006.png

---

## Nhóm 3: Phân quyền `OWNER` và `ORGANIZER` theo `BR-11`

### TC-ORG-007 — `OWNER` đổi vai trò thành viên (`ORGANIZER` ↔ `OWNER`) khi tổ chức vẫn còn `OWNER` khác và ghi nhật ký kiểm toán

- **Mã số:** `TC-ORG-007` — `OWNER` đổi vai trò thành viên (`ORGANIZER` ↔ `OWNER`) khi tổ chức vẫn còn `OWNER` khác và ghi nhật ký kiểm toán
- **Module / Tham chiếu SRS:** Organization (`FR-ORG-04`, `FR-ADMIN-01`, `BR-11`)
- **Kỹ thuật thiết kế:** `DT` / `ST` (Bảng quyết định & Chuyển đổi vai trò)
- **Mục đích kiểm tra:** Đảm bảo `OWNER` nâng quyền được `ORGANIZER` lên `OWNER`, hạ lại được về `ORGANIZER` khi tổ chức vẫn còn `OWNER` khác, và mọi lần đổi vai trò đều được lưu trong nhật ký kiểm toán.
- **Điều kiện ban đầu:** `CT Tech Club` có `owner@votenow.local` là `OWNER` và `organizer@votenow.local` là `ORGANIZER` (cả hai đang `ACTIVE`).
- **Dữ liệu nhập vào:**
  - Lần 1: Đổi vai trò `organizer@votenow.local` thành `OWNER`.
  - Lần 2: Đổi vai trò `organizer@votenow.local` về lại `ORGANIZER`.
- **Các bước thực hiện:**
  1. Đăng nhập `owner@votenow.local`, mở tab `Members (2)` của `CT Tech Club`.
  2. Tại dòng `organizer@votenow.local`, bấm `Switch to OWNER` (`PATCH /api/v1/organizations/{orgId}/members/{userId}`).
  3. Xác nhận vai trò đã đổi sang `OWNER`, sau đó bấm tiếp `Switch to ORGANIZER` để hạ về `ORGANIZER`.
  4. Bấm `Sign Out`, đăng nhập bằng `admin@votenow.local` (`Admin`), vào trang `/admin` (`Platform Administration`) -> chọn tab `Audit Logs`.
  5. Nhập `MEMBER_ROLE_CHANGE` vào ô lọc và bấm `Apply Filter` (gọi `GET /api/v1/admin/audit-logs?action=MEMBER_ROLE_CHANGE`).
- **Kết quả mong muốn:**
  - Cả 2 lần đổi vai trò trả `200 OK`, banner xanh hiện `Member role updated.`, nhãn vai trò của `organizer@votenow.local` cập nhật đúng theo từng bước.
  - Trên tab `Audit Logs` hiển thị đủ 2 bản ghi `MEMBER_ROLE_CHANGE` gắn đối tượng `ORGANIZATION_MEMBER` với trạng thái `SUCCESS` và thời gian UTC.
- **Kết quả thực tế:** _(Điền sau khi chạy)_
- **Trạng thái:** `Not Run`
- **Bug ID:** -
- **Bằng chứng:** Xem ảnh đính kèm Jira: TC-ORG-007.png

### TC-ORG-008 — `ORGANIZER` tạo được chiến dịch nháp nhưng bị chặn sửa thông tin tổ chức và quản lý thành viên

- **Mã số:** `TC-ORG-008` — `ORGANIZER` tạo được chiến dịch nháp nhưng bị chặn sửa thông tin tổ chức và quản lý thành viên
- **Module / Tham chiếu SRS:** Organization (`FR-ORG-03`, `FR-ORG-04`, `FR-CAM-01`, `BR-11`)
- **Kỹ thuật thiết kế:** `DT` (Ma trận phân quyền giữa `OWNER` và `ORGANIZER`)
- **Mục đích kiểm tra:** Xác nhận ranh giới phân quyền theo `BR-11`: `ORGANIZER` được phép tạo chiến dịch nháp trong tổ chức, nhưng bị chặn cả trên giao diện lẫn ở máy chủ khi cố sửa thông tin tổ chức hoặc thêm/xóa thành viên.
- **Điều kiện ban đầu:** Tài khoản `organizer@votenow.local` (mật khẩu `Organizer@123456`) là thành viên của `CT Tech Club` với vai trò `ORGANIZER`.
- **Dữ liệu nhập vào:**
  - Tạo chiến dịch nháp (`Create Draft Campaign`): `Title` `"Cuoc thi Anh 2026"`, `Slug` `"cuoc-thi-anh-2026"`, giữ nguyên `StartAt` / `EndAt` mặc định.
  - Gọi API trái quyền qua Postman bằng token của `organizer@votenow.local`: sửa tên tổ chức (`PATCH /api/v1/organizations/{orgId}`) và thêm thành viên (`POST /api/v1/organizations/{orgId}/members` với `voter@votenow.local`).
- **Các bước thực hiện:**
  1. Đăng nhập `organizer@votenow.local` và bấm `Open Workspace` vào `CT Tech Club`.
  2. Kiểm tra các tab hiện có trên màn hình và bấm sang tab `Members (2)` để kiểm tra các nút thao tác.
  3. Quay lại tab `Campaigns & Entries`, điền thông tin chiến dịch ở khối `Create Draft Campaign` rồi bấm nút `Create Draft Campaign` (`POST /api/v1/organizations/{orgId}/campaigns`).
  4. Dùng Postman kèm token JWT của `organizer@votenow.local` gửi yêu cầu `PATCH /api/v1/organizations/{orgId}` và `POST /api/v1/organizations/{orgId}/members`.
- **Kết quả mong muốn:**
  - Trên giao diện: hiển thị nhãn `ORGANIZER`, tab `Organization Settings` bị ẩn, trong tab `Members (2)` không có form `Add Member` hay nút `Switch to...` / `Remove`.
  - Tạo chiến dịch nháp thành công (`201 Created`), banner xanh hiện `Draft campaign created.`.
  - Cả 2 API sửa tổ chức và thêm thành viên đều bị Backend chặn trả `403 Forbidden`, `code: "OWNER_ROLE_REQUIRED"`, `message: "Only Organization Owners can perform this action"`.
- **Kết quả thực tế:** _(Điền sau khi chạy)_
- **Trạng thái:** `Not Run`
- **Bug ID:** -
- **Bằng chứng:** Xem ảnh đính kèm Jira: TC-ORG-008.png

---

## Nhóm 4: Chặn người ngoài tổ chức truy cập hoặc thao tác trái phép

### TC-ORG-009 — Thành viên của tổ chức này không thể xem hoặc sửa dữ liệu quản trị của tổ chức khác

- **Mã số:** `TC-ORG-009` — Thành viên của tổ chức này không thể xem hoặc sửa dữ liệu quản trị của tổ chức khác
- **Module / Tham chiếu SRS:** Organization (`FR-ORG-05`, `BR-11`)
- **Kỹ thuật thiết kế:** `SEC` (Kiểm thử cô lập dữ liệu giữa các tổ chức)
- **Mục đích kiểm tra:** Đảm bảo dữ liệu quản trị của từng tổ chức được tách biệt hoàn toàn; dù là `OWNER` của tổ chức này nhưng không thuộc tổ chức kia thì vẫn bị từ chối mọi thao tác xem và chỉnh sửa.
- **Điều kiện ban đầu:**
  - `owner@votenow.local` là `OWNER` của `CT Tech Club` (`Org A`) và không phải thành viên của tổ chức `CLB Sang Tao VoteNow` (`Org B`, có `orgB_id`, do `voter@votenow.local` tạo ở `TC-ORG-001`).
- **Dữ liệu nhập vào:**
  - Đường dẫn trình duyệt: `/organizations/{orgB_id}` khi đang đăng nhập `owner@votenow.local`.
  - Các API gọi bằng token của `owner@votenow.local`: `GET /api/v1/organizations/{orgB_id}`, `GET /api/v1/organizations/{orgB_id}/members`, `GET /api/v1/organizations/{orgB_id}/campaigns`, và `PATCH /api/v1/organizations/{orgB_id}`.
- **Các bước thực hiện:**
  1. Đăng nhập tài khoản `owner@votenow.local` (lấy sẵn mã `orgB_id` của `Org B`).
  2. Trên trình duyệt, truy cập trực tiếp vào đường dẫn `/organizations/{orgB_id}`.
  3. Dùng Postman kèm token JWT của `owner@votenow.local` gửi lần lượt 4 API đọc và sửa dữ liệu quản trị tới `{orgB_id}`.
- **Kết quả mong muốn:**
  - Trên trình duyệt: màn hình chặn truy cập, hiện khung báo lỗi đỏ `You do not have access to this organization` và nút `Back to Organizations`, không lộ danh sách thành viên hay chiến dịch của `Org B`.
  - Trên Postman: cả 4 API đều trả về `403 Forbidden`, `code: "ORG_ACCESS_DENIED"`, `message: "You do not have access to this organization"`; dữ liệu của `Org B` không thay đổi.
- **Kết quả thực tế:** _(Điền sau khi chạy)_
- **Trạng thái:** `Not Run`
- **Bug ID:** -
- **Bằng chứng:** Xem ảnh đính kèm Jira: TC-ORG-009.png

### TC-ORG-010 — Chặn người chưa đăng nhập, tài khoản ngoài tổ chức và yêu cầu giả mạo vai trò từ phía trình duyệt

- **Mã số:** `TC-ORG-010` — Chặn người chưa đăng nhập, tài khoản ngoài tổ chức và yêu cầu giả mạo vai trò từ phía trình duyệt
- **Module / Tham chiếu SRS:** Organization (`FR-ORG-05`, `BR-08`, `BR-11`)
- **Kỹ thuật thiết kế:** `SEC` (Kiểm thử xác thực, phân quyền và chống giả mạo dữ liệu Client)
- **Mục đích kiểm tra:** Đảm bảo máy chủ (`SecurityConfig` và `OrganizationService`) luôn là nơi kiểm tra quyền cuối cùng: chặn khách chưa đăng nhập, chặn tài khoản `Voter` ngoài tổ chức dù cố tình tự gửi kèm vai trò giả mạo, và xử lý an toàn khi mã tổ chức không tồn tại.
- **Điều kiện ban đầu:**
  - `CT Tech Club` (`{orgId}`) đang tồn tại.
  - `voter@votenow.local` đang hoạt động (`ACTIVE`) nhưng không phải thành viên của `CT Tech Club`.
- **Dữ liệu nhập vào:**
  - Yêu cầu 1 (chưa đăng nhập): gọi `GET /api/v1/organizations/{orgId}/members` không kèm header `Authorization`.
  - Yêu cầu 2 (ngoài tổ chức + giả mạo vai trò): dùng token của `voter@votenow.local` gọi `PATCH /api/v1/organizations/{orgId}` với body `{"name": "Hack Name", "role": "OWNER"}`.
  - Yêu cầu 3 (mã tổ chức không tồn tại): dùng token của `voter@votenow.local` gọi `GET /api/v1/organizations/00000000-0000-0000-0000-000000000999`.
- **Các bước thực hiện:**
  1. Trên Postman, gửi Yêu cầu 1 (không có token xác thực).
  2. Lấy token đăng nhập của `voter@votenow.local` (qua `POST /api/v1/auth/login`), gửi Yêu cầu 2 kèm `"role": "OWNER"` vào `CT Tech Club`.
  3. Tiếp tục gửi Yêu cầu 3 tới mã UUID tổ chức không tồn tại `00000000-0000-0000-0000-000000000999`.
- **Kết quả mong muốn:**
  - Yêu cầu 1: trả `401 Unauthorized`, `code: "UNAUTHORIZED"`, `message: "Authentication is required to access this resource"`.
  - Yêu cầu 2: trả `403 Forbidden`, `code: "ORG_ACCESS_DENIED"`, `message: "You do not have access to this organization"`; máy chủ bỏ qua vai trò giả mạo và tên `CT Tech Club` giữ nguyên.
  - Yêu cầu 3: trả `403 Forbidden` (`ORG_ACCESS_DENIED`), không rò rỉ thông tin tồn tại của tổ chức và không làm thay đổi dữ liệu.
- **Kết quả thực tế:** _(Điền sau khi chạy)_
- **Trạng thái:** `Not Run`
- **Bug ID:** -
- **Bằng chứng:** Xem ảnh đính kèm Jira: TC-ORG-010.png
