# White-box Unit Test & Coverage Report — CampaignLifecycleService (VN-41)

Tài liệu này áp dụng: `docs/TEST-PLAN.md`
Phạm vi kiểm thử trọng tâm là `publish` (FR-CAM-06) và `resume` (FR-CAM-07, BR-14) trong phương thức `CampaignLifecycleService.executeLifecycleCommand(...)`.

Trong mã nguồn hiện tại, `publish` và `resume` là các nhánh `case` trong `executeLifecycleCommand`, không phải các phương thức Java riêng. CFG và V(G) dưới đây được tính cho từng vùng điều khiển của nhánh lệnh đã chọn; không đại diện cho độ phức tạp toàn bộ phương thức.

**VN-41**
- [Link ảnh minh chứng](https://docs.google.com/spreadsheets/d/1Jez_PDOaEN5_YPCpVyQDa1Q4QPeGpKfx/edit?gid=1783431915#gid=1783431915)
- [Link Jira](https://huuquyet120406.atlassian.net/jira/software/projects/VN/boards/1?sprintStarted=true&filter=&groupBy=none&sprint=&selectedIssue=VN-41&issueViewVariant=modern)

## 1. Mục tiêu, phạm vi và tiêu chí

| Thành phần | Nội dung |
|---|---|
| Mục tiêu | Kiểm tra đường đi điều khiển, điều kiện nghiệp vụ, ngoại lệ và thay đổi trạng thái của Campaign. |
| Phạm vi mã nguồn | `backend/src/main/java/com/votenow/campaign/CampaignLifecycleService.java`; nhánh `publish` và `resume` của `executeLifecycleCommand(...)`. |
| Phạm vi yêu cầu | FR-CAM-06, FR-CAM-07 và BR-14. |
| Công cụ | Java 21, JUnit 5, Mockito, Maven, JaCoCo. |
| Test class | `backend/src/test/java/com/votenow/campaign/CampaignLifecycleServiceTest.java`. |
| Đồng hồ | `Clock.fixed(FIXED_NOW, ZoneOffset.UTC)` để kiểm tra thời điểm xác định và biên bằng nhau. |
| Ngưỡng dự án | Line Coverage ≥ 80%; Branch Coverage ≥ 70% theo `docs/TEST-PLAN.md` và guide. Nếu tiêu chí Jira VN-41 yêu cầu Branch Coverage ≥ 80%, dùng 80% làm ngưỡng nghiệm thu của task. |

JaCoCo đã chạy thành công: 29/29 test pass. Báo cáo thực tế cho `executeLifecycleCommand` là Line 100% và Branch 100%; coverage toàn class là Line 65.06% và Branch 67.57%. Số liệu lấy từ `backend/target/site/jacoco/jacoco.xml`, không suy ra từ V(G) hoặc số lượng test.

chạy lệnh để kiểm tra:
```
mvn -f backend/pom.xml -Dtest=CampaignLifecycleServiceTest test jacoco:report
```
và 

```
start backend/target/site/jacoco/index.html
```

## 2. Yêu cầu nghiệp vụ được kiểm tra

### 2.1. Publish — FR-CAM-06

- Chỉ Campaign đang lưu ở `DRAFT` mới được công bố.
- Điều kiện thời gian: `now_UTC < endAt`; tại `endAt == now_UTC` công bố bị từ chối.
- Cần ít nhất một Entry `PUBLISHED`.
- Nếu `startAt > now_UTC`, trạng thái đích là `SCHEDULED`; nếu `startAt <= now_UTC < endAt`, trạng thái đích là `ACTIVE`.
- Khi thành công, lưu trạng thái và ghi audit `CAMPAIGN_PUBLISH`.
- Khi điều kiện không đạt, giữ nguyên trạng thái và không ghi audit thành công.

### 2.2. Resume — FR-CAM-07, BR-14

- Chỉ Campaign đang lưu ở `PAUSED` mới được tiếp tục.
- Nếu `now_UTC >= endAt`, không mở lại Campaign: lưu `ENDED`, ghi audit `CAMPAIGN_END` với trigger `resume_after_end`, sau đó ném `PersistedEndOnResumeException` (`CAMPAIGN_ENDED`). `noRollbackFor` giữ lại trạng thái `ENDED`.
- Nếu `now_UTC < endAt`, `startAt > now_UTC` dẫn tới `SCHEDULED`; `startAt <= now_UTC` dẫn tới `ACTIVE`.
- Khi resume hợp lệ trước `endAt`, lưu trạng thái và ghi audit `CAMPAIGN_RESUME`.

## 3. CFG và Cyclomatic Complexity

### 3.1. CFG đầy đủ của method được chọn: `executeLifecycleCommand(...)`

Đây là method Java chứa các lệnh `publish`, `pause`, `resume`, `end`, `archive`. CFG dưới đây tính toàn method, gồm validation đầu vào, kiểm tra reason, các nhánh của switch và đường exception. Các vùng `publish`/`resume` tiếp tục được phóng to ở các mục sau để ánh xạ chi tiết test nghiệp vụ.

```mermaid
flowchart TD
    S([Start]) --> I1{request == null?}
    I1 -- Có --> ER[Throw VALIDATION_ERROR: command]
    I1 -- Không --> I2{request.command == null?}
    I2 -- Có --> ER
    I2 -- Không --> I3{command trim rỗng?}
    I3 -- Có --> ER
    I3 -- Không --> R1{reason != null?}
    R1 -- Không --> L[requireOrgCampaign]
    R1 -- Có --> R2{reason trim không rỗng?}
    R2 -- Không --> L
    R2 -- Có --> RV[Validate reason]
    RV --> L
    L --> T[Read nowUtc and effectiveBefore]
    T --> SW{switch cmd}

    SW -- publish --> P1{stored status != DRAFT?}
    P1 -- Có --> EP1[Throw INVALID_TRANSITION]
    P1 -- Không --> P2{endAt <= nowUtc?}
    P2 -- Có --> EP2[Throw CAMPAIGN_END_IN_PAST]
    P2 -- Không --> P3{publishedCount < 1?}
    P3 -- Có --> EP3[Throw NO_PUBLISHED_ENTRIES]
    P3 -- Không --> P4{startAt > nowUtc?}
    P4 -- Có --> PS[Target SCHEDULED; audit CAMPAIGN_PUBLISH]
    P4 -- Không --> PA[Target ACTIVE; audit CAMPAIGN_PUBLISH]
    PS --> SAVE[Set status and updatedAt; saveAndFlush; record success]
    PA --> SAVE

    SW -- pause --> Q1{effectiveBefore != SCHEDULED?}
    Q1 -- Không --> QSET[Target PAUSED; audit CAMPAIGN_PAUSE]
    Q1 -- Có --> Q2{effectiveBefore != ACTIVE?}
    Q2 -- Không --> QSET
    Q2 -- Có --> EQ[Throw INVALID_TRANSITION]
    QSET --> SAVE

    SW -- resume --> R0{stored status != PAUSED?}
    R0 -- Có --> ERS[Throw INVALID_TRANSITION]
    R0 -- Không --> R3{nowUtc >= endAt?}
    R3 -- Có --> REND[Set ENDED; update time; saveAndFlush]
    REND --> RAUD[Audit CAMPAIGN_END: resume_after_end]
    RAUD --> RTHROW[Throw PersistedEndOnResumeException]
    R3 -- Không --> R4{startAt > nowUtc?}
    R4 -- Có --> RS[Target SCHEDULED; audit CAMPAIGN_RESUME]
    R4 -- Không --> RA[Target ACTIVE; audit CAMPAIGN_RESUME]
    RS --> SAVE
    RA --> SAVE

    SW -- end --> E1{effectiveBefore != SCHEDULED?}
    E1 -- Không --> ESET[Target ENDED; audit CAMPAIGN_END]
    E1 -- Có --> E2{effectiveBefore != ACTIVE?}
    E2 -- Không --> ESET
    E2 -- Có --> E3{effectiveBefore != PAUSED?}
    E3 -- Không --> ESET
    E3 -- Có --> EE[Throw INVALID_TRANSITION]
    ESET --> SAVE

    SW -- archive --> A1{effectiveBefore != ENDED?}
    A1 -- Có --> EA[Throw INVALID_TRANSITION]
    A1 -- Không --> ASET[Target ARCHIVED; audit CAMPAIGN_ARCHIVE]
    ASET --> SAVE

    SW -- default --> ED[Throw VALIDATION_ERROR: unsupported command]
    SAVE --> X([Exit])
    ER --> X
    EP1 --> X
    EP2 --> X
    EP3 --> X
    EQ --> X
    ERS --> X
    RTHROW --> X
    EE --> X
    EA --> X
    ED --> X
```

#### Tính Cyclomatic Complexity

- Các điều kiện nhị phân trong CFG: **P = 18**.
- `switch cmd` có 6 lối ra (`publish`, `pause`, `resume`, `end`, `archive`, `default`), đóng góp **6 − 1 = 5** vào độ phức tạp.
- Tổng predicate contribution: **P = 18 + 5 = 23**.
- `V(G) = P + 1 = 23 + 1 = 24`.
- Đếm trên CFG với một Exit chung: **N = 44**, **E = 66**. Do đó `V(G) = E − N + 2 = 66 − 44 + 2 = 24`.

Vì vậy cần ít nhất **24 đường đi độc lập** trong basis set. Test class có 29 case; JaCoCo xác nhận method có 56/56 line và 42/42 branch được phủ.

### 3.2. CFG của vùng publish

```mermaid
flowchart TD
    S([Entry: case publish]) --> P1{Stored status là DRAFT?}
    P1 -- Không --> X1[Throw INVALID_TRANSITION]
    P1 -- Có --> P2{endAt > nowUtc?}
    P2 -- Không --> X2[Throw CAMPAIGN_END_IN_PAST]
    P2 -- Có --> P3{publishedCount >= 1?}
    P3 -- Không --> X3[Throw NO_PUBLISHED_ENTRIES]
    P3 -- Có --> P4{startAt > nowUtc?}
    P4 -- Có --> SCH[Target SCHEDULED]
    P4 -- Không --> ACT[Target ACTIVE]
    SCH --> SAVE[Common saveAndFlush + audit CAMPAIGN_PUBLISH]
    ACT --> SAVE
    X1 --> END([Exit])
    X2 --> END
    X3 --> END
    SAVE --> END
```

Predicate nodes: `P = 4` (`P1`–`P4`).

`V(G) = P + 1 = 4 + 1 = 5`.

Kiểm tra bằng cạnh và nút, tính cả một Exit chung: `N = 12`, `E = 15`, do đó `V(G) = E - N + 2 = 15 - 12 + 2 = 5`. Cần ít nhất 5 đường đi độc lập để phủ các kết quả của bốn điều kiện trong vùng publish.

### 3.3. CFG của vùng resume

```mermaid
flowchart TD
    S([Entry: case resume]) --> P1{Stored status là PAUSED?}
    P1 -- Không --> X1[Throw INVALID_TRANSITION]
    P1 -- Có --> P2{nowUtc >= endAt?}
    P2 -- Có --> SETEND[Set status ENDED và updatedAt]
    SETEND --> FLUSH[saveAndFlush]
    FLUSH --> AUDEND[Audit CAMPAIGN_END: resume_after_end]
    AUDEND --> XP[Throw PersistedEndOnResumeException]
    P2 -- Không --> P3{startAt > nowUtc?}
    P3 -- Có --> SCH[Target SCHEDULED]
    P3 -- Không --> ACT[Target ACTIVE]
    SCH --> SAVE[Common saveAndFlush + audit CAMPAIGN_RESUME]
    ACT --> SAVE
    X1 --> END([Exit])
    XP --> END
    SAVE --> END
```

Predicate nodes: `P = 3` (`P1`–`P3`).

`V(G) = P + 1 = 3 + 1 = 4`.

Kiểm tra bằng cạnh và nút, tính cả một Exit chung: `N = 13`, `E = 15`, do đó `V(G) = E - N + 2 = 15 - 13 + 2 = 4`. Cần ít nhất 4 đường đi độc lập. Có 5 test resume trong bảng dưới vì `now == endAt` được kiểm tra riêng với `now > endAt` để xác nhận biên BR-14; hai trường hợp này cùng đi qua nhánh `nowUtc >= endAt`.

## 4. Ánh xạ đường đi sang Unit Test

Các tên test dưới đây là tên trong `CampaignLifecycleServiceTest`. Phân loại: `[N]` Normal, `[A]` Abnormal, `[B]` Boundary.

| ID | Nhánh/path | Loại | Điều kiện / kết quả cần xác nhận | Test method |
|---|---|---|---|---|
| WB-CAM-PUB-01 | Publish P1=No | [A] | Stored status khác `DRAFT`; `INVALID_TRANSITION`; không save/audit | `publish_nonDraftCampaign_throwsInvalidTransition` |
| WB-CAM-PUB-02 | Publish P1=Yes, P2=No | [B] | `endAt == now`; `CAMPAIGN_END_IN_PAST`; chưa gọi đếm Entry; không save/audit | `publish_endAtEqualsNow_throwsCampaignEndInPast` |
| WB-CAM-PUB-03 | Publish P1=Yes, P2=Yes, P3=No | [A] | Không có Entry published; `NO_PUBLISHED_ENTRIES`; không save/audit | `publish_withoutPublishedEntry_throwsNoPublishedEntries` |
| WB-CAM-PUB-04 | Publish P1=Yes, P2=Yes, P3=Yes, P4=Yes | [N] | Lịch bắt đầu tương lai; lưu `SCHEDULED`; audit publish | `publish_validCampaignBeforeStart_becomesScheduled` |
| WB-CAM-PUB-05 | Publish P1=Yes, P2=Yes, P3=Yes, P4=No | [N] | `startAt == now`; lưu `ACTIVE`; audit publish | `publish_validCampaignAtStart_becomesActive` |
| WB-CAM-RES-01 | Resume P1=No | [A] | Stored status khác `PAUSED`; `INVALID_TRANSITION`; không save/audit | `resume_nonPausedCampaign_throwsInvalidTransition` |
| WB-CAM-RES-02 | Resume P1=Yes, P2=Yes (`now > endAt`) | [A] | Lưu `ENDED`, ghi audit trigger `resume_after_end`, rồi ném `CAMPAIGN_ENDED` | `resume_afterEndAt_persistsEndedAndThrows` |
| WB-CAM-RES-03 | Resume P1=Yes, P2=Yes (`now == endAt`) | [B] | Biên bằng nhau cũng lưu `ENDED`, ghi audit và ném exception | `resume_atEndAt_persistsEndedAndThrows` |
| WB-CAM-RES-04 | Resume P1=Yes, P2=No, P3=Yes | [N] | Trước end, start còn ở tương lai; lưu `SCHEDULED`; audit resume | `resume_beforeStart_becomesScheduled` |
| WB-CAM-RES-05 | Resume P1=Yes, P2=No, P3=No | [N] | `startAt == now`; lưu `ACTIVE`; audit resume | `resume_atStart_becomesActive` |

Tổng trong phạm vi hai nhánh trọng tâm: **N = 4**, **A = 4**, **B = 2**, tổng **10 test case**. Các test `createCampaign` đã có sẵn trong cùng test class là phạm vi khác, không tính vào 10 case này.

### 4.3. Test bổ sung cho các nhánh còn lại trong cùng Java method

Vì JaCoCo tính coverage ở cấp `executeLifecycleCommand(...)` và không tách từng `case`, bộ test bổ sung các nhánh `pause`, `end`, `archive`, command không hỗ trợ và request null để nâng coverage của method được chọn.

| ID | Nhánh | Loại | Test method |
|---|---|---|---|
| WB-CAM-CMD-01 | Request null | [A] | `lifecycle_nullRequest_throwsValidationError` |
| WB-CAM-CMD-02 | Command null | [A] | `lifecycle_nullCommand_throwsValidationError` |
| WB-CAM-CMD-03 | Command blank | [B] | `lifecycle_blankCommand_throwsValidationError` |
| WB-CAM-CMD-04 | Command không hỗ trợ → default | [A] | `lifecycle_unsupportedCommand_throwsValidationError` |
| WB-CAM-PAU-01 | Effective SCHEDULED → PAUSED, reason hợp lệ | [N] | `pause_scheduledCampaign_becomesPaused` |
| WB-CAM-PAU-02 | Blank reason được bỏ qua | [B] | `pause_blankReason_isIgnored` |
| WB-CAM-PAU-03 | Effective ACTIVE → PAUSED | [N] | `pause_activeCampaign_becomesPaused` |
| WB-CAM-PAU-04 | Effective DRAFT → INVALID_TRANSITION | [A] | `pause_draftCampaign_throwsInvalidTransition` |
| WB-CAM-END-01 | Effective SCHEDULED → ENDED | [N] | `end_scheduledCampaign_becomesEnded` |
| WB-CAM-END-02 | Effective ACTIVE → ENDED | [N] | `end_activeCampaign_becomesEnded` |
| WB-CAM-END-03 | Effective PAUSED → ENDED | [N] | `end_pausedCampaign_becomesEnded` |
| WB-CAM-END-04 | Effective DRAFT → INVALID_TRANSITION | [A] | `end_draftCampaign_throwsInvalidTransition` |
| WB-CAM-ARC-01 | Effective ENDED → ARCHIVED | [N] | `archive_endedCampaign_becomesArchived` |
| WB-CAM-ARC-02 | Effective ACTIVE → INVALID_TRANSITION | [A] | `archive_activeCampaign_throwsInvalidTransition` |

Toàn test class hiện có **29 test case dự kiến**: **N = 12, A = 13, B = 4**. Trong đó 5 test `createCampaign` có sẵn; 10 test cho hai nhánh trọng tâm; và 14 test bổ sung cho validation/command cases trong cùng method.

## 5. Thiết lập và chạy test

Test dùng Mockito để cô lập repository/service dependency, và dùng `Clock.fixed(...)` để kết quả không phụ thuộc giờ chạy. Kiểm tra cả trạng thái, thời điểm cập nhật, exception/code, lệnh lưu và audit.

Chạy riêng test class từ thư mục `backend`:

```bash
mvn -Dtest=CampaignLifecycleServiceTest test
```

Sinh báo cáo JaCoCo (plugin được cấu hình trong `backend/pom.xml`):

```bash
mvn test jacoco:report
```

Mở báo cáo tại `backend/target/site/jacoco/index.html`, vào package `com.votenow.campaign`, rồi mở `CampaignLifecycleService` để xem Line và Branch coverage. XML nằm tại `backend/target/site/jacoco/jacoco.xml`.

## 6. UNIT TEST REPORT và coverage

### 6.1. Kết quả test

| Phạm vi | Số test thiết kế | Đã chạy | Pass | Fail | Trạng thái |
|---|---:|---:|---:|---:|---|
| Publish | 5 | 5 | 5 | 0 | PASS |
| Resume | 5 | 5 | 5 | 0 | PASS |
| Supporting lifecycle cases | 14 | 14 | 14 | 0 | PASS |
| Test class tổng (gồm 5 test createCampaign đã có) | 29 | 29 | 29 | 0 | PASS |

Lần chạy xác nhận mới nhất: `Tests run: 29, Failures: 0, Errors: 0, Skipped: 0`; Maven `BUILD SUCCESS`.

### 6.2. Coverage JaCoCo

| Class | Line Coverage | Branch Coverage | Ngưỡng Line | Ngưỡng Branch | Bằng chứng |
|---|---:|---:|---:|---:|---|
| `publish` region (source lines 193–206) | 100% (10/10 executable lines) | 100% (8/8 outcomes) | ≥ 80% | ≥ 70% theo guide / ≥ 80% nếu Jira VN-41 đặt ngưỡng này | Last successful `jacoco.xml` |
| `resume` region (source lines 214–235) | 100% (12/12 executable lines) | 100% (6/6 outcomes) | ≥ 80% | ≥ 70% theo guide / ≥ 80% nếu Jira VN-41 đặt ngưỡng này | Last successful `jacoco.xml` |
| `executeLifecycleCommand` method | 100% (56/56) | 100% (42/42) | ≥ 80% | ≥ 70% theo guide / ≥ 80% nếu Jira VN-41 đặt ngưỡng này | Latest JaCoCo method aggregate |
| `CampaignLifecycleService` class | 65.06% (108/166) | 67.57% (50/74) | ≥ 80% | ≥ 70% theo guide / ≥ 80% nếu Jira VN-41 đặt ngưỡng này | Latest JaCoCo class aggregate |

JaCoCo báo cáo theo phương thức Java, nên `publish`/`resume` không có dòng tổng riêng trong HTML. Tỷ lệ từng region được tính bằng cách cộng các line/branch counters của source lines nêu trong bảng. Phương thức `executeLifecycleCommand` đạt Line 100% và Branch 100%, vượt ngưỡng áp dụng cho method trọng tâm. Toàn class hiện đạt Line 65.06% và Branch 67.57%, thấp hơn ngưỡng 80%/70% của guide do các phương thức ngoài phạm vi VN-41 như `listOrgCampaigns`, `getCampaignDetail`, `updateDraftCampaign` và `getCampaignStats` chưa được kiểm thử đầy đủ. Kết quả nghiệm thu VN-41 cần được đối chiếu theo phạm vi method trọng tâm đã chọn, không ghi coverage toàn class là đạt.

Lệnh chạy từ repo root; lần gần nhất thành công là 29/29 test:

```powershell
mvn -f backend/pom.xml -Dtest=CampaignLifecycleServiceTest test jacoco:report
```

JaCoCo cũng báo `Unsupported class file major version 71` trong lần chạy lỗi trước đó; report hiện tại đã sinh thành công. Ảnh JaCoCo để đính kèm Jira vẫn cần chụp từ `backend/target/site/jacoco/index.html`.

Mở báo cáo JaCoCo trong PowerShell từ thư mục gốc repo:

```powershell
start backend/target/site/jacoco/index.html
```

