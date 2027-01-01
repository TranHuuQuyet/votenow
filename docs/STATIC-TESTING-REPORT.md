# BÁO CÁO KIỂM THỬ TĨNH (STATIC TESTING REPORT) — VOTENOW

| Thông tin | Nội dung |
|---|---|
| **Dự án** | VoteNow (Online Voting Platform) |
| **Nhóm thực hiện** | CT TEAM (7 thành viên) |
| **Người tổng hợp** | Trần Hữu Quyết (`TQ` — Leader / QA Gate) |
| **Mã Jira Task** | `VN-46` (Sprint 3 — Round 3) |
| **Phiên bản đối chiếu** | Nhánh `sprint-3` (chuẩn bị đóng gói `v1.2-round3`) |
| **Ngày thực hiện** | 02/01/2027 |
| **Cơ sở lý thuyết** | Chương 3 — Kiểm thử Tĩnh (*FTR / Inspection* & *Automated Static Analysis*) |

---

## 1. Mục tiêu & Phạm vi Kiểm thử Tĩnh

Kiểm thử tĩnh (Static Testing) được thực hiện **không cần chạy chương trình** nhằm phát hiện sớm lỗi đặc tả, sai lệch quy trình, lỗ hổng bảo mật tiềm ẩn, mùi mã nguồn (Code Smells) và lỗi kiểu dữ liệu trước khi đóng gói phiên bản `v1.2-round3`.

Phạm vi bao gồm 02 nhóm hoạt động song song:
1. **Rà soát kỹ thuật chính thức (FTR — Formal Technical Review):** Kiểm tra chéo tài liệu `docs/SRS.md`, `docs/TEST-PLAN.md`, bộ Test Case Black-box (`tests/blackbox/TC-*.md`) và báo cáo White-box (`tests/whitebox/WB-*.md`).
2. **Phân tích mã tĩnh tự động (Automated Static Analysis):**
   - **SonarCloud (`TranHuuQuyet_votenow`):** Quét toàn bộ mã nguồn Java Backend & React/TypeScript Frontend tự động trên mọi Pull Request qua GitHub Actions (`SonarSource/sonarqube-scan-action@v5`).
   - **TypeScript Compiler (`npx tsc --noEmit`):** Kiểm tra tĩnh kiểu dữ liệu trên toàn bộ mã nguồn Frontend (`frontend/`).
   - **GitGuardian Security Checks:** Quét tự động rò rỉ khóa bí mật (API keys, tokens, credentials) trên mọi commit và PR.

---

## 2. Kết quả FTR Checklist (Rà soát Tài liệu & Test Cases)

### 2.1. Biên bản rà soát `docs/SRS.md` & `docs/TEST-PLAN.md`

| STT | Hạng mục kiểm tra (FTR Checklist) | Đối tượng | Kết quả | Phát hiện & Hành động khắc phục |
|---:|---|---|---|---|
| 1 | Tính đầy đủ & nhất quán giữa `SRS.md` và mã nguồn thực tế | `docs/SRS.md` | **Đạt** | Đã chốt `28 FR`, `14 BR`, `4 nhóm NFR`; phân định rõ mục `1.2.1 In Scope` và `1.2.2 Out of Scope`. |
| 2 | Kiểm soát phát sinh phạm vi (Anti-Scope Creep) | Jira Backlog vs SRS | **Đã xử lý** | Phát hiện 02 yêu cầu ngoài phạm vi MVP: `VN-22` (media trong campaign) và `VN-36` (Quên/Đặt lại mật khẩu) → đã chuyển về `Backlog` thay vì giữ làm lỗi chặn Sprint 3. |
| 3 | Phân tách đúng 4 mức kiểm thử V-Model trong Test Plan | `docs/TEST-PLAN.md` | **Đã sửa** | Phiên bản cũ gộp nhầm kỹ thuật kiểm thử vào mức kiểm thử; đã chuẩn hóa lại chuẩn IEEE 829: tách rõ 4 mức (*Unit / Integration / System / Acceptance*), bổ sung Kiểm thử Tĩnh (Ch.3), bảng `Severity / Frequency / Priority` (Ch.5), `Suspension/Resumption Criteria`, `Risks` và `SCI Baseline` (Ch.6). |
| 4 | Tính khả kiểm (Testability) & Truy vết yêu cầu (RTM) | `tests/blackbox/TC-*.md` | **Đạt** | 102/102 Test Case Black-box trên 5 module đều ánh xạ trực tiếp tới mã `FR-*` / `BR-*` trong `docs/SRS.md`. |
| 5 | Chuẩn hóa báo cáo White-box (CFG, `V(G)`, `N/A/B`, JaCoCo) | `tests/whitebox/*.md` | **Đạt (1 lưu ý)** | 6/6 module đều có CFG Mermaid, công thức `V(G)` và số liệu JaCoCo thực tế. Lưu ý: `VN-41` đặt tên file là `WHITEBOX-TESTING-CAMPAIGN-SERVICE.md` (hơi khác chuẩn `WB-CAMPAIGN.md`), đã ghi nhận rút kinh nghiệm. |

