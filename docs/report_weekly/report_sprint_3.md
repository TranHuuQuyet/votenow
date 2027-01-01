BÁO CÁO TỔNG KẾT SPRINT 3 (WEEKLY REPORT)
Nhóm: CT TEAM | Dự án: VoteNow
Thời gian: 26/12/2026 - 01/01/2027
MEETING: 01/01/2027
Phiên bản đóng gói: v1.2-round3 (nhánh sprint-3 -> main)
Người tổng hợp: Trần Hữu Quyết (Leader)

------------------------------------------------------------
1. TỔNG QUAN KẾT QUẢ SPRINT 3
------------------------------------------------------------
Trong tuần 3 (giai đoạn Kiểm thử Tĩnh Chương 3, Kiểm thử Hộp trắng Chương 4 & Fix Bug + Regression Round 3), nhóm đã hoàn thành toàn bộ mục tiêu kỹ thuật đề ra:
- Hạ tầng CI/CD, Đo độ phủ & Kiểm thử Tĩnh (Static Testing):
  + Hoàn thành tích hợp JUnit 5 + Mockito + JaCoCo (đo Line/Branch Coverage) và SonarCloud (quét mã tĩnh tự động cho cả Java BE & React FE) vào GitHub Actions CI (VN-40, PR #32 đã merge); 9/9 PR hợp lệ của Sprint 3 đều vượt qua 100% các bước kiểm tra CI, GitGuardian và SonarCloud.
  + Hoàn thành chuẩn hóa docs/TEST-PLAN.md theo chuẩn IEEE 829 (tách rõ 4 mức kiểm thử V-Model, bổ sung Kiểm thử Tĩnh Chương 3, Severity/Frequency/Priority Chương 5, Suspension/Resumption Criteria, Risks và SCI Baseline Chương 6).
  + Lập báo cáo Kiểm thử Tĩnh docs/STATIC-TESTING-REPORT.md: FTR Checklist rà soát SRS/Test Plan/Test Cases kết hợp kết quả SonarCloud (3,527 NCLOC | 0 Bugs | 0 Security Hotspots | 0.0% mã trùng lặp | phát hiện 01 Vulnerability ở ci.yml và 01 Code Smell regex ở client.ts để tối ưu trong Sprint 4) và tsc --noEmit (0 lỗi).
- Kiểm thử Hộp trắng (White-box Unit Test — 6/6 module cốt lõi):
  + Tổng số Unit Test đã viết & chạy qua Maven Surefire: 150/150 PASS (0 Failures, 0 Errors, 0 Skipped).
  + Tổng độ phủ JaCoCo trên 6 lớp Service/Utility cốt lõi: Line Coverage 86.0% (657/764, đạt >= 80%) và Branch Coverage 80.0% (288/360, đạt >= 70%).
  + Đủ 6/6 báo cáo White-box tại tests/whitebox/ kèm sơ đồ CFG (Mermaid), công thức độ phức tạp Cyclomatic V(G), bảng phân loại N/A/B và số liệu JaCoCo thực tế.
- Sửa lỗi & Kiểm thử Hồi quy (Bug Fix & Regression Round 3):
  + Đã sửa và Retest PASS 04/05 lỗi thật từ Sprint 2: VN-33 (500 Audit Logs), VN-37 (Admin Users tìm kiếm trống), VN-35 (Seeder trùng tên org), VN-39 (Leaderboard sort không hợp lệ).
  + Tỉ lệ Pass Black-box toàn hệ thống tăng từ 79.4% (Round 2) lên 96.1% (Round 3 — 98/102 ca PASS/Retest PASS), riêng module Admin tăng mạnh từ 20.0% lên 95.0% nhờ gỡ 12 ca BLOCKED.

------------------------------------------------------------
2. TỔNG HỢP KẾT QUẢ WHITE-BOX UNIT TEST & REGRESSION ROUND 3
------------------------------------------------------------
A. Kiểm thử Hộp trắng (6/6 lớp Service/Util — Maven + JaCoCo):
- VN-47 | ValidationUtils (Trần Hữu Quyết - TQ)          : 45/45 PASS (14N/14A/17B) | V(G)=5        | Line: 100.0% (72/72)  | Branch:  98.6% (71/72) | PR #34 (Merged)
- VN-41 | CampaignLifecycleService (Cường Trần Minh - CM): 29/29 PASS               | publish/resume| Line:  65.1% (108/166)| Branch:  67.6% (50/74) | PR #33 (Merged) *(hàm trọng tâm 100%/100%)*
- VN-43 | AuthService (Nguyễn Phú Thuận - T)             : 21/21 PASS (9N/10A/2B)   | V(G)=6        | Line:  96.6% (173/179)| Branch:  82.3% (51/62) | PR #40 (Merged)
- VN-42 | VotingService (Trần Gia Nguyên - TN)           : 20/20 PASS (2N/14A/4B)   | V(G)=19       | Line:  86.5% (45/52)  | Branch: 100.0% (26/26) | PR #41 (Merged)
- VN-45 | AdminService (Công Nguyễn Huy - CH)            : 20/20 PASS (10N/5A/5B)   | V(G)=13       | Line:  91.2% (114/125)| Branch:  72.4% (55/76) | PR #39 (Merged)
- VN-44 | OrganizationService (Trần Gia Thuận - TT)      : 15/15 PASS (7N/7A/1B)    | V(G)=8        | Line:  85.3% (145/170)| Branch:  70.0% (35/50) | PR #37 (Merged)
------------------------------------------------------------
TỔNG CỘNG 6 LỚP CỐT LÕI                                  :150/150 PASS              | 6 CFG Mermaid | Line:  86.0% (657/764)| Branch:  80.0% (288/360)

B. Kiểm thử Hồi quy Black-box Round 3 (so với Round 2):
- Auth & Profile (T)          : 19/19 PASS (100.0%) — ổn định (VN-36 chuyển Backlog).
- Organization & Members (TT) : 18/18 (16 PASS, 2 Retest PASS VN-33 & VN-35 -> 100.0%, tăng từ 94.4%).
- Voting & Leaderboard (TN)   : 20/20 (19 PASS, 1 Retest PASS VN-39 -> 100.0%, tăng từ 95.0%).
- Public Discovery & Admin(CH): 19/20 (7 PASS, 12 Retest PASS VN-33 & VN-37, 1 BLOCKED TC-ADMIN-003 -> 95.0%, tăng từ 20.0%).
- Campaign & Entries (CM)     : 23/25 (chờ xử lý VN-34 tại Backlog/Sprint 4).

------------------------------------------------------------
3. KẾT QUẢ CHI TIẾT TỪNG THÀNH VIÊN (7/7)
------------------------------------------------------------
1. Trần Hữu Quyết (TQ - Leader)
   - Task: VN-47, VN-46 (và hoàn tất fix VN-37 đầu Sprint)
   - Kết quả: Hoàn thành 45/45 Unit Test cho ValidationUtils (100% Line, 98.6% Branch, PR #34), thiết lập SonarCloud & hướng dẫn quy trình White-box cho nhóm, review kỹ PR & Jira cho cả 7 thành viên, chuẩn hóa TEST-PLAN (IEEE 829), lập STATIC-TESTING-REPORT.md, TEST-REPORT-ROUND-3.md và báo cáo tuần 3.
   - Đánh giá: tốt

2. Quân Trần (QT)
   - Task: VN-40 (và giữ VN-34 ở Backlog)
   - Kết quả: Hoàn thành sớm hạ tầng JUnit 5 + Mockito + JaCoCo + SonarCloud trong CI (PR #32, 4/4 checks xanh), hỗ trợ kỹ thuật cho team trong Sprint 3.
   - Lưu ý: Cần bổ sung comment tổng kết trên thẻ Jira VN-40 và dứt điểm lỗi VN-34 (Pause Campaign) trong đầu Sprint 4.
   - Đánh giá: ok, cần tìm hiểu kĩ hơn các công nghệ test của team.

3. Cường Trần Minh (CM)
   - Task: VN-39 (Fix Bug), VN-41 (WB Campaign)
   - Kết quả: Sửa dứt điểm Bug VN-39 đúng hạn 28/12 (PR #31, đã được TN Retest PASS) và nộp sớm bộ 29/29 Unit Test cho CampaignLifecycleService (PR #33, đúng hạn 29/12, hàm executeLifecycleCommand đạt 100% Line & Branch).
   - Lưu ý: Đặt tên file báo cáo chưa đúng quy ước (WHITEBOX-TESTING-CAMPAIGN-SERVICE.md thay vì WB-CAMPAIGN.md); độ phủ toàn lớp CampaignLifecycleService đạt 65.1% Line / 67.6% Branch do tập trung 2 nhánh trọng tâm.
   - Đánh giá: tốt , trả lời đc những khái niệm cơ bản cải thiện hơn sprint 2.

4. Trần Gia Thuận (TT)
   - Task: VN-44 (WB Organization & Retest VN-33, VN-35)
   - Kết quả: Hoàn thành đúng hạn 30/12 bộ 15/15 Unit Test cho OrganizationService (85.3% Line, 70.0% Branch, V(G)=8, PR #37), thực hiện Retest PASS cả VN-33 & VN-35 và cập nhật TC-ORGANIZATION.md (100% PASS), tuân thủ rất tốt quy trình Jira/GitHub.
   - Lưu ý nhỏ: Đã mở nhầm PR #36 vào main (đã đóng và mở lại PR #37 đúng nhánh sprint-3); cần dán thêm 1 comment Retest lên thẻ VN-33 cho đồng bộ với VN-35.
   - Đánh giá: khá , khái niệm cơ bản của các công cụ còn vướng , cần xem kĩ lại hơn .

5. Nguyễn Phú Thuận (T)
   - Task: VN-43 (WB Auth)
   - Kết quả: Hoàn thành bộ 21/21 Unit Test cho AuthService với độ phủ rất cao (96.6% Line, 82.3% Branch, V(G)=6, PR #40).
   - Lưu ý: Nộp sau hạn 1 ngày (31/12 vs 30/12, đã chủ động xin phép Leader trước); chưa tick ô cuối PR Checklist và comment trên thẻ Jira VN-43 còn sơ sài (thiếu tóm tắt số liệu test & coverage).
   - Đánh giá: tốt , nắm được các phần hoạt đông cơ bản ra sao 

6. Công Nguyễn Huy (CH)
   - Task: VN-45 (WB Admin & Retest VN-33, VN-37)
   - Kết quả: Hoàn thành bộ 20/20 Unit Test cho AdminService (91.2% Line, 72.4% Branch, V(G)=13, PR #39) và Retest PASS 12/12 ca Admin bị chặn từ Round 2, nâng tỉ lệ Pass module Admin từ 20% lên 95%.
   - Lưu ý: Nộp sau hạn 1 ngày (31/12 vs 30/12, đã chủ động xin phép Leader trước), mở nhầm PR #38 vào main (đã đóng và mở lại PR #39), và để trống phần Comment trên thẻ Jira VN-45 (0 comment).
   - Đánh giá: khá , cần xem kĩ các khái niệm trong việc test hơn

7. Trần Gia Nguyên (TN)
   - Task: VN-35 (Fix Bug), VN-42 (WB Voting & Retest VN-39)
   - Kết quả: Sửa dứt điểm Bug VN-35 (PR #35, đã được TT Retest PASS), hoàn thành bộ 20/20 Unit Test cho VotingService (86.5% Line, 100.0% Branch, V(G)=19, PR #41) và Retest PASS VN-39 (TC-VOTING đạt 100%).
   - Lưu ý: Nộp sau hạn cả VN-35 (30/12 vs 28/12) và VN-42 (31/12 vs 30/12) nhưng đã chủ động xin phép Leader trước; tiêu đề PR #41 thiếu mã [VN-42] và thẻ Jira VN-42 chưa có comment & ảnh đính kèm.
   - Đánh giá: tốt, trả lời được các phần mình làm.

------------------------------------------------------------
4. ĐÁNH GIÁ CHUNG & RÚT KINH NGHIỆM SPRINT 3
------------------------------------------------------------
- Điểm tích cực:
  + Bước nhảy vọt về chất lượng kỹ thuật: 100% thành viên đã tiếp cận và hoàn thành tốt Kiểm thử Hộp trắng (CFG, V(G), JUnit 5, Mockito, JaCoCo) đạt 150/150 Unit Test PASS và độ phủ tổng 86.0% Line / 80.0% Branch.
  + Pipeline CI/CD có thêm SonarCloud & JaCoCo hoạt động ổn định, phát hiện sớm 02 vấn đề mã tĩnh thực tế.
  + Công tác sửa lỗi & Retest hiệu quả cao: giải tỏa 15/18 ca BLOCKED từ Sprint 2.
- Điểm hạn chế cần khắc phục trong Sprint 4:
  + Có 3/7 thành viên nộp PR sau hạn 1 ngày (T, CH, TN — đều đã xin phép Leader trước) và 3 thẻ Jira còn thiếu comment tổng kết (VN-40, VN-42, VN-45).
  + Một số lỗi thao tác Git lặp lại: mở nhầm PR vào main (#36, #38), thiếu mã [VN-XX] ở tiêu đề PR (#41).
- Biện pháp siết chặt Sprint 4: Kiểm tra bắt buộc 3 mục trước khi bấm Review (đúng nhánh đích sprint-4, tiêu đề có [VN-XX], đã có comment + ảnh trên Jira).

------------------------------------------------------------
5. KẾ HOẠCH SPRINT 4 (02/01/2027 - 08/01/2027 — API AUTOMATION)
------------------------------------------------------------
- Đóng gói Sprint 3: Merge VN-46 vào sprint-3, mở PR sprint-3 -> main (CI + SonarCloud xanh 100%), gắn Release Tag v1.2-round3 và Complete Sprint 3 trên Jira.
- Khởi tạo nhánh sprint-4 từ main và triển khai trọng tâm Kiểm thử API Tự động (Postman + Newman):
  + Thiết lập Shared Postman Workspace & Environment biến môi trường (baseUrl, token) cho toàn đội; cấu hình GitHub Actions chạy Newman + xuất báo cáo HTML tự động (kèm lịch Weekly Cron).
  + Mỗi thành viên xây dựng Postman Collection kèm pm.test (status code, JSON schema/property assertions) và chạy Data-Driven Testing bằng file CSV (kỹ thuật biên BVA 4n+1, 15–20 TC/lượt chạy) cho module phụ trách.
  + Dứt điểm lỗi tồn VN-34 (Pause Campaign) và khắc phục 02 cảnh báo SonarCloud (ci.yml:121, client.ts:3) để đưa SonarCloud lên 3 chỉ số A/A/A.
