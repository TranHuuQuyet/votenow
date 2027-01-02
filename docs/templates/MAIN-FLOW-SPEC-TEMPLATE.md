# ĐẶC TẢ CHI TIẾT MAIN FLOW — VOTENOW

| Thông tin | Nội dung *(Thành viên tự điền)* |
|---|---|
| **Tên dự án / Project Code** | `VoteNow` *(thay bằng mã dự án nếu GV quy định)* |
| **Nhóm** | CT TEAM |
| **Họ và tên sinh viên** | `<Họ và Tên>` (`<Ký hiệu: TQ/QT/CM/TN/T/TT/CH>`) |
| **MSSV** | `<Nhập MSSV>` |
| **Main Flow phụ trách** | `MF<X> — <Tên Main Flow>` |
| **Phạm vi SRS / Service Backend** | `<VD: FR-AUTH-01..05 | AuthService.java>` |
| **Tên file PDF nộp E-Learning** | `[Project_code]_<HoTenKhongDau>.pdf` *(VD: `VoteNow_NguyenPhuThuan.pdf`)* |
| **Ngày hoàn thành** | `08/01/2027` |

---

## 1. Tổng quan Main Flow phụ trách

- **Mô tả ngắn luồng nghiệp vụ chính:** *(2–3 câu mô tả luồng từ lúc người dùng bắt đầu đến khi hoàn tất).*
- **Tác nhân (Actor) tham gia:** *(VD: Guest / Voter / Organizer / Owner / Platform Admin).*
- **Danh sách các Function Requirements (`F1, F2, ...`) trong Main Flow:**

| Mã hàm | Tên chức năng (Function) | Mã SRS (`FR`) | API Endpoint | Service xử lý |
|---|---|---|---|---|
| `F1` | `<Tên hàm 1>` | `FR-...` | `POST /api/v1/...` | `<TênService>` |
| `F2` | `<Tên hàm 2>` | `FR-...` | `GET /api/v1/...` | `<TênService>` |
| `F3` | `<Tên hàm 3>` | `FR-...` | `PUT /api/v1/...` | `<TênService>` |

---

## 2. Ví dụ mẫu cách viết chuẩn *(Xóa mục này trước khi xuất PDF nộp)*

### `F1: Login` — Đăng nhập hệ thống (`FR-AUTH-02`)
- **API Endpoint:** `POST /api/v1/auth/login`
- **Service xử lý:** `AuthService.login(LoginRequest request)`
- **Tiền điều kiện (Precondition):** Tài khoản đã đăng ký và đã xác minh email (`status == ACTIVE`).
- **`Par` (Tham số đầu vào):**

| STT | Tên tham số | Kiểu dữ liệu | Vị trí | Bắt buộc | Mô tả |
|---:|---|---|---|---|---|
| 1 | `email` | `String` | Body JSON | Có | Địa chỉ email tài khoản |
| 2 | `password` | `String` | Body JSON | Có | Mật khẩu đăng nhập |

- **`St` (Ràng buộc / Constraints):**
  1. `request`: Không được `null` (`400 VALIDATION_ERROR`).
  2. `email`: Không rỗng/null, tự động `trim()` và chuyển chữ thường (`lowercase`), đúng định dạng email hợp lệ, độ dài `<= 255` ký tự (`400 VALIDATION_ERROR`).
  3. `password`: Không được `null` hoặc rỗng (`len >= 1`, khi đăng ký yêu cầu `8 <= len <= 128`) (`400 VALIDATION_ERROR`).
  4. **Xác thực:** Email phải tồn tại trong DB và `password` khớp `passwordHash` (BCrypt) → nếu sai trả về `401 INVALID_CREDENTIALS`.
  5. **Trạng thái tài khoản:**
     - Nếu `status == SUSPENDED` → chặn `403 ACCOUNT_SUSPENDED` (`FR-AUTH-05`).
     - Nếu `status == PENDING_VERIFICATION` → chặn `403 EMAIL_NOT_VERIFIED`.
  6. **Rate Limit (`NFR-SEC`):** Quá `5` lần đăng nhập sai liên tiếp trong `15` phút → khóa tạm thời `429 LOGIN_RATE_LIMITED`.
- **Đầu ra kỳ vọng (Output):** `200 OK` — trả về `accessToken` (`Bearer JWT`), `expiresAt` và thông tin `user` profile; lưu phiên mới vào bảng `auth_sessions`.

---

## 3. Thiết kế chi tiết các Function Requirements (`F1, F2, ...`)