### 2.2. Rà soát quy trình Git / Jira trong Sprint 3 (Static Process Audit)

| Hạng mục | Thực trạng ghi nhận | Hành động xử lý |
|---|---|---|
| Quy ước nhánh & PR target | 02 PR (`#36`, `#38`) mở nhầm nhánh đích `main` thay vì `sprint-3`. | Đã đóng (`CLOSED`) ngay và mở lại đúng nhánh đích `sprint-3` (`#37`, `#39`). |
| Tiêu đề PR & Commit gắn Jira ID | PR `#41` (`VN-42`) thiếu tiền tố `[VN-42]` trên tiêu đề PR; 8/9 PR còn lại đúng chuẩn. | Nhắc nhở trong Weekly Review Sprint 3. |
| Đồng bộ Comment & Ảnh trên Jira | `VN-40`, `VN-42`, `VN-45` còn thiếu comment tóm tắt trên Jira dù đã merge PR (riêng `VN-42` thiếu ảnh đính kèm trên Jira). | Yêu cầu các thành viên bổ sung đầy đủ trước khi Complete Sprint 3. |

---

## 3. Kết quả Phân tích Mã Tĩnh Tự Động (Automated Static Analysis)

### 3.1. SonarCloud (`TranHuuQuyet_votenow`)

- **Dashboard:** `https://sonarcloud.io/project/overview?id=TranHuuQuyet_votenow`
- **Cấu hình:** `sonar-project.properties` (quét song song `backend/src/main/java` + `frontend/src`, nạp báo cáo phủ `backend/target/site/jacoco/jacoco.xml`, tắt Automatic Analysis để chạy qua CI).
- **Tổng số dòng mã nguồn được phân tích (`ncloc`):** `3,527` dòng.

| Chỉ số SonarCloud | Kết quả thực tế | Xếp hạng / Ngưỡng | Trạng thái |
|---|---:|---|---|
| **Bugs** | **`0`** | Reliability Rating: **`A`** (`1.0`) | **PASS** |
| **Vulnerabilities** | **`1`** | Security Rating: **`C`** (`3.0`) | **Cần khắc phục (Sprint 4)** |
| **Code Smells** | **`1`** | Maintainability Rating: **`A`** (`1.0`) | **Theo dõi / Tối ưu** |
| **Security Hotspots** | **`0`** | `0` cần rà soát | **PASS** |
| **Duplicated Lines Density** | **`0.0%`** | `< 3.0%` | **PASS** |

#### Chi tiết 02 phát hiện (Open Issues) từ SonarCloud:

| STT | Mức độ | Loại | Vị trí tệp | Mô tả phát hiện của SonarCloud | Hướng xử lý đề xuất |
|---:|---|---|---|---|---|
| 1 | `MAJOR` | **Vulnerability** | `.github/workflows/ci.yml` (dòng 121) | `Omitting "--ignore-scripts" allows lifecycle scripts to run during package installation.` (lệnh `npm ci` trong job `build-frontend`). | Đánh giá bổ sung `--ignore-scripts` nếu không cần lifecycle scripts hoặc xác nhận an toàn lockfile trong Sprint 4 để nâng Security Rating từ `C` → `A`. |
| 2 | `MAJOR` | **Code Smell** | `frontend/src/api/client.ts` (dòng 3) | `Simplify this regular expression to reduce its runtime, as it has super-linear performance.` (nguy cơ ReDoS trên biểu thức chính quy chuẩn hóa URL). | Tối ưu biểu thức chính quy (loại bỏ backtracking dư thừa) trong Sprint 4. |

### 3.2. Kiểm tra kiểu tĩnh TypeScript (`tsc --noEmit`) & Quét bí mật (GitGuardian)

| Công cụ | Lệnh / Cơ chế chạy | Kết quả thực tế | Trạng thái |
|---|---|---|---|
| **TypeScript Compiler** | `cd frontend && npx tsc --noEmit` | `0` lỗi biên dịch / kiểu dữ liệu | **PASS** |
| **GitGuardian Security Checks** | Tự động trên toàn bộ PR (`#31`–`#41`) | `0` khóa bí mật / mật khẩu bị rò rỉ | **PASS** |
| **GitHub Actions CI (`build-frontend` + `build-backend`)** | Tự động trên `pull_request` & `push` | 9/9 PR hợp lệ của Sprint 3 đều xanh 100% | **PASS** |

---

## 4. Kết luận & Kiến nghị

- Hệ thống VoteNow đạt chất lượng mã tĩnh rất tốt ở vòng Sprint 3: **`0` Bugs**, **`0` Security Hotspots**, **`0.0%` mã trùng lặp**, **`0` lỗi TypeScript**, **`0` rò rỉ secret**.
- Toàn bộ **02 phát hiện từ SonarCloud** (`ci.yml:121` và `client.ts:3`) đều đã được định vị chính xác đến từng dòng code và đưa vào danh mục cải tiến đầu Sprint 4 nhằm nâng toàn bộ 3 chỉ số Rating trên SonarCloud lên **`A / A / A`**.
