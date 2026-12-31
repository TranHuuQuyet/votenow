# WHITE-BOX UNIT TEST REPORT — MODULE VOTING (VotingService)

**VN-42 · Sprint 3 — Round 3**

- **Lớp kiểm thử** `com.votenow.voting.VotingService` · [VotingService.java](../../backend/src/main/java/com/votenow/voting/VotingService.java)
- **File Unit Test** [VotingServiceTest.java](../../backend/src/test/java/com/votenow/voting/VotingServiceTest.java)
- **Mã Jira Task** `VN-42`
- **Người thực hiện** Gia Nguyên (TN) — dự kiến, chờ xác nhận
- **Ngày thực thi** 2026-12-30, lúc 20:46 (Asia/Ho_Chi_Minh)
- **Nhánh đối chiếu** `sprint-3-VN-42-wb-voting` tại `7391778`. File test nằm trong working tree tại thời điểm đối chiếu.
- **Công cụ** JUnit 5, Mockito, `Clock.fixed(...)`, Maven Surefire và JaCoCo.

**Kết quả 20/20 ca PASS.** Hàm `castVote()` đạt 100% Line và Branch Coverage. Toàn lớp `VotingService` đạt 86,5% Line Coverage và 100% Branch Coverage. Phần chưa được thực thi nằm ở `listMyVotes()` và lambda ánh xạ kết quả của hàm này.

## 1. Kết quả JaCoCo toàn lớp VotingService

| Chỉ số | Đã phủ / Tổng | Tỷ lệ | Đối chiếu mục tiêu |
|---|---:|---:|---|
| Instruction Coverage | 208/240 | 86,7% | — |
| Line Coverage | 45/52 | 86,5% | Đạt ngưỡng ≥ 80% |
| Branch Coverage | 26/26 | 100,0% | Đạt ngưỡng ≥ 70% |
| Method Coverage | 5/7 | 71,4% | — |

Mục tiêu theo [Test Plan, mục 4.4](../../docs/TEST-PLAN.md) và [Hướng dẫn White-box Sprint 3](../../docs/WHITEBOX-TESTING-GUIDE.md). Nếu áp dụng ngưỡng 90% Line và 85% Branch trong mẫu VN-47, `VotingService` còn thiếu 2 dòng để đạt mục tiêu Line Coverage.

## 2. Sơ đồ luồng điều khiển (CFG) và độ phức tạp Cyclomatic V(G)

**Hàm trọng tâm** `VotingService.castVote(AuthenticatedUser principal, CastVoteRequest request)`, dòng 55–118. Sơ đồ tách từng vế của `&&` và `||` theo thứ tự Java đánh giá. Các nút `P1`–`P18` tương ứng với các điểm quyết định trong bộ test `bp01`–`bp18`.

