# Lattice Space – Requirement Analysis

## 1. Tổng quan

| Thuộc tính | Nội dung |
|---|---|
| Tên dự án | Lattice Space |
| Mã task | T02 |
| Phiên bản tài liệu | 1.0.0 |
| Đề tài | Sơ đồ phòng hội nghị/triển lãm |
| Nền tảng | Android |
| Hình thức | Cá nhân |
| Thời gian thực hiện | 01 tuần |
| Dữ liệu | Mock Data |
| Trạng thái | Chờ nghiệm thu |

## 2. Mục tiêu

Xây dựng ứng dụng di động cung cấp sơ đồ hội nghị và triển lãm tương tác, cho phép người dùng khám phá không gian, xem thông tin các khu vực, lựa chọn đối tượng và đăng ký tham dự mẫu.

Ứng dụng tập trung vào kỹ thuật vẽ Canvas, xử lý tương tác, chuyển đổi tọa độ, quản lý trạng thái và tối ưu hiệu năng.

## 3. Nguồn yêu cầu

- Tài liệu: `De_thi_giua_ky_CNTN2024.pdf`.
- Phạm vi: Toàn bộ 05 trang đề thi.
- Đề tài được lựa chọn: Đề tài số 4.
- Tài liệu tiền nhiệm: `01-topic-selection.md`.
- Trello: https://trello.com/c/ZU6cdwXm/2-t02-requirement-analysis

## 4. Yêu cầu chức năng (Functional Requirements)

| ID | Yêu cầu | Tiêu chí nghiệm thu | Nguồn |
|---|---|---|---|
| FR-01 | Hiển thị sơ đồ tương tác | Sơ đồ được hiển thị trên một Canvas duy nhất | Mục 1, 2.1 |
| FR-02 | Quy mô đối tượng | Hiển thị 50–250 đối tượng; mục tiêu dự án là 200 | Mục 2.1, 6 |
| FR-03 | Phân loại đối tượng | Có hội trường, phòng họp và gian hàng | Mục 1 |
| FR-04 | Bố trí không gian | Có phân khu, nhãn, lối đi hoặc khoảng phân cách; nhận biết được bố cục ở tỷ lệ mặc định | Mục 2.1 |
| FR-05 | Trạng thái đối tượng | Mỗi đối tượng có ít nhất 03 trạng thái trực quan | Mục 2.1 |
| FR-06 | Pan | Di chuyển bằng một ngón tay theo các hướng | Mục 2.1 |
| FR-07 | Giới hạn Pan | Không thể kéo toàn bộ sơ đồ ra khỏi màn hình | Mục 2.1 |
| FR-08 | Pinch-to-Zoom | Thu phóng liên tục bằng hai ngón tay quanh tâm thao tác | Mục 2.1 |
| FR-09 | Giới hạn Zoom | Không vượt tỷ lệ tối thiểu và tối đa được cấu hình | Mục 2.1 |
| FR-10 | Hit-testing | Xác định đúng đối tượng sau Pan, Zoom và khi chạm gần biên | Mục 2.1 |
| FR-11 | Chọn đối tượng | Đối tượng được chọn có phản hồi trực quan rõ ràng | Mục 2.1 |
| FR-12 | Bỏ chọn đối tượng | Khôi phục trạng thái trước đó, không ảnh hưởng ngoài ý muốn đến đối tượng khác | Mục 2.1 |
| FR-13 | Legend | Giải thích đầy đủ màu sắc, ký hiệu và trạng thái; dễ truy cập và không che đáng kể bản đồ | Mục 2.2 |
| FR-14 | Bộ lọc | Lọc theo ít nhất một tiêu chí; ẩn hoặc làm mờ đối tượng không phù hợp | Mục 2.2 |
| FR-15 | Điều kiện lọc | Hiển thị điều kiện lọc đang áp dụng | Mục 2.2 |
| FR-16 | Xóa bộ lọc | Khôi phục hiển thị đầy đủ khi xóa điều kiện | Mục 2.2 |
| FR-17 | Kết quả rỗng | Thông báo rõ ràng khi không có đối tượng phù hợp | Mục 2.2 |
| FR-18 | Reset View | Khôi phục vị trí và tỷ lệ mặc định bằng animation | Mục 2.2 |
| FR-19 | Bảo toàn trạng thái khi Reset | Giữ nguyên bộ lọc và danh sách lựa chọn | Mục 2.2 |
| FR-20 | Bottom Sheet thu gọn | Hiển thị thông tin tóm tắt của đối tượng hoặc danh sách lựa chọn | Mục 2.3 |
| FR-21 | Bottom Sheet mở rộng | Hiển thị thông tin chi tiết hoặc danh sách đối tượng đã chọn | Mục 2.3 |
| FR-22 | Cuộn nội dung | Nội dung dài có thể cuộn và không che phủ hoàn toàn vùng tương tác chính | Mục 2.3 |
| FR-23 | Định vị đối tượng | Chạm vào mục trong Bottom Sheet để định vị hoặc làm nổi bật đối tượng trên Canvas | Mục 2.3 |
| FR-24 | Xóa mục lựa chọn | Có thể xóa từng mục khỏi danh sách đã chọn | Mục 2.3 |
| FR-25 | Đồng bộ Canvas – Bottom Sheet | Chọn hoặc bỏ chọn trên Canvas cập nhật Bottom Sheet ngay lập tức | Mục 2.3 |
| FR-26 | Đồng bộ Bottom Sheet – Canvas | Thao tác thay đổi lựa chọn trên Bottom Sheet cập nhật Canvas tương ứng | Mục 2.3 |
| FR-27 | Tính nhất quán | Không trùng lặp hoặc hiển thị thông tin sai sau Filter, Reset View hoặc xoay màn hình | Mục 2.2, 2.3 |
| FR-28 | Đăng ký tham dự mẫu | Thực hiện đăng ký bằng Mock Data và phản ánh đúng trạng thái | Mục 1 |
| FR-29 | Bảo toàn lựa chọn | Không mất danh sách đối tượng đã chọn khi xoay màn hình | Mục 3.3 |

