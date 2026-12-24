# HƯỚNG DẪN & MẪU NỘP TEST CASE — CT TEAM (VOTENOW / LET'SVOTE)

> **Quy trình 1 file duy nhất (Áp dụng thống nhất 7/7 thành viên từ Sprint 2):**
> 1. **Làm ĐÚNG 1 file Excel đầy đủ (Bảng TC + các tab ảnh minh chứng) trên Google Drive:**
>    - Copy mẫu `docs/templates/TEST-CASE-TEMPLATE.xlsx` ra máy, đặt tên theo module của mình, điền đầy đủ Test Case + kết quả chạy + nhúng các tab ảnh minh chứng (`E_TC-xxx`, gắn Hyperlink từ bảng chính).
>    - Upload lên đúng thư mục **`Round_X/`** trong Google Drive chung: **https://drive.google.com/drive/folders/1rhzXPIgbKoydqiFlbULA5HilbemFBfEQ**
> 2. **Trên GitHub (`tests/blackbox/TC-<MODULE>.md`) — KHÔNG push file `.xlsx` nặng lên Git:**
>    - Mỗi thành viên chỉ tạo/cập nhật **1 file tóm tắt `.md` ngắn (~15 dòng)** theo đúng mẫu ở Phần 1 bên dưới (gắn link Drive + bảng tổng kết từng Round).
>    - Commit file `.md` đó gắn mã `[VN-XX]` và mở **Pull Request vào `sprint-X`** để nối lịch sử Commit/PR về Jira.
> 3. **Trên Jira:**
>    - **Thẻ Test Task (`VN-XX`):** Comment 1 dòng tổng kết (`Executed / PASS / FAIL / Bug ID`) + dán **link file Google Drive** → kéo sang `In Review`.
>    - **Thẻ Bug (`VN-YY`):** Dán **trực tiếp 1–2 ảnh lỗi** ngay trên thẻ Bug + `Link work item` nối vào thẻ Test Task.

---

## PHẦN 1: MẪU FILE TÓM TẮT TRÊN GITHUB (COPY-PASTE VÀO `tests/blackbox/TC-<MODULE>.md`)

*(Mỗi lần sang Round mới, chỉ cần thêm 1 dòng mới vào Bảng kết quả bên dưới và cập nhật link Drive của Round đó)*

```markdown
# TEST SUMMARY — MODULE <TÊN MODULE> (VOTENOW)

- **Module:** `<Auth / Organization / Campaign / Voting / Public & Admin>`
- **Phạm vi SRS / BR:** `<vd: FR-AUTH-01..05, BR-03..04>`
- **Người phụ trách (Tester):** `<Họ tên>`
- **Mã Jira Test Task:** `VN-XX`
- **Link file Test Case & Ảnh minh chứng đầy đủ (Google Drive):** `<Dán link file Round_X/TC-<MODULE>.xlsx>`

## 1. Tổng hợp kết quả theo từng Round (Regression)

| Round / Version | Ngày chạy | Tổng TC | Đã chạy (Executed) | PASS | Retest PASS | FAIL | BLOCKED | Tỉ lệ Pass (%) | Danh sách Bug ID | Link Google Drive |
|---|---|---:|---:|---:|---:|---:|---:|---:|---|---|
| `Round 2 (v1.1)` | YYYY-MM-DD | 18 | 18/18 | 17 | 0 | 1 | 0 | 94.4% | `VN-33` | [Xem file & ảnh](<link-drive-round-2>) |
| `Round 3 (v1.2)` | YYYY-MM-DD | 0 | 0/0 | 0 | 0 | 0 | 0 | 0% | - | [Xem file & ảnh](<link-drive-round-3>) |

## 2. Ghi chú & Lỗi nổi bật (nếu có)
- `VN-33` (từ `TC-ORG-013`): `<Mô tả ngắn 1 dòng về lỗi phát hiện hoặc kết quả Retest>`
```

---

## PHẦN 2: QUY ƯỚC MÃ & KỸ THUẬT (DÙNG THỐNG NHẤT 7/7 THÀNH VIÊN)

- **Tên file chuẩn theo 5 module:**
  - Auth & Profile (`T`): `TC-AUTH.xlsx` (Drive) + `tests/blackbox/TC-AUTH.md` (GitHub) | Mã: `TC-AUTH-001`, ...
  - Organization & Members (`TT`): `TC-ORGANIZATION.xlsx` (Drive) + `tests/blackbox/TC-ORGANIZATION.md` (GitHub) | Mã: `TC-ORG-001`, ...
  - Campaign, Category & Entry (`CM`): `TC-CAMPAIGN.xlsx` (Drive) + `tests/blackbox/TC-CAMPAIGN.md` (GitHub) | Mã: `TC-CAM-001`, ...
  - Voting & Leaderboard (`TN`): `TC-VOTING.xlsx` (Drive) + `tests/blackbox/TC-VOTING.md` (GitHub) | Mã: `TC-VOTE-001`, ...
  - Public Discovery & Platform Admin (`CH`): `TC-ADMIN-PUBLIC.xlsx` (Drive) + `tests/blackbox/TC-ADMIN-PUBLIC.md` (GitHub) | Mã: `TC-ADMIN-001`, ...
- **Quy tắc thiết kế:** **1 Test Case = 1 Kịch bản = 1 Kết quả duy nhất** (`Not Run` | `PASS` | `FAIL` | `BLOCKED` | `Retest PASS`) — tuyệt đối không gộp nhiều bộ dữ liệu trái ngược vào chung 1 dòng.
- **Kỹ thuật thiết kế:** `EP` (Phân hoạch tương đương) | `BVA` (Giá trị biên) | `DT` (Bảng quyết định) | `ST` (Chuyển trạng thái) | `SEC` (Phân quyền/Bảo mật) | `CONC` (Đồng thời) | `COMP` (Tương thích/UI).
