# WHITE-BOX UNIT TEST REPORT — MODULE ORGANIZATION & MEMBERS (`OrganizationService`)

- **Lớp kiểm thử:** `com.votenow.organization.OrganizationService` (`backend/src/main/java/com/votenow/organization/OrganizationService.java`)
- **File Unit Test:** `backend/src/test/java/com/votenow/organization/OrganizationServiceTest.java`
- **Mã Jira Task:** `VN-44`
- **Nhánh Git:** `sprint-3-VN-44-wb-org`
- **Người thực hiện:** Trần Gia Thuận (`TT`)
- **Ngày thực thi:** `2026-12-30` (Sprint 3 — Round 3)
- **Kết quả JaCoCo tổng lớp `OrganizationService`:** *(Từ lệnh `mvn -f backend/pom.xml clean -Dtest=OrganizationServiceTest test jacoco:report`)*
  - **Missed Instructions / Cov.:** `143 of 819` -> **`82%`** (`676/819` instructions covered)
  - **Missed Branches / Cov.:** `15 of 50` -> **`70%`** (`35/50` branches covered) -> **Đạt chỉ tiêu `Branch >= 70%`** (`docs/TEST-PLAN.md`)
  - **Missed Lines / Total Lines:** `25 / 170` -> **`85.3%`** (`145/170` lines covered) -> **Đạt chỉ tiêu `Line >= 80%`** (`docs/TEST-PLAN.md`)
  - **Missed Methods / Total Methods:** `9 / 26` (**`65.4%`** — `17/26` methods covered)
  - **Missed Complexity / Total Complexity:** `24 / 51` (`27/51` complexity covered)
  - **Chi tiết các hàm chính:**
    - `addMember`: Instructions `100%`, Branches `100%` (`31` lines, `0` missed)
    - `getOrganizationStats`: Instructions `100%`, Branches `100%` (`15` lines, `0` missed)
    - `listMembers`: Instructions `100%`, Branches `n/a` (`9` lines, `0` missed)
    - `requireOwner`: Instructions `100%`, Branches `100%` (`4` lines, `0` missed)
    - `createOrganization`: Instructions `95%`, Branches `50%` (`22` lines, `1` missed)
    - `updateOrganization`: Instructions `93%`, Branches `50%` (`13` lines, `1` missed)
    - `updateMemberRole`: Instructions `92%`, Branches `50%` (`23` lines, `2` missed)
    - `removeMember`: Instructions `68%`, Branches `50%` (`14` lines, `5` missed)
    - `listMyOrganizations`: Instructions `0%` (`8` lines, `8` missed)
    - `getOrganization`: Instructions `0%` (`5` lines, `5` missed)