## 5. Yêu cầu phi chức năng (Non-functional Requirements)

| ID | Nhóm | Yêu cầu | Tiêu chí nghiệm thu |
|---|---|---|---|
| NFR-01 | Hiệu năng | Render hiệu quả | Pan, Zoom và chọn không giật hình rõ rệt |
| NFR-02 | Hiệu năng | Tái sử dụng tài nguyên đồ họa | Paint, Path, Rect và hình học được tái sử dụng khi có thể |
| NFR-03 | Hiệu năng | Hạn chế cấp phát bộ nhớ | Không khởi tạo lặp tài nguyên đồ họa nặng trong onDraw() hoặc paint() |
| NFR-04 | Hiệu năng | Kiểm soát redraw | Chỉ vẽ lại khi dữ liệu hoặc trạng thái hiển thị thay đổi |
| NFR-05 | Kiến trúc | Phân tách trách nhiệm | Dữ liệu, trạng thái và lớp vẽ được tách biệt |
| NFR-06 | Kiến trúc | Quản lý trạng thái thống nhất | Canvas, Filter và Bottom Sheet dùng dữ liệu thống nhất hoặc đồng bộ chính xác |
| NFR-07 | Chính xác | Chuyển đổi tọa độ | Tính đúng tọa độ Screen và World/Canvas theo Scale và Offset |
| NFR-08 | Khả năng thích ứng | Hỗ trợ xoay màn hình | Giao diện hoạt động ổn định ở chế độ dọc và ngang |
| NFR-09 | Độ ổn định | Xử lý trường hợp biên | Không có lỗi nghiêm trọng trong luồng sử dụng chính |
| NFR-10 | Khả năng bảo trì | Mã nguồn rõ ràng | Tên biến, tên lớp và thư mục phù hợp; hạn chế lặp mã |
| NFR-11 | Khả năng sử dụng | Giao diện trực quan | Trạng thái rõ ràng; công cụ hỗ trợ không cản trở vùng tương tác |
| NFR-12 | Khả năng triển khai | Build thành công | Dự án biên dịch và khởi chạy được |

Nguồn: Mục 2, 3, 5.1 và 6 của đề thi.

## 6. Ràng buộc kỹ thuật

