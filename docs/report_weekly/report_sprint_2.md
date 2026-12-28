BÁO CÁO TỔNG KẾT SPRINT 2 (WEEKLY REPORT)
Nhóm: CT TEAM | Dự án: VoteNow
Thời gian: 19/12/2026 - 25/12/2026
MEETING: 26/12/2026
Phiên bản đóng gói: v1.1-round2 (nhánh sprint-2 -> main)
Người tổng hợp: Trần Hữu Quyết (Leader)

------------------------------------------------------------
1. TỔNG QUAN KẾT QUẢ SPRINT 2
------------------------------------------------------------
Trong tuần 2 (giai đoạn chuẩn hóa hạ tầng CI/CD, chốt SRS v2 & chạy kiểm thử Black-box đợt 1), nhóm đã hoàn thành các mục tiêu trọng tâm sau:
- Hạ tầng CI/CD & Quy trình QA:
  + Hoàn thành thiết lập GitHub Actions CI tự động build song song React Frontend (Node 22, npm ci, npm run build) và Java Backend (Java 21, mvn test-compile) trên nhánh sprint-2 và main (VN-24); pipeline đã chạy xanh 100% trên PR kiểm thử mới nhất (PR #23).
  + Chuẩn hóa quy trình quản lý Test Case & Minh chứng (Evidence): mỗi module quản lý tập trung bằng 1 file Excel (bảng Test Case + các sheet ảnh minh chứng) trên Google Drive theo thư mục Round_X, và commit file tóm tắt Markdown gọn nhẹ (tests/blackbox/TC-<MODULE>.md) lên GitHub; thẻ Bug trên Jira đính kèm trực tiếp ảnh chụp lỗi.
  + Điều chỉnh phạm vi Sprint hợp lý: dời VN-22 (thêm tính năng media) về Backlog để ưu tiên chất lượng kiểm thử và tránh dồn lỗi sang Sprint 3.
- Tài liệu yêu cầu & Kế hoạch kiểm thử:
  + Hoàn thành rà soát, cập nhật docs/SRS.md (Final v2, 28 chức năng FR + 14 BR + 4 nhóm NFR) khớp với mã nguồn thực tế và ban hành docs/TEST-PLAN.md (VN-26, PR #14 đã merge).
- Kiểm thử Black-box Đợt 1 (Round 2 — đủ 5/5 module đã merge vào sprint-2):
  + Tổng số Test Case đã thiết kế: 102 TC (trên cả 5 module).
  + Kết quả thực thi: 84/102 đã chạy có kết luận (81 PASS | 3 FAIL | 18 BLOCKED). Tỉ lệ Pass đạt 79.4% trên tổng số TC (96.4% trên số TC đã chạy có kết luận).
  + Phát hiện và ghi nhận 06 thẻ Bug thật trên Jira (VN-33, VN-34, VN-35, VN-36, VN-37, VN-39), trong đó nổi bật là lỗi HTTP 500 tại trang Admin Audit Logs (VN-33) và lỗi không hiển thị danh sách Users khi ô tìm kiếm trống (VN-37) gây chặn (BLOCKED) 12 ca kiểm thử của module Admin.

------------------------------------------------------------
2. TỔNG HỢP KẾT QUẢ KIỂM THỬ BLACK-BOX ROUND 2 (5/5 MODULE)
------------------------------------------------------------
- VN-29 | Auth & Profile (Nguyễn Phú Thuận - T)          : 19 TC | 19/19 Executed | 19 PASS | 0 FAIL |  0 BLOCKED | 100.0% | Bug: VN-36 (Low)   | PR #18, #21 (Merged)
- VN-30 | Organization & Members (Trần Gia Thuận - TT)   : 18 TC | 18/18 Executed | 17 PASS | 1 FAIL |  0 BLOCKED |  94.4% | Bug: VN-33, VN-35  | PR #15 (Merged)
- VN-28 | Voting & Leaderboard (Trần Gia Nguyên - TN)    : 20 TC | 20/20 Executed | 19 PASS | 1 FAIL |  0 BLOCKED |  95.0% | Bug: VN-39 (Low)   | PR #23 (Merged, CI xanh)
- VN-27 | Campaign & Entries (Cường Trần Minh - CM)      : 25 TC | 23/25 Executed | 22 PASS | 1 FAIL |  2 BLOCKED |  88.0% | Bug: VN-34         | PR #17 (Merged)
- VN-31 | Public Discovery & Admin (Công Nguyễn Huy - CH): 20 TC |  4/20 Executed |  4 PASS | 0 FAIL | 16 BLOCKED |  20.0% | Bug: VN-37, VN-33  | PR #20 (Merged)
------------------------------------------------------------
TỔNG CỘNG (5 MODULE)                                     :102 TC | 84/102 Executed| 81 PASS | 3 FAIL | 18 BLOCKED |  79.4% | 06 Bug trên Jira

Danh sách 06 Bug/Đề xuất ghi nhận trong Sprint 2:
- VN-33 [High]   : API GET /api/v1/admin/audit-logs trả lỗi HTTP 500 (INTERNAL_ERROR) khi truy vấn/lọc log (chặn 12 ca của VN-31 và 1 ca của VN-30)
- VN-37 [Medium] : Tab Admin Users báo lỗi không hiển thị danh sách người dùng khi để trống từ khóa tìm kiếm 
- VN-34 [High]   : Không thể chuyển trạng thái Pause cho Campaign đang ACTIVE (trả lỗi 409 INVALID_TRANSITION)
- VN-35 [High]   : Backend lỗi khởi động khi app.seed.enabled=true nếu tồn tại >1 tổ chức trùng tên "CT Tech Club" trong DemoDataSeeder — chuyển sang Sprint 3
- VN-39 [High]   : API Leaderboard không từ chối tham số sort không hợp lệ (?sort=__invalid_field__) theo mô tả FR-VOTE-07 — chuyển sang Sprint 3
- VN-36 [Backlog]: Đề xuất bổ sung chức năng Quên mật khẩu / Đặt lại mật khẩu trên /login (ngoài phạm vi SRS MVP FR-AUTH-01..05) — đã đưa về Backlog / Future Enhancements.

------------------------------------------------------------
3. KẾT QUẢ CHI TIẾT TỪNG THÀNH VIÊN (7/7)
------------------------------------------------------------
1. Trần Hữu Quyết (TQ - Leader)
   - Task: VN-25, VN-32
   - Kết quả: Chuẩn hóa quy trình lưu trữ Test Case + Evidence (Google Drive + Markdown summary),cùng QT kiểm tra chất lượng PR & Jira cho cả 7 thành viên, , tổng hợp báo cáo tuần 2 và điều phối kế hoạch sửa lỗi trong cuối sprint 2 và đầu sprint 3.
   - Đánh giá: Tốt.

2. Quân Trần (QT)
   - Task: VN-24
   - Kết quả: Hoàn thành thiết lập GitHub Actions CI/CD build tự động song song cả FE và BE (PR #12), tiếp nhận phân tích và chuẩn bị fix lỗi backend VN-33 & VN-37.
   - Đánh giá: Tốt, dev,review team, đảm nhiệm fix bugs trong sprint 2, hỗ trợ team.

3. Cường Trần Minh (CM)
   - Task: VN-27 (và phối hợp rà soát VN-26)
   - Kết quả: Thiết kế và chạy 25 Test Case module Campaign (22 PASS, 1 FAIL, 2 BLOCKED), phát hiện và lập thẻ Bug VN-34 đầy đủ minh chứng, đã liên kết VN-34 với VN-27 và merge PR #17.
   - Lưu ý nhỏ cần bổ sung: cần cập nhật comment tổng kết + link Drive trên Jira VN-27 và đổi mã nội bộ B_TC-CAM-012 sang VN-34 trong TC-CAMPAIGN.md.
   - Đánh giá: ổn, cần chỉnh chu cho những tasks sprint tiếp theo, có tham gia hỗ trợ fix bug

4. Trần Gia Nguyên (TN)
   - Task: VN-26, VN-28
   - Kết quả: Hoàn thành tốt VN-26 (SRS v2 Final & Test Plan, PR #14 bám sát code thực tế) và hoàn thành 20/20 Test Case module Voting & Leaderboard (19 PASS, 1 FAIL, PR #23 xanh CI 100%, log Bug VN-39).
   - Lưu ý cần bổ sung gấp: điền đầy đủ Description + ảnh minh chứng + tiêu đề chuẩn cho thẻ Bug VN-39, link VN-39 với VN-28 và bổ sung comment tổng kết trên Jira VN-28; lưu ý đặt đúng tiền tố tên nhánh theo Sprint hiện tại.
   -Đánh giá:tạm, 2 tasks đều trễ hạn do lí do cá nhân , nhưng vẫn cố gắng hoàn thành,có tham gia hỗ trợ fix bug, cần phân bổ thời gian để cải thiện trong những tasks tiếp theo!

5. Nguyễn Phú Thuận (T)
   - Task: VN-29
   - Kết quả: Hoàn thành 19/19 Test Case module Auth & Profile (100% PASS), phối hợp ghi nhận chéo lỗi trang Admin Users,phát hiện bug VN 36 tạo thẻ VN-36 và cập nhật báo cáo gọn gàng (PR #18, #21 đã merge).
   - Đánh giá: khá tốt, nắm được yêu cầu của tasks khi meeting weekly., trễ hạn so với DL

6. Trần Gia Thuận (TT)
   - Task: VN-30
   - Kết quả: Hoàn thành 18/18 Test Case module Organization & Members (17 PASS, 1 FAIL), phát hiện sớm 02 lỗi backend quan trọng (VN-33, VN-35), tuân thủ rất tốt quy trình lưu trữ & Jira (PR #15 đã merge).
   - Đánh giá: khá, hỏi đáp còn lúng túng, có cố gắng hoàn thành đúng yêu cầu, đúng hạn.

7. Công Nguyễn Huy (CH)
   - Task: VN-31
   - Kết quả: Thiết kế 20 Test Case module Public Discovery & Admin, khoanh vùng rõ 12 ca bị chặn do lỗi VN-33, phát hiện thêm lỗi VN-37 tại tab Admin Users và merge PR #20.
   - Lưu ý nhỏ cần bổ sung: cập nhật mã Bug VN-33/VN-37 trong bảng tóm tắt và bổ sung link Bug + comment tổng kết trên thẻ Jira VN-31.
   - Đánh giá: khá : hoàn thành công việc , còn trễ hạn so với thời gian đặt ra DL.
------------------------------------------------------------
4. ĐÁNH GIÁ CHUNG & RÚT KINH NGHIỆM SPRINT 2
------------------------------------------------------------
- Điểm tích cực:
  + 5/5 module Black-box đã hoàn thành thực thi và merge đầy đủ vào sprint-2 với GitHub Actions CI xanh 100%.
  + Kiểm thử có chất lượng thực chất: nhóm tự phát hiện 06 Bug thật trên hệ thống, trong đó có 04 lỗi High/Medium ảnh hưởng trực tiếp tới luồng Admin, Campaign và Seeder.
  + Quy trình lưu trữ mới (1 file Excel trên Google Drive + Markdown summary trên GitHub) giúp repo sạch sẽ, dễ theo dõi tiến triển qua từng Round Regression.
- Điểm hạn chế cần khắc phục ngay:
  + Các task thành viên làm còn trễ DL nhiều , cần sắp xếp thời gian làm hợp lí để kịp tiến độ hơn.
  + Một số thành viên chưa đồng bộ đủ thông tin trên Jira sau khi merge PR (thiếu comment tổng kết + link Drive trên VN-27, VN-28, VN-31; thẻ Bug VN-39 bị tạo trống nội dung).
  + Còn sai sót nhỏ khi thao tác Git (tên nhánh PR #23 đặt nhầm sprint-1-VN-28-..., trước đó có 1 lần revert nhầm PR CI đã được khôi phục).
- Hướng xử lý: Yêu cầu các thành viên hoàn thiện bổ sung thông tin Jira còn thiếu trước khi đóng Sprint 2 và siết chặt bước tự kiểm tra Checklist (Jira Comment + Issue Link + Tên nhánh) từ Sprint 3.

------------------------------------------------------------
5. KẾ HOẠCH SPRINT 3 (26/12/2026 - 01/01/2027)
------------------------------------------------------------
- Đóng gói Sprint 2: Merge sprint-2 -> main (xanh CI), gắn Release Tag v1.1-round2 và hoàn tất Sprint 2 trên Jira.
- Đợt Fix Bug ưu tiên đầu Sprint 3 để gỡ tắc nghẽn trước khi chạy White-box:
  + TQ: Đã hoàn tất sửa VN-37 (Admin Users tab lỗi khi tìm kiếm trống) và chuyển sang In Review chờ CH Retest.
  + QT: Hoàn tất sửa VN-33 (500 Audit Logs — gỡ 12 ca BLOCKED của CH) và VN-34 (Pause Campaign đang ACTIVE trả 409).
  + TN: Sửa dứt điểm VN-35 (DemoDataSeeder crash khi có >1 tổ chức trùng tên) trong ngày Thứ 2 (28/12).
  + CM: Sửa dứt điểm VN-39 (validate tham số sort không hợp lệ ở API Leaderboard) trong ngày Thứ 2 (28/12).
  + Giữ VN-36 (đề xuất tính năng Quên mật khẩu ngoài SRS MVP) và VN-22 (tính năng media) tại Backlog để đảm bảo tiến độ White-box Sprint 3.
- Trọng tâm kỹ thuật Sprint 3:
  + QT hoàn thành cấu hình khung JUnit 5 + Mockito + JaCoCo đo Statement/Branch Coverage & tích hợp CI chậm nhất tối Thứ 2 (28/12).
  + 7/7 thành viên triển khai viết White-box Unit Test theo module phụ trách, Retest đóng các Bug đã sửa và cập nhật Regression Round 3 (v1.2-round3).
