# KẾ HOẠCH KIỂM THỬ (TEST PLAN) — VOTENOW

| Thông tin          | Nội dung                |
| ------------------ | ----------------------- |
| Tên dự án          | VoteNow                 |
| Mã tài liệu        | TEST-PLAN-VOTENOW       |
| Nhóm thực hiện     | CT TEAM                 |
| Thời gian          | 13/12/2026 – 29/01/2027 |
| Số vòng kiểm thử   | 7 Round                 |


## 1. Phạm vi kiểm thử (Test Scope)

### 1.1. Mục tiêu kiểm thử

Đánh giá mức độ đáp ứng yêu cầu chức năng và phi chức năng của VoteNow, phát hiện lỗi trước khi nghiệm thu và đảm bảo tính chính xác, bảo mật, toàn vẹn của dữ liệu bình chọn.

Hoạt động kiểm thử tập trung vào các nghiệp vụ quan trọng gồm xác thực tài khoản, phân quyền, vòng đời chiến dịch, chống bình chọn trùng và tính chính xác của bảng xếp hạng.

### 1.2. Trong phạm vi kiểm thử (In Scope)

| Module                 | Nội dung kiểm thử                                                                                  | Yêu cầu liên quan     |
| ---------------------- | -------------------------------------------------------------------------------------------------- | --------------------- |
| Auth & Profile         | Đăng ký, xác minh email, gửi lại liên kết, đăng nhập, rate limit, đăng xuất, hồ sơ và đổi mật khẩu | FR-AUTH-01–05         |
| Organization & Members | Tạo tổ chức, quản lý thành viên, phân quyền, bảo vệ Owner cuối cùng                                | FR-ORG-01–05          |
| Campaign               | Tạo, chỉnh sửa, công bố, tạm dừng, tiếp tục, kết thúc và lưu trữ                                   | FR-CAM-01, 02, 06, 07 |
| Category & Entry       | Quản lý danh mục, bài dự thi, công bố và ẩn bài                                                    | FR-CAM-03–05          |
| Voting                 | Điều kiện bình chọn, giới hạn bình chọn, tính bất biến và xử lý đồng thời                          | FR-VOTE-01–06, 08     |
| Leaderboard            | Tổng hợp kết quả, đồng hạng, phân trang và quyền xem                                               | FR-VOTE-07            |
| Platform Admin         | Quản lý tài khoản, tra cứu tài nguyên và nhật ký                                                   | FR-ADMIN-01–03        |
| Non-functional         | Hiệu năng, bảo mật, tính dễ sử dụng và tương thích                                                 | SRS 4.3               |

Toàn bộ 14 quy tắc nghiệp vụ từ BR-01 đến BR-14 được sử dụng làm cơ sở xác định kết quả mong đợi.

### 1.3. Ngoài phạm vi kiểm thử (Out of Scope)

- Thanh toán và quản lý gói dịch vụ.
- Ứng dụng di động native.
- Xác minh danh tính nâng cao eKYC.
- WebSocket, Microservices, Redis và event streaming.
- Chức năng gửi lời mời tham gia tổ chức qua email.

Đối với bình chọn ẩn danh, sửa, hủy hoặc chuyển nhượng phiếu, chỉ kiểm tra hệ thống ngăn chặn các thao tác này.

### 1.4. Môi trường kiểm thử

| Thành phần        | Công nghệ/Địa chỉ                             |
| ----------------- | --------------------------------------------- |
| Frontend          | React, TypeScript — `localhost:5173`          |
| Backend           | Java 21, Spring Boot — `localhost:8080`       |
| Database          | PostgreSQL 16 — `localhost:5432`              |
| Email             | Mailpit — `localhost:8025`                    |
| Quản lý lỗi       | Jira                                          |
| Quản lý mã nguồn  | GitHub                                        |

**Điều kiện sẵn sàng kiểm thử**

- Frontend và Backend khởi động thành công.
- PostgreSQL và Mailpit hoạt động bình thường.
- `GET /api/health` trả về HTTP `200` và trạng thái `UP`.
- Tài khoản và dữ liệu mẫu phù hợp với test case.
- Phiên bản mã nguồn được ghi nhận trước khi thực thi.


### 1.5. Tài khoản và vai trò kiểm thử

|Vai trò|Tài khoản|Mục đích|
|---|---|---|
|Visitor|Không đăng nhập|Kiểm thử chức năng công khai|
|Voter|`voter@votenow.local`|Bình chọn và xem bảng xếp hạng|
|Owner|`owner@votenow.local`|Quản lý tổ chức, thành viên và chiến dịch|
|Organizer|`organizer@votenow.local`|Quản lý nội dung và kiểm tra giới hạn quyền|
|Admin|`admin@votenow.local`|Quản trị tài khoản và kiểm tra nhật ký|

---

## 2. Bốn mức kiểm thử (Testing Levels)