- **Ảnh minh chứng JaCoCo (`backend/target/site/jacoco/index.html`):**
  *(https://huuquyet120406.atlassian.net/jira/browse/VN-44?attachmentId=10138)*

---

## 1. Sơ đồ luồng điều khiển (CFG) & Tính độ phức tạp Cyclomatic `V(G)`

**Hàm trọng tâm minh họa:** `OrganizationService.addMember(AuthenticatedUser principal, UUID orgId, AddMemberRequest request)` (`backend/src/main/java/com/votenow/organization/OrganizationService.java`, dòng 179-230).

```mermaid
flowchart TD
    S(["Start: addMember"]) --> P1{"P1: Là OWNER trong org?"}
    P1 -- No --> E1["Throw 403 Forbidden"] --> Z(["End"])
    P1 -- Yes --> P2{"P2: request == null || role == null?"}
    P2 -- Yes --> E2["Throw 400 VALIDATION_ERROR"] --> Z
    P2 -- No --> P3{"P3: request.userId != null?"}
    P3 -- Yes --> U1["Tìm user theo userId"] --> P5{"P5: Tìm thấy user?"}
    P3 -- No --> P4{"P4: email khác rỗng?"}
    P4 -- Yes --> U2["Chuẩn hóa & tìm theo email"] --> P5
    P4 -- No --> E3["Throw 400 thiếu userId/email"] --> Z
    P5 -- No --> E4["Throw 404 USER_NOT_FOUND"] --> Z
    P5 -- Yes --> P6{"P6: status != ACTIVE?"}
    P6 -- Yes --> E5["Throw 400 USER_NOT_ACTIVE"] --> Z
    P6 -- No --> P7{"P7: Đã là thành viên org?"}
    P7 -- Yes --> E6["Throw 409 MEMBER_ALREADY_EXISTS"] --> Z
    P7 -- No --> Save["Lưu member + Audit Log MEMBER_ADD"] --> Z
```

### Tính độ phức tạp Cyclomatic `V(G)`
- Số nút quyết định (Predicate nodes): `P = 7` (`P1` .. `P7`)
  1. `P1`: `requireOwner(orgId, principal.userId())` (kiểm tra quyền `OWNER` trong tổ chức)
  2. `P2`: `if (request == null || request.role() == null)`
  3. `P3`: `if (request.userId() != null)`
  4. `P4`: `else if (request.email() != null && !request.email().trim().isEmpty())`
  5. `P5`: `orElseThrow` khi tìm `User` trong `userRepository`
  6. `P6`: `if (target.getStatus() != UserStatus.ACTIVE)`
  7. `P7`: `if (memberRepository.existsByOrganizationIdAndUserId(orgId, target.getId()))`
- Áp dụng 2 công thức:
  - `V(G) = P + 1 = 7 + 1 = 8`
  - `V(G) = E - N + 2 = 24 - 18 + 2 = 8` *(18 nút, 24 cạnh)*
- **Kết luận:** Cần tối thiểu **8 đường đi độc lập** để phủ toàn bộ luồng điều khiển của `addMember`.

### Ánh xạ 8 đường đi độc lập sang 8 Unit Test (`N / A / B`)

| Đường đi | Loại | Nhánh quyết định | Hàm test trong `OrganizationServiceTest` | Kết quả |
|---|---|---|---|---|
| Path 1 | `[A]` | `P1 = No` (không phải `OWNER`) | `addMember_nonOwnerOrganizer_throwsOwnerRoleRequired` | `PASS` |
| Path 2 | `[A]` | `P1 = Yes -> P2 = Yes` (`request/role null`) | `addMember_nullRequestOrNullRole_throwsValidationError` | `PASS` |
| Path 3 | `[A]` | `P1 = Yes -> P2 = No -> P3 = No -> P4 = No` | `addMember_missingUserIdAndBlankEmail_throwsValidationError` | `PASS` |
| Path 4 | `[A]` | `P1 = Yes -> P2 = No -> P3/P4 -> P5 = No` | `addMember_unknownUserIdOrEmail_throwsUserNotFound` | `PASS` |
| Path 5 | `[A]` | `P1 = Yes -> P2 = No -> P3 = Yes -> P5 = Yes -> P6 = Yes` | `addMember_inactiveUser_throwsUserNotActive` | `PASS` |
| Path 6 | `[A]` | `P1 = Yes -> P2 = No -> P3 = Yes -> P5 = Yes -> P6 = No -> P7 = Yes` | `addMember_alreadyMember_throwsMemberAlreadyExists` | `PASS` |
| Path 7 | `[N]` | `P1 = Yes -> P2 = No -> P3 = Yes -> P5 = Yes -> P6 = No -> P7 = No` | `addMember_ownerAddsActiveUserByUserId_savesMemberAndAuditLog` | `PASS` |
| Path 8 | `[N]` | `P1 = Yes -> P2 = No -> P3 = No -> P4 = Yes -> P5 = Yes -> P6 = No -> P7 = No` | `addMember_ownerAddsActiveUserByEmail_normalizesEmailAndSavesMember` | `PASS` |

---

## 2. Bảng `UNIT TEST REPORT` tổng hợp toàn bộ `OrganizationService`

- **`N` (Normal):** Luồng hợp lệ thông thường (`7` test = `46.7%`)
- **`A` (Abnormal):** Dữ liệu `null`, thiếu thông tin, sai quyền (`403`), không tồn tại (`404`), trùng lặp (`409`) (`7` test = `46.7%`)
- **`B` (Boundary):** Giá trị biên bảo vệ `OWNER` hoạt động cuối cùng (`activeOwners == 1`) (`1` test = `6.7%`)

| Hàm (Method) | Kết quả | Passed | Failed | Untested | N | A | B | Total | Line Cov (%) | Branch Cov (%) |
|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| `createOrganization` | `PASS` | 1 | 0 | 0 | 1 | 0 | 0 | 1 | 95.5% (21/22) | 50.0% (1/2) |
| `getOrganization` | `PASS` | 1 | 0 | 0 | 0 | 1 | 0 | 1 | 0.0% (0/5)* | N/A |
| `listMembers` | `PASS` | 1 | 0 | 0 | 1 | 0 | 0 | 1 | 100.0% (9/9) | N/A |
| `updateOrganization` | `PASS` | 1 | 0 | 0 | 1 | 0 | 0 | 1 | 92.3% (12/13) | 50.0% (1/2) |
| `addMember` *(CFG mẫu)* | `PASS` | 8 | 0 | 0 | 2 | 6 | 0 | 8 | 100.0% (31/31) | 100.0% (14/14) |
| `updateMemberRole` | `PASS` | 1 | 0 | 0 | 1 | 0 | 0 | 1 | 91.3% (21/23) | 50.0% (8/16) |
| `removeMember` | `PASS` | 1 | 0 | 0 | 0 | 0 | 1 | 1 | 64.3% (9/14) | 50.0% (5/10) |
| `getOrganizationStats` | `PASS` | 1 | 0 | 0 | 1 | 0 | 0 | 1 | 100.0% (15/15) | 100.0% (4/4) |
| **Tổng cộng (`OrganizationService`)** | **`PASS`** | **15** | **0** | **0** | **7** | **7** | **1** | **15** | **85.3% (145/170)** | **70.0% (35/50)** |

*\*Ghi chú:*
- *`getOrganization` dừng ở hàm helper `requireMembership` (`2/2` lines `100%`, ném `403 ORG_ACCESS_DENIED`) trước khi vào phần thân đọc chi tiết org (`5` lines); vì vậy thân hàm `getOrganization` hiện `0/5` trên JaCoCo.*
- *Tổng toàn lớp `145/170` lines và `35/50` branches bao gồm thêm constructor (`11/11`), `requireMembership` (`2/2`), `requireOwner` (`4/4` lines, `2/2` branches), `toResponse` (`7/7`), các lambda được phủ (`3/3` trong `listMembers`, `2/2` branches trong lambda của `getOrganizationStats`), và `listMyOrganizations` (`0/8` do không nằm trong bộ `15` test cốt lõi).*

### Chi tiết 15 `@Test` trong `OrganizationServiceTest`

| STT | Hàm nghiệp vụ | Loại | Tên hàm `@Test` | Kết quả |
|---:|---|---|---|---|
| 1 | `createOrganization` | `[N]` | `createOrganization_validRequest_savesOrgAndAssignsCreatorAsOwner` | `PASS` |
| 2 | `getOrganization` | `[A]` | `getOrganization_nonMember_throwsOrgAccessDenied` | `PASS` |
| 3 | `listMembers` | `[N]` | `listMembers_existingMember_returnsUsersAndSkipsOrphanMembers` | `PASS` |
| 4 | `updateOrganization` | `[N]` | `updateOrganization_ownerUpdatesValidDetails_savesAndReturnsUpdated` | `PASS` |
| 5 | `addMember` *(Path 1)* | `[A]` | `addMember_nonOwnerOrganizer_throwsOwnerRoleRequired` | `PASS` |
| 6 | `addMember` *(Path 2)* | `[A]` | `addMember_nullRequestOrNullRole_throwsValidationError` | `PASS` |
| 7 | `addMember` *(Path 3)* | `[A]` | `addMember_missingUserIdAndBlankEmail_throwsValidationError` | `PASS` |
| 8 | `addMember` *(Path 4)* | `[A]` | `addMember_unknownUserIdOrEmail_throwsUserNotFound` | `PASS` |
| 9 | `addMember` *(Path 5)* | `[A]` | `addMember_inactiveUser_throwsUserNotActive` | `PASS` |
| 10 | `addMember` *(Path 6)* | `[A]` | `addMember_alreadyMember_throwsMemberAlreadyExists` | `PASS` |
| 11 | `addMember` *(Path 7)* | `[N]` | `addMember_ownerAddsActiveUserByUserId_savesMemberAndAuditLog` | `PASS` |
| 12 | `addMember` *(Path 8)* | `[N]` | `addMember_ownerAddsActiveUserByEmail_normalizesEmailAndSavesMember` | `PASS` |
| 13 | `updateMemberRole` | `[N]` | `updateMemberRole_ownerDemotesSecondActiveOwner_updatesRole` | `PASS` |
| 14 | `removeMember` | `[B]` | `removeMember_removeLastActiveOwner_throwsLastOwnerProtected` | `PASS` |
| 15 | `getOrganizationStats` | `[N]` | `getOrganizationStats_existingMember_aggregatesCampaignsEntriesAndVotes` | `PASS` |