| ID | Ràng buộc | Phương pháp kiểm tra |
|---|---|---|
| TC-01 | Toàn bộ sơ đồ được vẽ trên một Canvas duy nhất | Review mã nguồn lớp vẽ |
| TC-02 | Không sử dụng các Button, View hoặc Widget riêng lẻ để thay thế đối tượng | Review cấu trúc giao diện |
| TC-03 | Dữ liệu độc lập với lớp vẽ | Review Data Model và Renderer |
| TC-04 | Sử dụng Mock Data | Kiểm tra nguồn dữ liệu |
| TC-05 | Công nghệ Canvas phù hợp yêu cầu giảng viên | Review công nghệ triển khai |
| TC-06 | Thời gian thực hiện 01 tuần | Đối chiếu kế hoạch phát triển |
| TC-07 | Bài làm cá nhân | Tuân thủ quy định học thuật |

## 7. Phân loại phạm vi

### 7.1. Yêu cầu bắt buộc

- Toàn bộ FR, NFR và ràng buộc kỹ thuật nêu trên.
- Đáp ứng yêu cầu nộp bài và minh bạch sử dụng AI.
- Các chức năng phải hoạt động và có thể kiểm chứng.

### 7.2. Mục tiêu chất lượng của dự án

Các mục tiêu dưới đây là đề xuất triển khai của Lattice Space, không phải thông số bắt buộc được ghi nguyên văn trong đề thi.

- Hiển thị 200 đối tượng, thuộc khoảng 150–250 của tiêu chí chấm điểm.
- Có ít nhất 04 trạng thái trực quan phù hợp nghiệp vụ.
- Hỗ trợ lọc theo khu vực, loại đối tượng và trạng thái.
- Có ít nhất 07 commit có ý nghĩa.
- Có kiểm thử chuyển đổi tọa độ, hit-testing và quản lý trạng thái.
- Giữ nguyên bộ lọc và lựa chọn khi Reset View.

### 7.3. Chức năng mở rộng

Chỉ xem xét sau khi hoàn thành toàn bộ yêu cầu bắt buộc:

- Tìm kiếm theo tên hoặc mã đối tượng.
- Mini Map.
- Dark Mode.
- Hiệu ứng chuyển động bổ sung.
- Lưu lịch sử tham dự.

### 7.4. Ngoài phạm vi

- Backend và REST API thực tế.
- Cơ sở dữ liệu trực tuyến.
- Đăng nhập và xác thực tài khoản.
- Thanh toán trực tuyến.
- Định vị GPS thời gian thực.

## 8. Yêu cầu nộp bài

| ID | Yêu cầu | Tiêu chí nghiệm thu |
|---|---|---|
| SUB-01 | GitHub Repository | Repository có thể truy cập |
| SUB-02 | Mã nguồn | Biên dịch và chạy được |
| SUB-03 | Cấu trúc dự án | Không chứa tệp sinh tự động hoặc dữ liệu không cần thiết |
| SUB-04 | Lịch sử Git | Tối thiểu 05–07 commit có ý nghĩa theo đề; dự án đặt mục tiêu ít nhất 07 |
| SUB-05 | Commit Message | Thể hiện rõ nội dung thay đổi |
| SUB-06 | Video demo | Thời lượng 01–05 phút và có thể truy cập |
| SUB-07 | Nội dung video | Thể hiện đầy đủ Pan, Zoom, chọn/bỏ chọn, Filter, Bottom Sheet, đồng bộ, Reset và xoay màn hình |
| SUB-08 | README.md | Đầy đủ nội dung theo mục 5.4 của đề thi |
| SUB-09 | AI Agent Log | Ghi đầy đủ Agent, nhiệm vụ, mã được hỗ trợ, hạn chế, kiểm tra và điều chỉnh |
| SUB-10 | Minh bạch học thuật | Sinh viên hiểu, kiểm tra và chịu trách nhiệm về toàn bộ mã nguồn |

### 8.1. Nội dung README.md

- Mô tả đề tài.
- Hướng dẫn chạy.
- Kiến trúc mã nguồn.
- Cách tổ chức dữ liệu.
- Công thức chuyển đổi tọa độ.
- Phương pháp hit-testing.
- Quản lý trạng thái.
- Tối ưu hiệu năng.
- Đường dẫn video demo.
- Nhật ký sử dụng AI Agent.

## 9. Phân tích thang điểm

| ID | Hạng mục | Tỷ trọng | Điểm tối đa |
|---|---|---:|---:|
| GR-01 | Canvas, bố cục và hiệu năng | 25% | 2.5 |
| GR-02 | Tương tác và xử lý tọa độ | 25% | 2.5 |
| GR-03 | Chức năng và trải nghiệm người dùng | 20% | 2.0 |
| GR-04 | Kiến trúc và quản lý trạng thái | 15% | 1.5 |
| GR-05 | Chất lượng mã nguồn và độ ổn định | 10% | 1.0 |
| GR-06 | Hồ sơ và quy trình nộp bài | 5% | 0.5 |
| | Tổng cộng | 100% | 10.0 |

