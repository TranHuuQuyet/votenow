# WHITE-BOX UNIT TEST REPORT — MODULE COMMON (`ValidationUtils`)

- **Lớp kiểm thử:** `com.votenow.common.ValidationUtils` (`backend/src/main/java/com/votenow/common/ValidationUtils.java`)
- **File Unit Test:** `backend/src/test/java/com/votenow/common/ValidationUtilsTest.java`
- **Mã Jira Task:** `VN-47`
- **Người thực hiện:** Trần Hữu Quyết (`TQ`)
- **Ngày thực thi:** 2026-12-29 (Sprint 3 — Round 3)
- **Kết quả JaCoCo tổng lớp `ValidationUtils`:**
  - **Instruction Coverage:** `296/296` (**100.0%**)
  - **Line Coverage:** `72/72` (**100.0%**) *(vượt mục tiêu ≥ 90%)*
  - **Branch Coverage:** `71/72` (**98.6%**) *(vượt mục tiêu ≥ 85%)*
  - **Method Coverage:** `12/12` (**100.0%**)

---

## 1. Sơ đồ luồng điều khiển (CFG) & Tính độ phức tạp Cyclomatic `V(G)`

**Hàm trọng tâm minh họa:** `ValidationUtils.validateRequiredText(String field, String raw, int minLen, int maxLen)` (dòng 48–60).

```mermaid
flowchart TD
    S(["Start: validateRequiredText"]) --> P1{"P1: raw == null?"}
    P1 -- Yes --> E1["Throw 400 (is required)"] --> Z(["End"])
    P1 -- No --> T["trimmed = raw.trim()"] --> P2{"P2: trimmed.length() < minLen?"}
    P2 -- Yes --> E2["Throw 400 (length out of range)"] --> Z
    P2 -- No --> P3{"P3: trimmed.length() > maxLen?"}
    P3 -- Yes --> E2
    P3 -- No --> P4{"P4: containsControlChars(trimmed)?"}
    P4 -- Yes --> E3["Throw 400 (control characters)"] --> Z
    P4 -- No --> R["return trimmed"] --> Z
```

### Tính độ phức tạp Cyclomatic `V(G)` (Chương 4)
- Số nút quyết định (Predicate nodes): `P = 4` (`P1`, `P2`, `P3`, `P4`)
- Áp dụng 2 công thức:
  - `V(G) = P + 1 = 4 + 1 = 5`
  - `V(G) = E - N + 2 = 14 - 11 + 2 = 5` *(11 nút, 14 cạnh)*
- **Kết luận:** Cần tối thiểu **5 đường đi độc lập** để đạt **100% Line & Branch Coverage** cho `validateRequiredText`.

### Ánh xạ 5 đường đi độc lập sang 5 Unit Test (`N / A / B`)

| Đường đi | Loại | Nhánh quyết định | Hàm test trong `ValidationUtilsTest` | Kết quả |
|---|---|---|---|---|
| Path 1 | `[A]` | `P1 = Yes` (`raw == null`) | `validateRequiredText_nullInput_throwsError` | PASS |
| Path 2 | `[B]` | `P1 = No → P2 = Yes` (`len = minLen - 1`) | `validateRequiredText_shorterThanMinLen_throwsError` | PASS |
| Path 3 | `[B]` | `P1 = No → P2 = No → P3 = Yes` (`len = maxLen + 1`) | `validateRequiredText_longerThanMaxLen_throwsError` | PASS |
| Path 4 | `[A]` | `P1..P3 = No → P4 = Yes` (chứa `\n`) | `validateRequiredText_containsControlChar_throwsError` | PASS |
| Path 5 | `[N]` | `P1..P4 = No` (chuỗi hợp lệ) | `validateRequiredText_validInput_returnsTrimmed` | PASS |

---

## 2. Bảng `UNIT TEST REPORT` tổng hợp toàn bộ `ValidationUtils`

- **`N` (Normal):** Luồng hợp lệ thông thường (`14` test = `31.1%`)
- **`A` (Abnormal):** Dữ liệu `null`, rỗng, sai định dạng, ném ngoại lệ (`14` test = `31.1%`)
- **`B` (Boundary):** Giá trị biên `min-1`, `min`, `max`, `max+1` (`17` test = `37.8%`)

| Hàm (Method) | Passed | Failed | Untested | N | A | B | Total | Line Cov (%) | Branch Cov (%) |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| `validateRequiredText` (+ `containsControlChars`) | 5 | 0 | 0 | 1 | 2 | 2 | 5 | 100.0% (13/13) | 100.0% (12/12) |
| `normalizeAndValidateEmail` | 5 | 0 | 0 | 1 | 3 | 1 | 5 | 100.0% (6/6) | 100.0% (8/8) |
| `validatePassword` | 5 | 0 | 0 | 0 | 1 | 4 | 5 | 100.0% (3/3) | 100.0% (6/6) |
| `validateOptionalText` | 4 | 0 | 0 | 3 | 0 | 1 | 4 | 100.0% (8/8) | 100.0% (6/6) |
| `validateSlug` | 5 | 0 | 0 | 1 | 3 | 1 | 5 | 100.0% (6/6) | 100.0% (8/8) |
| `validateOptionalHttpsUrl` | 6 | 0 | 0 | 2 | 3 | 1 | 6 | 100.0% (12/12) | 91.7% (11/12) |
| `parseRequiredUtcTimestamp` | 3 | 0 | 0 | 1 | 2 | 0 | 3 | 100.0% (5/5) | 100.0% (4/4) |
| `validatePagination` | 5 | 0 | 0 | 1 | 0 | 4 | 5 | 100.0% (5/5) | 100.0% (6/6) |
| `validateSearchQuery` | 4 | 0 | 0 | 3 | 0 | 1 | 4 | 100.0% (8/8) | 100.0% (6/6) |
| `deriveDisplayNameFromEmail` | 3 | 0 | 0 | 1 | 0 | 2 | 3 | 100.0% (4/4) | 100.0% (4/4) |
| **Tổng cộng (`ValidationUtils`)** | **45** | **0** | **0** | **14** | **14** | **17** | **45** | **100.0% (72/72)** | **98.6% (71/72)** |

> *Ghi chú nhánh duy nhất chưa phủ (`1/72` trong `validateOptionalHttpsUrl`): điều kiện `uri.getHost().isBlank()` không thể đạt đồng thời khi `URI.create(...)` trả về `host != null` trên chuẩn RFC 2396 của Java `URI`.*
