# Quy trình phát triển Lattice Space

## Nguyên tắc

Chỉ thực hiện một task chính tại một thời điểm. Task chỉ bắt đầu khi các điều kiện tiên quyết đã đạt và chủ dự án ra lệnh. Không tự chuyển task hoặc tự đóng task khi chưa được nghiệm thu.

## Nhánh Git

- `main`: phiên bản ổn định dùng để nộp bài.
- `develop`: tích hợp công việc đã được nghiệm thu.
- `docs/t01-topic-branding`, `feature/t17-hit-testing`, `test/t26-integration-testing`: ví dụ nhánh task từ develop.
- `release/t32-final-release`: chuẩn bị bản nộp cuối cùng từ develop.

Tên nhánh tiếng Anh, chữ thường, không dấu, dạng `<type>/t<id>-<slug>`.

## Commit

Dùng Conventional Commits, mô tả tiếng Việt có dấu, phản ánh thay đổi thực tế:

```text
chore(repository): khởi tạo kho mã nguồn Lattice Space
docs(project): xác định đề tài và thương hiệu Lattice Space
feat(map): triển khai xác định đối tượng được chạm
```

Có thể thêm `Refs: T17` trong thân commit. Giữ các commit có ý nghĩa xuyên suốt quá trình, không tạo lịch sử giả. Mục tiêu ít nhất 7 commit có ý nghĩa; không gộp toàn bộ lịch sử vào một commit cuối.

## Quy trình task

1. Kiểm tra Dependencies và Prerequisites trên Trello; chờ lệnh bắt đầu.
2. Tạo nhánh task từ develop đã cập nhật (ngoại lệ: bootstrap repository lần đầu).
3. Triển khai đúng phạm vi, kiểm thử hoặc đối chiếu tài liệu.
4. Rà soát diff, cập nhật nhật ký AI, commit và push.
5. Tạo PR vào develop, tiêu đề `[Txx] Mô tả bằng tiếng Việt`, liên kết Trello.
6. Chuyển card sang Review / Testing, chờ nghiệm thu; merge khi được duyệt.
7. Chuyển Done và dừng, chờ lệnh tiếp theo.

## Definition of Done

- Hoàn thành checklist và tiêu chí nghiệm thu của card.
- Có sản phẩm đầu ra, kiểm thử hoặc review phù hợp; lỗi được ghi nhận theo phạm vi task.
- Commit, push, review PR và merge theo quy trình; không chứa bí mật, tệp build thừa.
- Cập nhật README/tài liệu liên quan và nhật ký AI.
- Chủ dự án xác nhận nghiệm thu.

## Phát hành

T32: kiểm tra clone/build, README, video và quyền truy cập; chỉ merge bản ổn định vào main và gắn tag khi được duyệt. Không mặc định repository phải public trước khi xác nhận quy định nộp bài.