```mermaid
flowchart TD
    S([Bắt đầu]) --> P1
    P1{"P1 · request null?"}
    P1 -->|Có| E1
    P1 -->|Không| P2
    P2{"P2 · entryId null?"}
    P2 -->|Có| E1
    P2 -->|Không| P3
    P3{"P3 · Có userId?"}
    P3 -->|Có| P4
    P3 -->|Không| P5
    P4{"P4 · userId khác ID trong phiên?"}
    P4 -->|Có| E2
    P4 -->|Không| P5
    P5{"P5 · Vượt rate limit?"}
    P5 -->|Có| E3
    P5 -->|Không| P6
    P6{"P6 · Tìm thấy User?"}
    P6 -->|Có| P7
    P6 -->|Không| E4
    P7{"P7 · User ACTIVE?"}
    P7 -->|Có| P8
    P7 -->|Không| E5
    P8{"P8 · Email đã xác minh?"}
    P8 -->|Có| P9
    P8 -->|Không| E5
    P9{"P9 · Tìm thấy Entry?"}
    P9 -->|Có| P10
    P9 -->|Không| E6
    P10{"P10 · Có campaignId?"}
    P10 -->|Có| P11
    P10 -->|Không| P12
:    P11{"P11 · campaignId khác Campaign của Entry?"}
    P11 -->|Có| E7
    P11 -->|Không| P12
    P12{"P12 · Entry PUBLISHED?"}
    P12 -->|Có| P13
    P12 -->|Không| E8
    P13{"P13 · Tìm thấy Campaign?"}
    P13 -->|Có| T
    P13 -->|Không| E9
    T["Đọc nowUtc và tính effectiveStatus"] --> P14
    P14{"P14 · effectiveStatus ACTIVE?"}
    P14 -->|Có| P15
    P14 -->|Không| E10
    P15{"P15 · nowUtc trước startAt?"}
    P15 -->|Có| E10
    P15 -->|Không| P16
    P16{"P16 · nowUtc bằng hoặc sau endAt?"}
    P16 -->|Có| E10
    P16 -->|Không| P17
    P17{"P17 · Đã có Vote cho User và Entry?"}
    P17 -->|Có| E11
    P17 -->|Không| V
    V["Tạo Vote từ ID phiên, Entry và nowUtc"] --> P18
    P18{"P18 · saveAndFlush ném DataIntegrityViolationException?"}
    P18 -->|Có| E11
    P18 -->|Không| R
    R["Trả VoteResponse"] --> X([Kết thúc])
    E1["400 VALIDATION_ERROR"] --> X
    E2["403 IDENTITY_MISMATCH"] --> X
    E3["429 VOTE_RATE_LIMITED"] --> X
    E4["401 UNAUTHORIZED"] --> X
    E5["403 VOTER_NOT_ELIGIBLE"] --> X
    E6["404 ENTRY_NOT_FOUND"] --> X
    E7["400 CAMPAIGN_ENTRY_MISMATCH"] --> X
    E8["409 ENTRY_NOT_PUBLISHED"] --> X
    E9["404 CAMPAIGN_NOT_FOUND"] --> X
    E10["409 CAMPAIGN_NOT_OPEN"] --> X
    E11["409 VOTE_ALREADY_EXISTS"] --> X
```

### Tính độ phức tạp Cyclomatic

| Đại lượng | Giá trị | Cách đếm |
|---|---:|---|
| `P` — số nút quyết định | 18 | `P1` đến `P18` |
| `N` — số nút | 34 | 18 nút quyết định + 11 nút lỗi + 3 nút xử lý hoặc trả kết quả + 2 nút đầu và cuối |
| `E` — số cạnh | 51 | 36 cạnh từ các nút quyết định + 15 cạnh từ các nút còn lại |
| `V(G) = P + 1` | **19** | `18 + 1` |
| `V(G) = E − N + 2` | **19** | `51 − 34 + 2` |

**Kết luận** — CFG có 19 đường đi độc lập. Bộ test có 19 phương thức và 20 lượt thực thi vì `bp14` chạy với hai bộ dữ liệu.

JaCoCo ghi độ phức tạp của riêng `castVote()` là **14**. Chênh lệch 5 điểm đến từ cách đếm của CFG, gồm đường lỗi rate limit, ba lần `orElseThrow()` và ngoại lệ tại `saveAndFlush()`. JaCoCo ghi nhận 13 điều kiện rẽ nhánh trong bytecode của hàm, tương ứng 26 nhánh.

### Ánh xạ 19 đường đi độc lập sang Unit Test

Mỗi dòng nêu nhánh đặc trưng của đường đi. Các điều kiện trước đó đều cho phép luồng đi tiếp. `BP-14` có hai lượt chạy cùng đi qua nhánh `P14 = Không`.