> **Hướng dẫn:** Copy khối dưới đây cho từng hàm `F1, F2, F3...` trong Main Flow của bạn. Đối chiếu trực tiếp với `docs/SRS.md` (mục `3.1 Validation Rules` & `4.1 Business Rules`) và file `*Service.java` / `*Dtos.java` trong `backend/src/main/java/com/votenow/`.

### `F1: <Tên chức năng>` (`<FR-XXX-01>`)
- **API Endpoint:** `<METHOD /api/v1/...>`
- **Service xử lý:** `<TenService.tenHam(...)>`
- **Tiền điều kiện (Precondition):** `<VD: Đã đăng nhập với role OWNER / Không cần đăng nhập>`
- **`Par` (Tham số đầu vào):**

| STT | Tên tham số | Kiểu dữ liệu | Vị trí (`Path/Query/Body/Header`) | Bắt buộc | Mô tả |
|---:|---|---|---|---|---|
| 1 | `<param_1>` | `String / UUID / int` | `Body` | Có | `<Mô tả>` |
| 2 | `<param_2>` | `String` | `Body` | Không | `<Mô tả>` |

- **`St` (Ràng buộc / Constraints):**
  1. `<param_1>`: `<Format, min/max length, giá trị hợp lệ, mã lỗi HTTP nếu vi phạm>`
  2. `<param_2>`: `<Ràng buộc độ dài / null / giá trị mặc định>`
  3. **Phân quyền & Nghiệp vụ (`BR`):** `<Role nào được gọi, trạng thái hợp lệ, mã lỗi 401/403/404/409>`
- **Đầu ra kỳ vọng (Output):** `<HTTP 200/201/202 + các trường JSON trả về & thay đổi DB / Audit Log>`

---

### `F2: <Tên chức năng>` (`<FR-XXX-02>`)
- **API Endpoint:** `<METHOD /api/v1/...>`
- **Service xử lý:** `<TenService.tenHam(...)>`
- **Tiền điều kiện (Precondition):** `<...>`
- **`Par` (Tham số đầu vào):**

| STT | Tên tham số | Kiểu dữ liệu | Vị trí | Bắt buộc | Mô tả |
|---:|---|---|---|---|---|
| 1 | `<param_1>` | `<type>` | `<location>` | `<Có/Không>` | `<Mô tả>` |

- **`St` (Ràng buộc / Constraints):**
  1. `<Ràng buộc 1>`
  2. `<Ràng buộc 2>`
- **Đầu ra kỳ vọng (Output):** `<...>`

---

*(Nhân bản thêm `F3`, `F4`, ... cho đủ toàn bộ chức năng trong Main Flow của bạn)*

---

## 4. Bảng tổng hợp Giá trị Biên (BVA) phục vụ Test Data CSV (Sprint 4)

> **Mẹo 1 công đôi việc:** Tóm tắt các mốc biên từ mục `St` ở trên vào bảng này để dùng thẳng làm file `tests/api/data/<module>-bva.csv` chạy trên Postman Runner / Newman.

| Hàm | Tham số (`Par`) | Ràng buộc (`St`) | Biên dưới (`Min- / Min / Min+`) | Giá trị chuẩn (`Nom`) | Biên trên (`Max- / Max / Max+`) |
|---|---|---|---|---|---|
| `F1` | `<VD: name>` | `2 <= len <= 100` | `1 / 2 / 3` ký tự | `20` ký tự | `99 / 100 / 101` ký tự |
| `F2` | `<...>` | `<...>` | `<...>` | `<...>` | `<...>` |

---

## 5. Checklist trước khi xuất PDF nộp E-Learning (Hạn: Thứ 6 `08/01/2027` — 23:50)
- [ ] Đã điền đầy đủ thông tin sinh viên, MSSV, Main Flow phụ trách.
- [ ] Đã xóa mục **2. Ví dụ mẫu** (trừ khi bạn phụ trách `MF1 — Auth`).
- [ ] Liệt kê đủ toàn bộ chức năng `F1, F2...` trong Main Flow kèm rõ **`Par`** (tham số) và **`St`** (ràng buộc + mã lỗi HTTP) khớp 100% với `docs/SRS.md` & code Backend.
- [ ] Xuất sang **PDF** (bằng VS Code *Markdown PDF* / Google Docs / Word) và đặt tên đúng chuẩn **`[Project_code]_Student_Name.pdf`** trước khi nộp lên E-Learning.
