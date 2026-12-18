BÁO CÁO TỔNG KẾT SPRINT 1 (WEEKLY REPORT)
Nhóm: CT TEAM | Dự án: VoteNow 
Thời gian: 13/12/2026 - 18/12/2026
Phiên bản đóng gói: v1.0-round1 (nhánh sprint-1 -> main)
Người tổng hợp: Trần Hữu Quyết (Leader)

------------------------------------------------------------
1. TỔNG QUAN KẾT QUẢ SPRINT 1
------------------------------------------------------------
Trong tuần 1 (giai đoạn khởi động), nhóm đã hoàn thành đầy đủ các mục tiêu nền móng:
- Thiết lập hoàn chỉnh bảng Jira Scrum (Space CT TEAM, Key VN), cấu hình Dashboard giám sát, liên kết tự động Jira - GitHub, khóa nhánh main và chuẩn hóa mẫu Pull Request / Test Case / Bug Report.
- Hợp nhất toàn bộ mã nguồn React Frontend và Java Spring Boot Backend về chung 1 repository (votenow), kèm Docker Compose (PostgreSQL + Mailpit), seed data 4 tài khoản demo và hướng dẫn README cài đặt local.
- Nâng cấp tài liệu yêu cầu thành SRS chuẩn IEEE 830 (docs/SRS.md) đầy đủ sơ đồ Use Case, sơ đồ trạng thái Campaign, luồng chính/phụ, 14 Business Rules và 4 nhóm NFR.
- Import và export đầy đủ bộ API endpoints lên Postman (thư mục postman/).
- 7/7 thành viên đã cài đặt chạy được hệ thống trên máy cá nhân, làm quen quy trình tách nhánh - commit gắn mã Jira - mở PR và hoàn thành bộ Test Case nháp cho các module.

------------------------------------------------------------
2. KẾT QUẢ CHI TIẾT TỪNG THÀNH VIÊN (7/7)
------------------------------------------------------------
Trong buổi họp Weekly tối Thứ 6 (18/12), Leader (Trần Hữu Quyết) và Quân Trần đã trực tiếp kiểm tra đầu ra và hỏi đáp nhanh từng thành viên:

1. Trần Hữu Quyết (TQ - Leader)
   - Task: VN-11, VN-12, VN-13, VN-21
   - Kết quả: Hoàn thành thiết lập Jira - GitHub, Dashboard, mẫu tài liệu, họp Kick-off, điều phối tuần 1, tổ chức Weekly Meeting và tổng hợp báo cáo tuần.
   - Đánh giá: Đạt.

2. Quân Trần (QT)
   - Task: VN-14, VN-17
   - Kết quả: Hoàn thành ghép monorepo React + Java, viết README chạy local, seed data và bộ Postman Collection + Environment. Hỗ trợ review và cài đặt môi trường cho nhóm.
   - Đánh giá: Tốt (trả lời vấn đáp nắm chắc kỹ thuật).

3. Cường Trần Minh (CM)
   - Task: VN-15,16
   - Kết quả: Hoàn thành nâng cấp SRS Phần 1 (Tổng quan, Use Case, Auth/Org/Admin),  Hoàn thành nâng cấp SRS Phần 2 (Campaign/Voting, State Diagram, 14 BRs, 4 nhóm NFR) và chủ độngđồng bộ tên dự án và cài chạy local.
   - Đánh giá: Tốt (trả lời vấn đáp rõ ràng).

4. Gia Nguyên (TN)
   - Task:  VN-23
   - Kết quả: Hoàn thành cài chạy local FE/BE ,thực hiện thêm 7 Test Case mẫu luồng UX/Voting.
   - Đánh giá: Đạt (trả lời vấn đáp ổn, đủ đạt).

5. Trần Gia Thuận (T)
   - Task: VN-18
   - Kết quả: Hoàn thành cài chạy local FE/BE và viết bộ Test Case nháp cho module Auth & Profile.
   - Đánh giá: Đạt (trả lời vấn đáp mức ổn, đủ đạt).

6. thuan135206 (TT)
   - Task: VN-19
   - Kết quả: Hoàn thành cài chạy local FE/BE và viết bộ Test Case nháp cho module Organization & Members.
   - Đánh giá: Đạt (trả lời vấn đáp mức ổn, đủ đạt).

7. Công Nguyễn Huy (CH)
   - Task: VN-20
   - Kết quả: Hoàn thành cài chạy local FE/BE và viết bộ Test Case nháp cho module Public/Admin.
   - Đánh giá: Đạt (trả lời vấn đáp mức ổn, đủ đạt).

------------------------------------------------------------
3. ĐÁNH GIÁ CHUNG & RÚT KINH NGHIỆM TUẦN ĐẦU
------------------------------------------------------------
- Điểm tích cực: Cả 7/7 thành viên đều có tinh thần hợp tác tốt, cố gắng hoàn thành đúng nhiệm vụ được giao ngay từ tuần đầu tiên. Kết quả kiểm tra vấn đáp nội bộ đều ở mức ổn, đủ đạt yêu cầu.
- Điểm hạn chế cần khắc phục: Do đây là lần đầu các thành viên tiếp xúc với quy trình làm việc theo Scrum - Jira - Git - PR nghiêm ngặt nên vẫn còn hơi bập bẹ và phát sinh vài sai sót nhỏ (một số commit lẻ quên gắn tiền tố [VN-XX], thao tác tách nhánh/merge còn lúng túng, câu trả lời vấn đáp ở một vài bạn chưa thật sự trôi chảy).
- Hướng xử lý: Tuần 1 là tuần khởi động nên nhóm ghi nhận sự cố gắng và bỏ qua các lỗi thao tác ban đầu. Toàn nhóm đã thống nhất nhắc nhở rõ để siết chặt kỷ luật commit, PR và chuẩn bị kỹ hơn cho phần hỏi đáp bắt đầu từ Sprint 2.

------------------------------------------------------------
4. KẾ HOẠCH SPRINT 2 (19/12/2026 - 25/12/2026)
------------------------------------------------------------
- Thiết lập GitHub Actions CI/CD tự động build React Frontend và Java Backend.
- Hoàn thiện Jira Monitor (Dashboard & Automation) và chốt bản SRS cuối cùng khớp 100% với code.
- Mở rộng toàn bộ 5 module thành bộ Full Black-box Test Case và tiến hành chạy thực thi đợt 1 (Test Execution), ghi nhận kết quả Pass/Fail kèm bằng chứng và tạo thẻ Bug trên Jira cho các lỗi phát hiện được.
- Cuối tuần 2 tổng hợp Test Report Round 2, merge sprint-2 -> main và phát hành v1.1-round2.