### 2.1. Black-box Testing — Kiểm thử hộp đen

|Thành phần|Nội dung|
|---|---|
|Mục tiêu|Kiểm tra chức năng thông qua dữ liệu đầu vào và kết quả đầu ra theo SRS|
|Phạm vi|Toàn bộ chức năng nghiệp vụ|
|Kỹ thuật|Phân vùng tương đương, phân tích giá trị biên, bảng quyết định, chuyển trạng thái|
|Công cụ|Trình duyệt, Excel/Google Sheets, Jira|
|Sản phẩm|Test Case, Test Execution Report, Bug Report và Evidence|

### 2.2. White-box Testing — Kiểm thử hộp trắng

| Thành phần | Nội dung                                                                 |
| ---------- | ------------------------------------------------------------------------ |
| Mục tiêu   | Kiểm tra logic xử lý bên trong mã nguồn, các nhánh điều kiện và ngoại lệ |
| Phạm vi    | Các lớp xử lý nghiệp vụ và validation của Backend                        |
| Kỹ thuật   | Line Coverage, Branch Coverage, kiểm tra điều kiện và các nhánh ngoại lệ |
| Công cụ    | JUnit 5, JaCoCo, Maven                                                   |
| Sản phẩm   | Unit Test, kết quả thực thi, báo cáo Line Coverage và Branch Coverage    |

### 2.3. API Testing — Kiểm thử API

| Thành phần | Nội dung                                                                                      |
| ---------- | --------------------------------------------------------------------------------------------- |
| Mục tiêu   | Kiểm tra tính chính xác của API, dữ liệu phản hồi và quyền truy cập                           |
| Phạm vi    | REST API của các module nghiệp vụ                                                             |
| Kỹ thuật   | Positive Testing, Negative Testing, Boundary Testing, Authentication và Authorization Testing |
| Công cụ    | Postman, Newman, Swagger UI                                                                   |
| Sản phẩm   | Postman Collection, Environment, Test Script và Newman Report                                 |
|            |                                                                                               |


### 2.4. Web Tool Testing — Kiểm thử tự động giao diện

|Thành phần|Nội dung|
|---|---|
|Mục tiêu|Kiểm tra tự động các luồng nghiệp vụ đầu cuối trên trình duyệt|
|Phạm vi|Giao diện tài khoản, tổ chức, chiến dịch, bình chọn và quản trị|
|Kỹ thuật|End-to-End Testing, UI Automation, Data-driven Testing, Regression Testing|
|Công cụ|Playwright|
|Sản phẩm|Automation Test Script, HTML Report, Screenshot và Trace|



---

## 3. Lịch trình kiểm thử (Test Schedule)

Hoạt động kiểm thử được tổ chức thành 7 Round theo lịch Sprint của CT TEAM.

| Round | Thời gian             | Trọng tâm                                  | Mức kiểm thử             | Điều kiện vào                                   | Điều kiện ra                                                          |
| ----- | --------------------- | ------------------------------------------ | ------------------------ | ----------------------------------------------- | --------------------------------------------------------------------- |
| **1** | 13/12–18/12/2026      | Thiết lập môi trường, Smoke Testing        | Black-box, API           | Có mã nguồn và hướng dẫn chạy local             | Có kết quả Smoke, dữ liệu mẫu và test case ban đầu                    |
| **2** | 19/12–25/12/2026      | Chốt SRS, kiểm thử chức năng               | Black-box                | Môi trường và yêu cầu nghiệp vụ sẵn sàng        | Hoàn thành kiểm thử chức năng đợt đầu, ghi nhận lỗi trên Jira         |
| **3** | 26/12/2026–01/01/2027 | Unit Testing và sửa lỗi đợt 1              | White-box                | Xác định lớp và phương thức kiểm thử            | Có Unit Test, JaCoCo Report và kết quả Retest                         |
| **4** | 02/01–08/01/2027      | API Automation, Security và sửa lỗi đợt 2  | API                      | API và dữ liệu kiểm thử sẵn sàng                | Có Newman Report và kết quả kiểm tra phân quyền                       |
| **5** | 09/01–15/01/2027      | UI Automation và sửa lỗi đợt 3             | Web Tool                 | Các luồng giao diện chính hoạt động             | Có Playwright Script và báo cáo thực thi                              |
| **6** | 16/01–22/01/2027      | NFR, Concurrency và sửa lỗi cuối           | Black-box, API, Web Tool | Có môi trường và dữ liệu kiểm thử NFR           | Có báo cáo hiệu năng, bảo mật, tương thích và xử lý đồng thời         |
| **7** | 23/01–29/01/2027      | Code Freeze, Full Regression và nghiệm thu | Cả 4 mức                 | Có bản mã nguồn chốt và bộ test case hoàn chỉnh | Thực thi 100% bộ hồi quy, đánh giá Pass/Fail và lập Final Test Report |


