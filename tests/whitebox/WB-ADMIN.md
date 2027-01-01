# WHITE-BOX UNIT TEST REPORT — MODULE ADMIN (`AdminService`)

- **Lớp kiểm thử:** `com.votenow.admin.AdminService` (`backend/src/main/java/com/votenow/admin/AdminService.java`)
- **File Unit Test:** `backend/src/test/java/com/votenow/admin/AdminServiceTest.java`
- **Mã Jira Task:** `VN-45`
- **Nhánh Git:** `sprint-3-VN-45-wb-admin`
- **Ngày thực thi:** 2026-12-31 (Sprint 3)
- **Kết quả JaCoCo tổng lớp `AdminService`** (`mvn -Dtest=AdminServiceTest test jacoco:report`):
  - **Instruction Coverage:** `602/679` (**88.7%**)
  - **Line Coverage:** `114/125` (**91.2%**) *(đạt mục tiêu $\ge 80\%$)*
  - **Branch Coverage:** `55/76` (**72.4%**) *(đạt mục tiêu $\ge 70\%$)*
  - **Method Coverage:** `13/15` (**86.7%**)

---

## 1. Sơ đồ luồng điều khiển (CFG) & Tính độ phức tạp Cyclomatic `V(G)`

**Hàm cốt lõi phân tích:** `AdminService.updateUserStatus(AuthenticatedUser actor, UUID targetUserId, UpdateUserStatusRequest request)` (dòng 91–156 trong `AdminService.java`).

```mermaid
flowchart TD
    S(["Start: updateUserStatus"]) --> P1{"P1: request == null || request.status() == null?"}
    P1 -- Yes --> E1(["Throw 400 VALIDATION_ERROR"])
    P1 -- No --> P2{"P2: rawStatus == ACTIVE?"}
    P2 -- Yes --> SetActive["targetStatus = ACTIVE"] --> ValReason["Validate reason (10..500) & findById"]
    P2 -- No --> P3{"P3: rawStatus == SUSPENDED?"}
    P3 -- Yes --> SetSusp["targetStatus = SUSPENDED"] --> ValReason
    P3 -- No --> E1

    ValReason --> P4{"P4: target user found?"}
    P4 -- No --> E2(["Throw 404 USER_NOT_FOUND"])
    P4 -- Yes --> P5{"P5: target.status == targetStatus?"}
    P5 -- Yes --> NoOp(["Return changed=false (No-op)"])
    P5 -- No --> P6{"P6: targetStatus == SUSPENDED?"}

    P6 -- No --> Save["Save target & updatedAt"]
    P6 -- Yes --> P7{"P7: targetId == actor.userId?"}
    P7 -- Yes --> E3(["Throw 409 CANNOT_SUSPEND_SELF"])
    P7 -- No --> P8{"P8: role == ADMIN && status == ACTIVE?"}
    P8 -- Yes --> P9{"P9: activeAdmins <= 1?"}
    P9 -- Yes --> E4(["Throw 409 LAST_ADMIN_PROTECTED"])
    P9 -- No --> P10{"P10: has next ownedOrgId?"}
    P8 -- No --> P10
    P10 -- Yes --> P11{"P11: activeOwners <= 1?"}
    P11 -- Yes --> E5(["Throw 409 LAST_ORG_OWNER_PROTECTED"])
    P11 -- No --> P10
    P10 -- No --> Save

    Save --> P12{"P12: targetStatus == SUSPENDED?"}
    P12 -- Yes --> Revoke["Revoke all active sessions"] --> Audit["auditService.recordSuccess(...)"]
    P12 -- No --> Audit
    Audit --> End(["Return changed=true"])
```

### Tính độ phức tạp Cyclomatic `V(G)` (Chương 4)
- Số nút quyết định (Predicate nodes) trên sơ đồ CFG: `P = 12` (`P1` đến `P12`)
- Áp dụng công thức:
  - `V(G) = P + 1 = 12 + 1 = 13`
- **Ý nghĩa:** Cần tối thiểu **13 đường đi độc lập** để phủ 100% các nhánh điều kiện của `updateUserStatus` (ngoài ra `ValidationUtils.validateRequiredText` đã được kiểm thử chi tiết ở `VN-47`).

