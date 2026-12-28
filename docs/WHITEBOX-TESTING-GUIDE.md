# VoteNow White-Box Testing & Coverage Guide (Sprint 3)

Hướng dẫn chuẩn cho nhóm 7 thành viên: cách viết Unit Test (JUnit 5 + Mockito + `Clock.fixed`), vẽ sơ đồ CFG & tính Cyclomatic Complexity $V(G)$, đo Coverage cục bộ bằng JaCoCo, và kết nối SonarQube Cloud.

- **Mục tiêu Coverage (`docs/TEST-PLAN.md`):**
  - **Line Coverage:** ≥ 80% trên từng lớp được kiểm thử
  - **Branch Coverage:** ≥ 70% trên từng lớp được kiểm thử
- **File Unit Test mẫu:** `backend/src/test/java/com/votenow/campaign/CampaignLifecycleServiceTest.java`

---

## 1. Ví dụ Sơ đồ CFG (Mermaid) & Tính Cyclomatic Complexity $V(G)$

**Phương thức mẫu:** `CampaignLifecycleService.createCampaign(UUID orgId, CreateCampaignRequest request)` (`backend/src/main/java/com/votenow/campaign/CampaignLifecycleService.java`).

```mermaid
flowchart TD
    S(["Start: createCampaign"]) --> P1{"P1: request == null?"}
    P1 -- Yes --> E1(["Throw 400 VALIDATION_ERROR"])
    P1 -- No --> V["Validate title, slug, description,<br/>parse startAt & endAt"]
    V --> P2{"P2: !endAt.isAfter(startAt)?"}
    P2 -- Yes --> E2(["Throw 400 VALIDATION_ERROR (endAt)"])
    P2 -- No --> P3{"P3: slug exists in org?"}
    P3 -- Yes --> E3(["Throw 409 CAMPAIGN_SLUG_EXISTS"])
    P3 -- No --> B["Build Campaign (DRAFT, clock.instant())"]
    B --> P4{"P4: resultVisibility == null?"}
    P4 -- Yes --> R1["Set ResultVisibility.LIVE"]
    P4 -- No --> R2["Keep request.resultVisibility()"]
    R1 --> Save["save(campaign) & return toResponse(campaign)"]
    R2 --> Save
    Save --> End(["End"])
```

### Công thức tính Cyclomatic Complexity $V(G)$

- Số nút quyết định (Predicate nodes): $P = 4$ (`P1`, `P2`, `P3`, `P4`)
- Áp dụng công thức:

$$V(G) = P + 1 = 4 + 1 = 5$$

*(Kiểm chứng bằng cạnh và nút: $V(G) = E - N + 2 = 16 - 13 + 2 = 5$.)*

→ Cần tối thiểu **5 đường đi độc lập (independent paths)** để đạt **100% Line & Branch Coverage** cho `createCampaign`.

### Ánh xạ 5 đường đi vào 5 Unit Test mẫu (Phân loại N / A / B)

- **`[N]` Normal:** luồng hợp lệ thông thường
- **`[A]` Abnormal:** dữ liệu null, trùng lặp, sai trạng thái, ném ngoại lệ
- **`[B]` Boundary:** giá trị biên (ví dụ `endAt == startAt`)

| Đường đi | Phân loại | Nhánh quyết định | Tên hàm test trong `CampaignLifecycleServiceTest` |
|---|---|---|---|
| Path 1 | `[N]` | P1=No → P2=No → P3=No → P4=No | `createCampaign_validRequestWithExplicitVisibility_savesAndReturnsDraft` |
| Path 2 | `[N]` | P1=No → P2=No → P3=No → P4=Yes | `createCampaign_validRequestWithNullVisibility_defaultsToLive` |
| Path 3 | `[A]` | P1=Yes | `createCampaign_nullRequest_throwsBadRequest` |
| Path 4 | `[A]` | P1=No → P2=No → P3=Yes | `createCampaign_duplicateSlug_throwsConflict` |
| Path 5 | `[B]` | P1=No → P2=Yes (`endAt == startAt`) | `createCampaign_endAtEqualsStartAt_throwsValidationError` |

---

## 2. Hướng dẫn 5 bước chạy đo Coverage trên máy cá nhân (cho 6 thành viên)

1. **Kéo code mới nhất từ nhánh `sprint-3` và tách nhánh làm việc:**
   ```bash
   git checkout sprint-3 && git pull origin sprint-3
   git checkout -b sprint-3-VN-XX-unit-test-<module>
   ```
2. **Nhân bản file mẫu** `backend/src/test/java/com/votenow/campaign/CampaignLifecycleServiceTest.java` sang package của bạn (ví dụ `com.votenow.voting`, `com.votenow.auth`, ...) và viết các test `[N]` / `[A]` / `[B]` dùng `@ExtendWith(MockitoExtension.class)` + `Clock.fixed(...)`.
3. **Chạy Unit Test và sinh báo cáo JaCoCo:**
   ```bash
   cd backend
   mvn test jacoco:report
   ```
   *(Chỉ chạy 1 file test cụ thể khi đang debug: `mvn -Dtest=CampaignLifecycleServiceTest test jacoco:report`)*
4. **Mở báo cáo HTML bằng trình duyệt** tại:
   ```
   backend/target/site/jacoco/index.html
   ```
   - **Windows (PowerShell):** `start backend/target/site/jacoco/index.html`
   - **macOS:** `open backend/target/site/jacoco/index.html`
   - **Linux:** `xdg-open backend/target/site/jacoco/index.html`
5. **Kiểm tra chỉ số Coverage của lớp bạn phụ trách:**
   - Nhấn vào package → tên class → kiểm tra **Line Coverage ≥ 80%** và **Branch Coverage ≥ 70%** (xem dòng màu đỏ/vàng để bổ sung nhánh còn thiếu).

---

## 3. Checklist kết nối SonarQube Cloud (thực hiện 1 lần trên Web UI)

1. Truy cập https://sonarcloud.io → đăng nhập bằng tài khoản GitHub → **Analyze new project** → chọn repo `TranHuuQuyet/votenow`.
2. Vào **Administration → Analysis Method** → **TẮT (OFF) Automatic Analysis** và chọn **With GitHub Actions** *(bắt buộc tắt Automatic Analysis để SonarCloud đọc được file `jacoco.xml`)*.
3. Copy **Organization Key** và **Project Key** điền vào `sonar-project.properties` ở thư mục gốc repo.
4. Tạo token trong SonarCloud (**My Account → Security → Generate Tokens**), sau đó vào GitHub Repo → **Settings → Secrets and variables → Actions → New repository secret**:
   - Name: `SONAR_TOKEN`
   - Value: *(dán token vừa tạo)*
5. Push code và mở PR vào `sprint-3` *(nhớ thay `VN-XX` bằng mã Jira thật nếu muốn đồng bộ Jira Builds)* → kiểm tra GitHub Actions xanh + Dashboard SonarCloud hiện đủ **Bugs, Vulnerabilities, Code Smells, Cyclomatic Complexity, Coverage**.