## 10. Quy định chấm điểm và rủi ro

| ID | Rủi ro | Hậu quả | Biện pháp kiểm soát |
|---|---|---|---|
| RISK-01 | Không sử dụng Canvas đúng yêu cầu | Hạng mục Canvas tối đa 5/25 điểm thành phần | Review kiến trúc Canvas |
| RISK-02 | Hit-testing sai sau Pan hoặc Zoom | Không được tính điểm hit-testing | Kiểm thử nhiều Scale và Offset |
| RISK-03 | Không build hoặc khởi chạy được | Tổng điểm tối đa 5.0/10 | Build và chạy thử thường xuyên |
| RISK-04 | Chức năng không hoạt động hoặc không thể kiểm tra | Không được tính điểm chức năng | Kiểm thử từng chức năng |
| RISK-05 | Ưu tiên tính năng mở rộng thay cho yêu cầu bắt buộc | Không bù được điểm yêu cầu bắt buộc | Hoàn thành MVP trước |
| RISK-06 | Vi phạm học thuật | Xử lý theo quy định học phần và nhà trường | Minh bạch sử dụng AI, tự kiểm tra mã |
| RISK-07 | Chỉ có một hoặc hai commit cuối kỳ | Không đáp ứng yêu cầu lịch sử Git | Commit theo tiến độ thực tế |

## 11. Requirement Traceability Matrix

| Hạng mục | Yêu cầu liên quan | Phương pháp xác minh |
|---|---|---|
| GR-01 | FR-01–FR-05, NFR-01–NFR-04, TC-01–TC-02 | Review Canvas, đếm đối tượng, kiểm tra hiệu năng |
| GR-02 | FR-06–FR-12, NFR-07 | Unit Test và Gesture Test |
| GR-03 | FR-13–FR-28, NFR-11 | Functional Test và UI Test |
| GR-04 | FR-25–FR-27, FR-29, NFR-05–NFR-06, NFR-08, TC-03 | Architecture Review và Orientation Test |
| GR-05 | NFR-09–NFR-10, NFR-12 | Code Review, Edge Case Test, Build Test |
| GR-06 | SUB-01–SUB-10 | Documentation Review và Git Audit |

Ma trận này phục vụ truy vết và kiểm thử, không quy định điểm riêng cho từng yêu cầu.

## 12. Checklist nghiệm thu sản phẩm

- [ ] Có 150–250 đối tượng trên một Canvas theo mục tiêu chấm điểm.
- [ ] Có ít nhất 03 trạng thái trực quan.
- [ ] Bố cục có phân khu, lối đi và nhãn.
- [ ] Pan và Pinch-to-Zoom hoạt động đúng.
- [ ] Pan và Zoom có giới hạn.
- [ ] Hit-testing chính xác sau Pan và Zoom.
- [ ] Có bảng chú thích và bộ lọc.
- [ ] Có chức năng Reset View.
- [ ] Bottom Sheet thu gọn và mở rộng được.
- [ ] Bottom Sheet đồng bộ hai chiều với Canvas.
- [ ] Đăng ký tham dự mẫu hoạt động.
- [ ] Giữ lựa chọn khi xoay màn hình.
- [ ] Giao diện hoạt động ở chế độ dọc và ngang.
- [ ] Ứng dụng ổn định trong các luồng chính.
- [ ] Repository có ít nhất 07 commit theo mục tiêu dự án.
- [ ] Video minh họa dài 01–05 phút.
- [ ] README.md và AI Agent Log đầy đủ.
- [ ] Repository và video có thể truy cập.

## 13. Kết luận

Tài liệu đặc tả xác định phạm vi yêu cầu của Lattice Space dựa trên toàn bộ đề thi giữa kỳ.

Những thông số triển khai cụ thể như phân bố đối tượng, quy tắc đăng ký, chuyển đổi trạng thái nghiệp vụ và giới hạn tương tác sẽ được xác định trong các task tiếp theo.

T03 chỉ được bắt đầu sau khi T02 được nghiệm thu.
