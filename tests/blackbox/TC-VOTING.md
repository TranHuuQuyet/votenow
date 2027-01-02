# TEST SUMMARY — MODULE VOTING & LEADERBOARD (VOTENOW)

- Module: Voting & Leaderboard
- Phạm vi SRS / BR: FR-VOTE-01 → FR-42VOTE-08, BR-01 → BR-10, BR-12 → BR-14
- Người phụ trách (Tester): Gia Nguyên (TN)
- Mã Jira Test Task: VN-42
- Link file Test Case & Ảnh minh chứng đầy đủ (Google Drive): https://docs.google.com/spreadsheets/d/1CopeE5aqfTYTmpEeacvAHUcAyvk97wu3/edit?usp=drive_web&ouid=105803905117228293631&rtpof=true

## 1. Tổng hợp kết quả theo từng Round (Regression)

| Round / Version | Ngày chạy             | Tổng TC | Đã chạy (Executed) | PASS | Retest PASS | FAIL | BLOCKED | Tỉ lệ Pass (%) | Danh sách Bug ID | Link Google Drive                                                                                                                                   |
| --------------- | --------------------- | ------: | -----------------: | ---: | ----------: | ---: | ------: | -------------: | ---------------- | --------------------------------------------------------------------------------------------------------------------------------------------------- |
| Round 2 (v1.1)  | 24/12/2026-25/12/2026 |      20 |              20/20 |   19 |           0 |    1 |       0 |            95% | `VN-39`          | [Xem file & ảnh](https://docs.google.com/spreadsheets/d/1CopeE5aqfTYTmpEeacvAHUcAyvk97wu3/edit?usp=drive_web&ouid=105803905117228293631&rtpof=true) |
| Round 3         | 31/12/2026            |      20 |              20/20 |   19 |           1 |    0 |       0 |           100% | Null             | [Xem file & ảnh](https://docs.google.com/spreadsheets/d/1CopeE5aqfTYTmpEeacvAHUcAyvk97wu3/edit?usp=drive_web&ouid=105803905117228293631&rtpof=true) |

## 2. Ghi chú & Lỗi nổi bật

- **Round 2 (v1.1)** — Đã thực thi 20/20 test case. Có 19 ca `PASS` và 1 ca `FAIL`, đạt tỉ lệ Pass 95%.
- `VN-39` (từ `TC-VOTE-020`) — Theo Expected Result của ca kiểm thử `FR-VOTE-07`, API Leaderboard phải từ chối trường sắp xếp không hợp lệ. Khi thêm `sort=__invalid_field__` vào request của Campaign `QA Voting 019`, API vẫn trả về hai Entry như request gốc, mỗi Entry có 1 phiếu và cùng hạng 1.
- Round 3 - Đã thực thi 20/20 testcase, 19 ca Pass và 1 ca Retest Pass đặt tỉ lệ Pass 100%