---

## 2. Bảng `UNIT TEST REPORT` (Phân loại `N / A / B`)

- **`[N]` Normal:** Luồng hợp lệ thông thường (`10` test = `50.0%`)
- **`[A]` Abnormal:** Dữ liệu `null`, sai định dạng, không tìm thấy user, vi phạm rule nghiệp vụ (`5` test = `25.0%`)
- **`[B]` Boundary:** Giá trị biên (`"   "`, `reason` 9 ký tự `< 10`, `activeAdmins == 1`, `activeOwners == 1`, filter trống) (`5` test = `25.0%`)

| Hàm (Method) | Tên hàm test trong `AdminServiceTest` | Phân loại | Kết quả |
|---|---|---:|---|
| `listUsers` | `listUsers_withKeyword_returnsMatchingUsers` | `[N]` | PASS |
| `listUsers` | `listUsers_withKeywordOnly_returnsMatchingUsers` | `[N]` | PASS |
| `listUsers` | `listUsers_nullQueryWithStatus_queriesByStatus` | `[N]` | PASS |
| `listUsers` | `listUsers_blankQueryAndNullStatus_returnsAllUsers` | `[B]` | PASS |
| `updateUserStatus` | `updateUserStatus_suspendActiveUser_updatesStatusRevokesSessionsAndRecordsAuditLog` | `[N]` | PASS |
| `updateUserStatus` | `updateUserStatus_reactivateSuspendedUser_updatesStatusAndRecordsAuditLog` | `[N]` | PASS |
| `updateUserStatus` | `updateUserStatus_suspendAdminWhenMultipleAdminsExist_succeeds` | `[N]` | PASS |
| `updateUserStatus` | `updateUserStatus_alreadyInTargetStatus_returnsNoOpWithoutAuditLog` | `[N]` | PASS |
| `updateUserStatus` | `updateUserStatus_nullRequest_throwsValidationError` | `[A]` | PASS |
| `updateUserStatus` | `updateUserStatus_invalidStatus_throwsValidationError` | `[A]` | PASS |
| `updateUserStatus` | `updateUserStatus_reasonTooShort_throwsValidationError` | `[B]` | PASS |
| `updateUserStatus` | `updateUserStatus_userNotFound_throwsNotFound` | `[A]` | PASS |
| `updateUserStatus` | `updateUserStatus_selfSuspension_throwsConflict` | `[A]` | PASS |
| `updateUserStatus` | `updateUserStatus_lastActiveAdmin_throwsConflict` | `[B]` | PASS |
| `updateUserStatus` | `updateUserStatus_lastOrgOwner_throwsConflict` | `[B]` | PASS |
| `listOrganizations` | `listOrganizations_validQuery_returnsSummaries` | `[N]` | PASS |
| `listCampaigns` | `listCampaigns_withStatusAndQuery_filtersAndPaginates` | `[N]` | PASS |
| `listAuditLogs` | `listAuditLogs_validFilters_returnsAuditLogs` | `[N]` | PASS |
| `listAuditLogs` | `listAuditLogs_fromAfterTo_throwsValidationError` | `[A]` | PASS |
| `listAuditLogs` | `listAuditLogs_blankFilters_returnsAllLogs` | `[B]` | PASS |

### Tổng hợp theo phương thức

| Phương thức | Passed | Failed | Untested | N | A | B | Total |
|---|---:|---:|---:|---:|---:|---:|---:|
| `listUsers` | 4 | 0 | 0 | 3 | 0 | 1 | 4 |
| `updateUserStatus` | 11 | 0 | 0 | 4 | 4 | 3 | 11 |
| `listOrganizations` | 1 | 0 | 0 | 1 | 0 | 0 | 1 |
| `listCampaigns` | 1 | 0 | 0 | 1 | 0 | 0 | 1 |
| `listAuditLogs` | 3 | 0 | 0 | 1 | 1 | 1 | 3 |
| **Tổng cộng (`AdminService`)** | **20** | **0** | **0** | **10** | **5** | **5** | **20** |