Điều kiện vào và ra được đề xuất dựa trên hoạt động của từng Sprint, cần nhóm duyệt.

### 3.1. Quản lý lỗi

Tester ghi nhận lỗi trên Jira với các thông tin sau:

- Mã test case và module liên quan.
- Môi trường, phiên bản và điều kiện trước.
- Các bước tái hiện lỗi.
- Kết quả mong đợi và kết quả thực tế.
- Mức độ nghiêm trọng.
- Hình ảnh, video hoặc báo cáo làm minh chứng.

### 3.2. Kiểm thử lại và kiểm thử hồi quy

- **Retest:** Thực hiện lại test case đã thất bại sau khi Developer sửa lỗi.
- **Regression:** mỗi Round, khi merge `sprint-X` vào `main`, chạy lại toàn bộ Test Case cũ cùng Test Case mới.
---

## 4. Tiêu chí Pass/Fail

### 4.1. Trạng thái Test Case

| Trạng thái    | Ý nghĩa                                                                 |
| ------------- | ----------------------------------------------------------------------- |
| `Not Run`     | Test case chưa được thực hiện                                           |
| `PASS`        | Kết quả thực tế đáp ứng toàn bộ kết quả mong đợi                        |
| `FAIL`        | Có ít nhất một kết quả thực tế khác kết quả mong đợi                    |
| `BLOCKED`     | Không thể hoàn thành do điều kiện môi trường hoặc chức năng phụ thuộc   |
| `Retest PASS` | Test case từng thất bại đã được kiểm thử lại thành công sau khi sửa lỗi |

### 4.2. Phân loại Test Case

|Nhãn|Mục đích|
|---|---|
|`SMOKE`|Kiểm tra nhanh khả năng hoạt động cơ bản của hệ thống trước khi kiểm thử chi tiết|
|`CORE`|Kiểm tra các chức năng nghiệp vụ cốt lõi có ảnh hưởng trực tiếp đến hoạt động của VoteNow|

Test case được phân loại theo mục đích kiểm thử và mức độ quan trọng của chức năng. Tỷ lệ Pass yêu cầu của từng nhóm được quy định tại mục 4.5.

### 4.3. Mức độ nghiêm trọng của lỗi


| Mức độ | Định nghĩa | Điều kiện nghiệm thu (Round 7) |
|---|---|---|
| Highest | Sập hệ thống, mất hoặc lộ dữ liệu, vote trùng | Không còn lỗi mở |
| High | Chức năng cốt lõi sai, không có cách tránh | Không còn lỗi mở |
| Medium | Chức năng sai nhưng có cách tránh | Tối đa 5 lỗi mở, có người phụ trách và kế hoạch sửa |
| Low | Lỗi giao diện, chính tả | Được phép còn, có ghi nhận |

### 4.4. Tiêu chí độ bao phủ mã nguồn

|Chỉ số|Ngưỡng yêu cầu|Phạm vi đánh giá|
|---|---|---|
|Line Coverage|≥ 80%|Từng lớp được kiểm thử|
|Branch Coverage|≥ 70%|Từng lớp được kiểm thử|

- **Line Coverage:** Tỷ lệ dòng mã thực thi đã được chạy trong quá trình kiểm thử.
- **Branch Coverage:** Tỷ lệ nhánh quyết định đã được thực thi trong quá trình kiểm thử.

Kết quả được lấy từ báo cáo JaCoCo. Mỗi lớp thuộc phạm vi kiểm thử được đánh giá riêng theo cả hai chỉ số.

**Nguồn:** Tiêu chí do người phụ trách task cung cấp, chờ đối chiếu tài liệu chính thức.

### 4.5. Tiêu chí hoàn thành kiểm thử (Exit Criteria)

| Tiêu chí | Round 2–6 | Round 7 |
|---|---|---|
| Tỷ lệ Test Case đã thực thi | ≥ 95% | 100% |
| Tỷ lệ Pass tổng thể | ≥ 80% | ≥ 95% |
| Tỷ lệ Pass nhóm SMOKE | 100% | 100% |
| Tỷ lệ Pass nhóm CORE | ≥ 90% | 100% |
| Lỗi Highest / High còn mở | Có người phụ trách và hạn sửa | 0 |
| Lỗi Medium còn mở | Được theo dõi | Tối đa 5 |
| Lỗi Low còn mở | Được ghi nhận | Được ghi nhận |
| Test Case BLOCKED | Có lý do và hướng xử lý | 0 |
| Line / Branch Coverage (từ Round 3) | Theo dõi tiến độ | ≥ 80% / ≥ 70% từng lớp |

Tỷ lệ Pass = (PASS + Retest PASS) / số Test Case đã thực thi.
Round 7 chỉ được nghiệm thu khi đạt tất cả tiêu chí.