| Đường đi | Loại | Nhánh quyết định hoặc dữ liệu kiểm thử | Hàm test trong VotingServiceTest | Kết quả |
|---|---|---|---|---|
| BP-00 | B | Đúng startAt, SCHEDULED chuyển thành ACTIVE | `bp00_atStart_savesVoteAndReturnsStoredValues` | PASS |
| BP-01 | A | P1 = Có, request null | `bp01_nullRequest_rejectsBeforeRateLimit` | PASS |
| BP-02 | A | P2 = Có, thiếu entryId | `bp02_missingEntryId_rejectsBeforeRateLimit` | PASS |
| BP-03 | N | P3 = Không, dùng userId từ phiên | `bp03_omittedUserId_savesVoteForSessionUser` | PASS |
| BP-04 | A | P4 = Có, giả mạo userId | `bp04_differentUserId_rejectsBeforeRateLimit` | PASS |
| BP-05 | A | P5 = Có, trả 429 và giữ Retry-After | `bp05_rateLimited_preservesRetryAfterAndSkipsUserLookup` | PASS |
| BP-06 | A | P6 = Không, thiếu User trong phiên | `bp06_missingSessionUser_rejectsBeforeEntryLookup` | PASS |
| BP-07 | A | P7 = Không, tài khoản SUSPENDED đã xác minh | `bp07_suspendedVerifiedUser_cannotVote` | PASS |
| BP-08 | A | P8 = Không, tài khoản ACTIVE chưa xác minh | `bp08_activeUserWithoutVerifiedEmail_cannotVote` | PASS |
| BP-09 | A | P9 = Không, Entry không tồn tại | `bp09_missingEntry_rejectsBeforeCampaignLookup` | PASS |
| BP-10 | N | P10 = Không, lấy Campaign từ Entry | `bp10_omittedCampaignId_usesCampaignFromEntry` | PASS |
| BP-11 | A | P11 = Có, sai campaignId | `bp11_mismatchedCampaign_rejectsBeforeCampaignLookup` | PASS |
| BP-12 | A | P12 = Không, Entry ở trạng thái DRAFT | `bp12_draftEntry_rejectsBeforeCampaignLookup` | PASS |
| BP-13 | A | P13 = Không, Campaign không tồn tại | `bp13_missingCampaignOfPublishedEntry_rejectsBeforeVoteLookup` | PASS |
| BP-14a | B | P14 = Không, đúng endAt, resolver thật trả ENDED | `bp14_campaignNotEffectivelyActive_rejectsBeforeVoteLookup` | PASS |
| BP-14b | A | P14 = Không, Campaign PAUSED trong cửa sổ bình chọn | `bp14_campaignNotEffectivelyActive_rejectsBeforeVoteLookup` | PASS |
| BP-15 | B | P15 = Có, nowUtc bằng startAt trừ 1 giây | `bp15_beforeStart_storedActiveCampaignStillRejectsVote` | PASS |
| BP-16 | B | P16 = Có, đúng endAt, giả lập resolver trả ACTIVE | `bp16_atEnd_timeGuardRejectsEvenIfResolverReportsActive` | PASS |
| BP-17 | A | P17 = Có, Vote đã tồn tại trước khi ghi | `bp17_existingVote_rejectsWithoutWriting` | PASS |
| BP-18 | A | P18 = Có, xung đột tại saveAndFlush() | `bp18_conflictDuringFlush_mapsToDuplicateAfterOneWriteAttempt` | PASS |

**Hai ca tại `endAt` kiểm tra hai điểm khác nhau.** BP-14a dùng resolver thật để xác minh hành vi nghiệp vụ. BP-16 giả lập resolver trả `ACTIVE` để Java đi tiếp đến phép so sánh thời gian cuối cùng ở P16. Cả hai đều kỳ vọng `409 CAMPAIGN_NOT_OPEN` và kiểm tra rằng service chưa truy vấn hoặc ghi Vote.

## 3. Bảng UNIT TEST REPORT tổng hợp VotingService

Phân loại theo từng lượt thực thi. Ca kiểm tra đúng mốc thời gian hoặc sát mốc được xếp vào nhóm B, kể cả khi kết quả mong đợi là từ chối.

- **N (Normal)** — 2 ca hợp lệ thông thường, chiếm **10,0%**.
- **A (Abnormal)** — 14 ca dữ liệu sai, trạng thái không hợp lệ hoặc ngoại lệ, chiếm **70,0%**.
- **B (Boundary)** — 4 ca kiểm tra biên thời gian, chiếm **20,0%**.

| Hàm | Passed | Failed | Untested | N | A | B | Total | Line Cov. | Branch Cov. |
|---|---:|---:|---|---:|---:|---:|---:|---:|---:|
| `castVote()` | 20 | 0 | 0 | 2 | 14 | 4 | 20 | 100,0% (36/36) | 100,0% (26/26) |
| `listMyVotes()` và lambda ánh xạ | 0 | 0 | Chưa có ca | 0 | 0 | 0 | 0 | 0,0% (0/7) | — |
| **Tổng lớp VotingService** | **20** | **0** | **0 ca bị bỏ qua** | **2** | **14** | **4** | **20** | **86,5% (45/52)** | **100,0% (26/26)** |

