# WHITE-BOX UNIT TEST REPORT — MODULE AUTH & PROFILE (`AuthService`)

- **Lớp kiểm thử:** `com.votenow.auth.AuthService` (`backend/src/main/java/com/votenow/auth/AuthService.java`)
- **File Unit Test:** `backend/src/test/java/com/votenow/auth/AuthServiceTest.java`
- **Mã Jira Task:** `VN-43`
- **Nhánh Git:** `sprint-3-VN-43-wb-auth`
- **Người thực hiện:** Nguyễn Phú Thuận (`thuanng1305`)
- **Ngày thực thi:** `2026-12-31` (Sprint 3 — Round 3)
- **Kết quả JaCoCo tổng lớp `AuthService`:** *(Từ lệnh `mvn -f backend/pom.xml clean -Dtest=AuthServiceTest test jacoco:report`)*
  - **Missed Instructions / Cov.:** `44 of 791` -> **`94.4%`** (`747/791` instructions covered)
  - **Missed Branches / Cov.:** `11 of 62` -> **`82.3%`** (`51/62` branches covered) -> **Đạt chỉ tiêu `Branch >= 70%`** (`docs/TEST-PLAN.md`)
  - **Missed Lines / Total Lines:** `6 / 179` -> **`96.6%`** (`173/179` lines covered) -> **Đạt chỉ tiêu `Line >= 80%`** (`docs/TEST-PLAN.md`)
  - **Missed Methods / Total Methods:** `5 / 24` (**`79.2%`** — `19/24` methods covered)
  - **Missed Complexity / Total Complexity:** `16 / 55` (`39/55` complexity covered)
  - **Chi tiết các hàm chính:**
    - `login`: Instructions `100%`, Branches `100%` (`29` lines, `0` missed)
    - `register`: Instructions `100%`, Branches `100%` (`23` lines, `0` missed)
    - `verifyEmail`: Instructions `100%`, Branches `83.3%` (`19` lines, `0` missed)
    - `getProfile`: Instructions `100%`, Branches `n/a` (`3` lines, `0` missed)
    - `logout`: Instructions `100%`, Branches `50.0%` (`4` lines, `0` missed)
    - `updateProfile`: Instructions `94.5%`, Branches `83.3%` (`15` lines, `1` missed)
    - `changePassword`: Instructions `90.6%`, Branches `70.0%` (`17` lines, `2` missed)
    - `resendVerification`: Instructions `86.7%`, Branches `50.0%` (`8` lines, `1` missed)
- **Ảnh minh chứng JaCoCo (`backend/target/site/jacoco/index.html`):**
  (https://huuquyet120406.atlassian.net/browse/VN-43?atlOrigin=eyJpIjoiZGIxODAxNzAyNmU2NDU3NWE1YmZjM2RjZTYyOWI5ZjUiLCJwIjoiaiJ9)

---

## 1. Sơ đồ luồng điều khiển (CFG) & Tính độ phức tạp Cyclomatic `V(G)`

**Hàm trọng tâm minh họa:** `AuthService.login(AuthDtos.LoginRequest request)` (`backend/src/main/java/com/votenow/auth/AuthService.java`, dòng 173-217).

```mermaid
---
config:
  layout: elk
  theme: dark
---
flowchart TD
    S(["Start: login"]) --> P1{"P1: request == null?"}
    P1 -- Yes --> E1["Throw 400<br/>VALIDATION_ERROR"] --> Z(["End"])
    P1 -- No --> P2{"P2: password == null ||<br/>empty?"}
    P2 -- Yes --> E2["Throw 400<br/>VALIDATION_ERROR (password)"] --> Z
    P2 -- No --> Lookup["checkLoginAllowed &<br/>findByEmail"] --> P3{"P3: Không thấy user ||<br/>sai mật khẩu?"}
    P3 -- Yes --> E3["recordLoginFailure &<br/>Throw 401 INVALID_CREDENTIALS"] --> Z
    P3 -- No --> P4{"P4: status ==<br/>SUSPENDED?"}
    P4 -- Yes --> E4["Throw 403<br/>ACCOUNT_SUSPENDED (FR-AUTH-05)"] --> Z
    P4 -- No --> P5{"P5: status ==<br/>PENDING_VERIFICATION?"}
    P5 -- Yes --> E5["Throw 403<br/>EMAIL_NOT_VERIFIED"] --> Z
    P5 -- No --> Save["clearLoginFailures, issueToken,<br/>save AuthSession & return LoginResponse"] --> Z
```

### Tính độ phức tạp Cyclomatic `V(G)`
- Số nút quyết định (Predicate nodes): `P = 5` (`P1` .. `P5`)
  1. `P1`: `if (request == null)`
  2. `P2`: `if (request.password() == null || request.password().isEmpty())`
  3. `P3`: `if (userOpt.isEmpty() || !passwordEncoder.matches(request.password(), userOpt.get().getPasswordHash()))`
  4. `P4`: `if (user.getStatus() == UserStatus.SUSPENDED)` *(chặn tài khoản bị đình chỉ theo `FR-AUTH-05`)*
  5. `P5`: `if (user.getStatus() == UserStatus.PENDING_VERIFICATION)`
- Áp dụng 2 công thức:
  - `V(G) = P + 1 = 5 + 1 = 6`
  - `V(G) = E - N + 2 = 18 - 14 + 2 = 6` *(14 nút, 18 cạnh)*
- **Kết luận:** Cần tối thiểu **6 đường đi độc lập** để phủ toàn bộ luồng điều khiển của `login`.

### Ánh xạ 6 đường đi độc lập sang 6 Unit Test (`N / A / B`)

| Đường đi | Loại | Nhánh quyết định | Hàm test trong `AuthServiceTest` | Kết quả |
|---|---|---|---|---|
| Path 1 | `[A]` | `P1 = Yes` (`request == null`) | `login_nullRequest_throwsValidationError` | `PASS` |
| Path 2 | `[A]` | `P1 = No -> P2 = Yes` (`password null/empty`) | `login_nullOrEmptyPassword_throwsValidationError` | `PASS` |
| Path 3 | `[A]` | `P1 = No -> P2 = No -> P3 = Yes` (sai email/mật khẩu) | `login_unknownEmailOrWrongPassword_recordsFailureAndThrowsUnauthorized` | `PASS` |
| Path 4 | `[A]` | `P1 = No -> P2 = No -> P3 = No -> P4 = Yes` (`SUSPENDED`) | `login_suspendedAccount_throwsAccountSuspended` | `PASS` |
| Path 5 | `[A]` | `P1 = No -> P2 = No -> P3 = No -> P4 = No -> P5 = Yes` (`PENDING_VERIFICATION`) | `login_pendingVerificationAccount_throwsEmailNotVerified` | `PASS` |
| Path 6 | `[N]` | `P1 = No -> P2 = No -> P3 = No -> P4 = No -> P5 = No` (`ACTIVE`) | `login_activeUserWithValidCredentials_issuesJwtSavesSessionAndReturnsProfile` | `PASS` |

---

## 2. Bảng `UNIT TEST REPORT` tổng hợp toàn bộ `AuthService`

- **`N` (Normal):** Luồng hợp lệ thông thường (`9` test = `42.9%`)
- **`A` (Abnormal):** Dữ liệu `null`, rỗng, trùng email, sai mật khẩu (`401`), tài khoản `SUSPENDED` / chưa xác thực (`403`), trường cấm (`400`) (`10` test = `47.6%`)
- **`B` (Boundary):** Giá trị biên hết hạn token (`expiresAt == now`), biên độ dài mật khẩu mới (`7` ký tự `< 8` & trùng mật khẩu cũ `8` ký tự) (`2` test = `9.5%`)

| Hàm (Method) | Kết quả | Passed | Failed | Untested | N | A | B | Total | Line Cov (%) | Branch Cov (%) |
|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| `register` | `PASS` | 4 | 0 | 0 | 2 | 2 | 0 | 4 | 100.0% (23/23) | 100.0% (8/8) |
| `verifyEmail` | `PASS` | 3 | 0 | 0 | 1 | 1 | 1 | 3 | 100.0% (19/19) | 83.3% (10/12) |
| `resendVerification` | `PASS` | 1 | 0 | 0 | 1 | 0 | 0 | 1 | 87.5% (7/8) | 50.0% (1/2) |
| `login` *(CFG mẫu)* | `PASS` | 6 | 0 | 0 | 1 | 5 | 0 | 6 | 100.0% (29/29) | 100.0% (14/14) |
| `logout` | `PASS` | 1 | 0 | 0 | 1 | 0 | 0 | 1 | 100.0% (4/4) | 50.0% (2/4) |
| `getProfile` | `PASS` | 1 | 0 | 0 | 1 | 0 | 0 | 1 | 100.0% (3/3) | N/A |
| `updateProfile` | `PASS` | 2 | 0 | 0 | 1 | 1 | 0 | 2 | 93.3% (14/15) | 83.3% (5/6) |
| `changePassword` | `PASS` | 3 | 0 | 0 | 1 | 1 | 1 | 3 | 88.2% (15/17) | 70.0% (7/10) |
| **Tổng cộng (`AuthService`)** | **`PASS`** | **21** | **0** | **0** | **9** | **10** | **2** | **21** | **96.6% (173/179)** | **82.3% (51/62)** |

*\*Ghi chú:*
- *Tổng toàn lớp `173/179` lines (`96.6%`) và `51/62` branches (`82.3%`) bao gồm thêm constructor (`13/13`), static initializer (`1/1`), các hàm helper `toProfileResponse` (`15/15`), `createVerificationToken` (`11/11`), `sendVerificationLink` (`4/4`), `sha256Hex` (`3/5` — nhánh `catch NoSuchAlgorithmException` không xảy ra trên JVM chuẩn), và các lambda nội bộ.*

### Chi tiết 21 `@Test` trong `AuthServiceTest`

| STT | Hàm nghiệp vụ | Loại | Tên hàm `@Test` | Kết quả |
|---:|---|---|---|---|
| 1 | `register` | `[N]` | `register_newEmailWithDisplayName_savesUserAndSendsVerificationEmail` | `PASS` |
| 2 | `register` | `[N]` | `register_blankDisplayName_derivesDisplayNameFromEmail` | `PASS` |
| 3 | `register` | `[A]` | `register_duplicateEmail_returnsGenericMessageWithoutSaving` | `PASS` |
| 4 | `register` | `[A]` | `register_nullRequest_throwsBadRequest` | `PASS` |
| 5 | `verifyEmail` | `[N]` | `verifyEmail_validToken_activatesUserAndMarksTokenUsed` | `PASS` |
| 6 | `verifyEmail` | `[B]` | `verifyEmail_tokenExpiresAtExactNow_throwsInvalidToken` | `PASS` |
| 7 | `verifyEmail` | `[A]` | `verifyEmail_blankOrUsedOrAlreadyActive_throwsBadRequest` | `PASS` |
| 8 | `resendVerification` | `[N]` | `resendVerification_pendingUser_invalidatesOldAndSendsNewLink` | `PASS` |
| 9 | `login` *(Path 1)* | `[A]` | `login_nullRequest_throwsValidationError` | `PASS` |
| 10 | `login` *(Path 2)* | `[A]` | `login_nullOrEmptyPassword_throwsValidationError` | `PASS` |
| 11 | `login` *(Path 3)* | `[A]` | `login_unknownEmailOrWrongPassword_recordsFailureAndThrowsUnauthorized` | `PASS` |
| 12 | `login` *(Path 4)* | `[A]` | `login_suspendedAccount_throwsAccountSuspended` | `PASS` |
| 13 | `login` *(Path 5)* | `[A]` | `login_pendingVerificationAccount_throwsEmailNotVerified` | `PASS` |
| 14 | `login` *(Path 6)* | `[N]` | `login_activeUserWithValidCredentials_issuesJwtSavesSessionAndReturnsProfile` | `PASS` |
| 15 | `logout` | `[N]` | `logout_validBearerToken_revokesActiveSession` | `PASS` |
| 16 | `getProfile` | `[N]` | `getProfile_existingUser_returnsProfileResponse` | `PASS` |
| 17 | `updateProfile` | `[N]` | `updateProfile_validDisplayName_savesAndReturnsProfile` | `PASS` |
| 18 | `updateProfile` | `[A]` | `updateProfile_disallowedFields_throwsDisallowedFieldError` | `PASS` |
| 19 | `changePassword` | `[N]` | `changePassword_validPasswords_updatesHashAndRevokesOtherSessions` | `PASS` |
| 20 | `changePassword` | `[A]` | `changePassword_wrongCurrentPassword_throwsValidationError` | `PASS` |
| 21 | `changePassword` | `[B]` | `changePassword_boundaryShortOrSameNewPassword_throwsValidationError` | `PASS` |
