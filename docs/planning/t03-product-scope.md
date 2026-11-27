# Lattice Space – Product Scope & Business Rules

## 1. Thông tin tài liệu

| Thuộc tính | Nội dung |
|---|---|
| Project | Lattice Space |
| Task ID | T03 |
| Version | 2.1.0 |
| Priority | P0 |
| Dependency | T02 – Requirement Analysis |
| Status | Chờ nghiệm thu |
| Platform | Android |

Thay đổi v2.1.0: bổ sung trạng thái đăng ký CANCELLED, quy tắc đăng ký lại và tiêu chí kiểm chứng tương ứng; giữ nguyên danh mục 49 P0 và 53 P1.

## 2. Product Vision

Lattice Space là Interactive Event Map & Visitor Companion – bản đồ hội nghị/triển lãm tương tác kiêm trợ lý khách tham dự. Người dùng có thể mở ứng dụng để khám phá không gian, tìm địa điểm, xem hồ sơ doanh nghiệp, đăng ký tham dự mẫu, lưu yêu thích và tìm đường qua các địa điểm quan tâm mà không phải tạo tài khoản.

Ba giá trị cốt lõi:

- **Explore:** Hiểu bố cục, phân khu, tiện ích và các địa điểm trong sự kiện.
- **Discover:** Tìm đúng gian hàng hoặc hoạt động, xem thông tin và lựa chọn theo nhu cầu.
- **Connect:** Lập lộ trình tham quan, đăng ký mẫu và quản lý các lựa chọn cá nhân.

ExpoFP là nguồn tham khảo về bản đồ triển lãm, hồ sơ gian hàng, tìm kiếm, yêu thích và dẫn đường. Lattice Space tập trung vào khách tham dự; không triển khai nghiệp vụ mua/thuê gian hàng của nhà triển lãm hay quản trị sự kiện trong phiên bản hiện tại. Đăng ký tham dự của Lattice Space là mô phỏng, không phải đặt vé thật.

## 3. Target Users

### 3.1. Người dùng mục tiêu

Khách tham dự hội nghị/triển lãm, đặc biệt là người lần đầu đến địa điểm hoặc có nhiều gian hàng cần ghé thăm.

### 3.2. Actor và quyền truy cập

Actor duy nhất trong P0: **Guest Visitor – Khách tham dự không có tài khoản**. Mở ứng dụng trực tiếp vào Explore; không yêu cầu email, mật khẩu, số điện thoại hoặc cấp quyền vị trí. Tất cả chức năng P0 có thể chạy với dữ liệu cục bộ. Không có Actor Admin hoặc Exhibitor trong P0.

### 3.3. Hành trình người dùng

| Giai đoạn | Nhu cầu | Đáp ứng P0 |
| --- | --- | --- |
| Mở ứng dụng | Hiểu sự kiện và bố cục | Explore, sơ đồ tổng thể, Legend |
| Khám phá | Tìm gian hàng/phòng họp/hội trường | Search, Filter, số lượng kết quả |
| Đánh giá | Biết địa điểm có gì, còn suất không | Bottom Sheet, hồ sơ doanh nghiệp, hình ảnh, trạng thái |
| Lưu quan tâm | Không quên địa điểm muốn ghé | Yêu thích và My Space |
| Tham dự | Đăng ký hoặc hủy đăng ký | Đăng ký mẫu từng đối tượng, kiểm tra suất |
| Di chuyển | Biết đi từ đâu đến đâu | Điểm xuất phát thủ công, đường ngắn nhất, nhiều điểm dừng |
| Tiếp tục | Xem lại dữ liệu trong phiên, kể cả khi xoay | My Space và trạng thái dùng chung |

## 4. User Stories
| ID | User Story (với vai trò Guest Visitor) | Requirement |
| --- | --- | --- |
| US-01 | Tôi muốn xem toàn bộ sơ đồ để hiểu bố cục sự kiện. | FR-01–05; MAP-01–04 |
| US-02 | Tôi muốn kéo sơ đồ để khám phá các khu vực. | FR-06–07; MAP-05 |
| US-03 | Tôi muốn thu phóng để quan sát chi tiết. | FR-08–09; MAP-06 |
| US-04 | Tôi muốn chạm đúng đối tượng để xem thông tin và lựa chọn. | FR-10–12; MAP-07; REG-01–03 |
| US-05 | Tôi muốn hiểu các màu sắc, ký hiệu và trạng thái. | FR-13; MAP-08 |
| US-06 | Tôi muốn lọc để tìm địa điểm phù hợp. | FR-14–17; SRC-01–04, SRC-06 |
| US-07 | Tôi muốn đặt lại góc nhìn mà không mất dữ liệu tương tác. | FR-18–19; MAP-09 |
| US-08 | Tôi muốn xem tóm tắt và chi tiết mà vẫn nhìn được bản đồ. | FR-20–22; PLC-01–05 |
| US-09 | Tôi muốn định vị hoặc xóa một mục đã chọn. | FR-23–24; REG-05; NAV-01–02 |
| US-10 | Tôi muốn Canvas và Bottom Sheet luôn đồng bộ. | FR-25–27; REG-06; SYS-02 |
| US-11 | Tôi muốn đăng ký một hoạt động còn suất. | FR-28; REG-07–08 |
| US-12 | Tôi muốn tiếp tục sử dụng sau khi xoay màn hình. | FR-29; SYS-05–06 |
| US-13 | Tôi muốn biết vị trí nhà vệ sinh, lối thoát và quầy hỗ trợ. | MAP-11 |
| US-14 | Tôi muốn tìm theo tên/mã và biết số kết quả. | SRC-05–07 |
| US-15 | Tôi muốn xem logo, ảnh và hồ sơ đơn vị triển lãm. | PLC-06–07 |
| US-16 | Tôi muốn đánh dấu hoặc bỏ yêu thích một địa điểm. | REG-10; MY-01 |
| US-17 | Tôi muốn xem lại, hủy hoạt động đã đăng ký và đăng ký lại nếu còn khả dụng. | REG-12; MY-02 |
| US-18 | Tôi muốn chỉ định vị trí xuất phát và điểm đến để tìm đường ngắn nhất. | NAV-03–05 |
| US-19 | Tôi muốn đi qua nhiều gian hàng theo thứ tự đã chọn. | NAV-07 |
| US-20 | Tôi muốn mở ứng dụng và sử dụng ngay, không cần đăng nhập. | SYS-07; quyết định Guest-first |

## 5. Use Cases

### 5.1. Danh mục Use Cases

Actor của tất cả use case: Guest Visitor.

| ID | Use Case | Điều kiện trước | Kết quả |
| --- | --- | --- | --- |
| UC-01 | Khám phá sơ đồ | Dữ liệu đã tải | Hiển thị sơ đồ và tiện ích |
| UC-02 | Pan và Zoom | Sơ đồ hiển thị | Góc nhìn hợp lệ |
| UC-03 | Chọn đối tượng | Đối tượng đủ điều kiện | Thêm ID vào danh sách chọn |
| UC-04 | Bỏ chọn | Đang được chọn | Xóa ID, giữ trạng thái nghiệp vụ |
| UC-05 | Xem thông tin | Đối tượng tồn tại | Bottom Sheet hiển thị thông tin/hồ sơ |
| UC-06 | Lọc đối tượng | Có dữ liệu | Kết quả và điều kiện lọc |
| UC-07 | Xóa điều kiện lọc | Đang lọc | Khôi phục theo truy vấn còn lại |
| UC-08 | Xem Legend | Sơ đồ hiển thị | Giải thích ký hiệu |
| UC-09 | Reset View | Sơ đồ hiển thị | Khôi phục Scale/Offset |
| UC-10 | Quản lý danh sách chọn | Có mục đã chọn | Xem, định vị hoặc xóa mục |
| UC-11 | Đăng ký tham dự mẫu | Một đối tượng hợp lệ được chỉ định | Chuyển sang REGISTERED, giảm một suất |
| UC-12 | Xoay màn hình | Ứng dụng hoạt động | Khôi phục giao diện và trạng thái |
| UC-13 | Tìm kiếm địa điểm | Có dữ liệu | Danh sách khớp tên/mã và số kết quả |
| UC-14 | Đánh dấu/bỏ yêu thích | Địa điểm tồn tại | Cập nhật My Space |
| UC-15 | Xem My Space | Ứng dụng hoạt động | Hai danh sách yêu thích/đã đăng ký |
| UC-16 | Hủy đăng ký mẫu | Khách đã đăng ký đối tượng | Chuyển REGISTERED sang CANCELLED, hoàn trả một suất |
| UC-17 | Định vị đối tượng | Có đối tượng đích | Đưa góc nhìn đến và làm nổi bật |
| UC-18 | Chọn điểm xuất phát | Có sơ đồ đường đi | Điểm xuất phát hợp lệ |
| UC-19 | Tìm đường ngắn nhất | Nguồn và đích hợp lệ | Đường đi hoặc thông báo không có đường |
| UC-20 | Lập lộ trình nhiều điểm | Có danh sách điểm dừng | Nối các chặng theo thứ tự chọn |

### 5.2. UC-03/04/05 – Chọn, bỏ chọn và xem thông tin

1. Khách chạm vào Canvas; hệ thống chuyển tọa độ màn hình sang tọa độ bản đồ và thực hiện hit-testing.
2. Nếu chạm trúng đối tượng phù hợp bộ lọc, hệ thống cập nhật đối tượng đang xem và Bottom Sheet.
3. Đối tượng khả dụng, chưa đăng ký và có thể đăng ký: chạm để thêm ID vào danh sách chọn; chạm lại để bỏ chọn.
4. Đối tượng đã đăng ký, không khả dụng hoặc tiện ích: chỉ xem thông tin, không thêm vào danh sách đăng ký.
5. Canvas và Bottom Sheet cập nhật từ cùng nguồn trạng thái.

Ngoại lệ: chạm vùng trống không xóa danh sách chọn; đối tượng ngoài kết quả được làm mờ và không nhận thao tác chọn mới. Xóa một mục từ Bottom Sheet vẫn thực hiện được dù mục nằm ngoài bộ lọc. Pan/pinch không được nhận nhầm thành tap.

### 5.3. UC-06/07/13 – Tìm kiếm và lọc

1. Khách nhập tên/mã hoặc chọn các điều kiện theo phân khu, loại, trạng thái.
2. Hệ thống chuẩn hóa chữ hoa/thường, khoảng trắng; tìm theo chuỗi con, không yêu cầu tìm gần đúng.
3. Kết hợp truy vấn với các nhóm lọc theo AND; nhiều giá trị cùng nhóm kết hợp OR.
4. Làm mờ đối tượng không khớp; hiển thị điều kiện và số đối tượng khớp.
5. Khách có thể chọn kết quả để xem/định vị hoặc xóa từng điều kiện, xóa truy vấn, xóa tất cả.

Ngoại lệ: thông báo khi không có kết quả. Giữ các mục đã chọn/yêu thích/đăng ký, đánh dấu mục đã chọn nằm ngoài kết quả; xóa bộ lọc nhưng còn truy vấn thì vẫn áp dụng truy vấn.

### 5.4. UC-11 – Đăng ký tham dự mẫu

Điều kiện: một đối tượng nghiệp vụ cụ thể được chỉ định, có thể đăng ký, đang mở, còn suất và có Registration Status là NONE hoặc CANCELLED.

1. Khách chọn nút đăng ký của một đối tượng trên Bottom Sheet.
2. Hệ thống hiển thị thông tin và yêu cầu xác nhận đăng ký mẫu.
3. Sau xác nhận, kiểm tra lại tính hợp lệ và chống trùng; cho phép đăng ký lại từ CANCELLED.
4. Chuyển Registration Status từ NONE hoặc CANCELLED sang REGISTERED, loại ID đó khỏi tập đang chọn; số suất còn lại giảm một theo trạng thái đăng ký mới.
5. Cập nhật trạng thái Canvas, Bottom Sheet, bộ lọc và My Space; thông báo thành công.

Ngoại lệ: hủy hộp thoại không thay đổi dữ liệu; đối tượng đóng/hết suất/đã đăng ký hoặc tiện ích bị từ chối với lý do rõ ràng. Nếu đang chọn nhiều mục, vẫn đăng ký từng mục; đăng ký hàng loạt là P1 (REG-09).

### 5.5. UC-14/15 – Yêu thích và My Space

1. Khách đánh dấu hoặc bỏ yêu thích từ thông tin địa điểm hoặc My Space.
2. Hệ thống thêm/xóa ID trong tập yêu thích, độc lập với lựa chọn và đăng ký.
3. My Space có hai danh sách: Yêu thích và Đã đăng ký; hiển thị trạng thái rỗng khi chưa có mục.
4. Chạm mục để xem/định vị trên bản đồ; có thể bỏ yêu thích hoặc hủy đăng ký từ danh sách tương ứng.

Ngoại lệ: không tạo ID trùng; bỏ yêu thích không hủy đăng ký, hủy đăng ký không bỏ yêu thích. Không yêu cầu tài khoản.

### 5.6. UC-16 – Hủy đăng ký tham dự mẫu

1. Khách chọn một mục đã đăng ký từ My Space hoặc Bottom Sheet.
2. Hệ thống yêu cầu xác nhận hủy.
3. Kiểm tra Registration Status của ID thực sự là REGISTERED.
4. Chuyển trạng thái sang CANCELLED; ID không còn thuộc danh sách đăng ký đang hiệu lực, số suất còn lại tăng đúng một (không vượt số suất khả dụng ban đầu).
5. Tính lại trạng thái hiển thị Canvas theo điều kiện mở/đóng và số suất; Bottom Sheet hiển thị nhãn Đã hủy đăng ký, My Space loại mục khỏi danh sách Đã đăng ký.
6. Cho phép đăng ký lại nếu đối tượng còn khả dụng; không tự chọn lại hoặc thay đổi yêu thích.

Ngoại lệ: hủy hộp thoại giữ nguyên REGISTERED và số suất; yêu cầu hủy đối với NONE hoặc CANCELLED bị từ chối, không hoàn thêm suất. Đối tượng đang đóng vẫn không khả dụng sau khi hủy; trạng thái CANCELLED không đồng nghĩa với địa điểm không khả dụng.

### 5.7. UC-17/18/19 – Định vị và tìm đường

1. Khách xác định điểm xuất phát thủ công bằng cách chọn lối vào, địa điểm hoặc điểm hợp lệ trên lối đi; không suy đoán GPS.
2. Khách chọn một điểm đến trên Canvas, kết quả tìm kiếm hoặc My Space.
3. Hệ thống ánh xạ nguồn và đích đến các nút truy cập hợp lệ trong đồ thị lối đi.
4. Tìm đường ngắn nhất theo tổng trọng số không âm của các cạnh có thể đi qua.
5. Vẽ đường đi, dấu nguồn/đích trên cùng Canvas; đưa góc nhìn đến mục khi người dùng yêu cầu.
6. Cho phép thay đổi nguồn/đích hoặc xóa lộ trình hiện tại.

Ngoại lệ: không có nguồn/đích, điểm không hợp lệ hoặc đồ thị không liên thông thì thông báo rõ, không vẽ tuyến giả; nếu trùng nút truy cập thì thông báo đã ở điểm đến. Tuyến không xuyên tường hoặc gian hàng. Địa điểm không khả dụng vẫn có thể là điểm đến nếu lối tiếp cận công cộng hợp lệ; không đồng nghĩa được phép vào khu vực đóng.

### 5.8. UC-20 – Lộ trình nhiều điểm

1. Khách thêm các điểm dừng theo thứ tự muốn ghé.
2. Hệ thống kiểm tra điểm xuất phát và danh sách điểm dừng.
3. Tính đường ngắn nhất cho từng chặng liên tiếp, ghép thành tuyến hoàn chỉnh.
4. Hiển thị số thứ tự điểm dừng và tuyến đường; cho phép thêm/xóa hoặc thay đổi thứ tự và tính lại.

Ngoại lệ: không có điểm dừng thì chưa tạo tuyến; nếu một chặng không có đường, báo chặng lỗi và không trình bày tuyến như một lộ trình hoàn chỉnh. Không tối ưu thứ tự ghé thăm tự động, không ước tính thời gian trong P0. Đây là lộ trình không gian, không phải lịch trình theo giờ (EVT-05/MY-03 thuộc P1).

## 6. Spatial Scope

### 6.1. Quy mô không gian

Một sự kiện, một tầng, 200 đối tượng nghiệp vụ tương tác. Quy mô 200 là mục tiêu dự án; đề yêu cầu 50–250 và tiêu chí chấm Canvas hướng đến 150–250.

| Zone | Description | Type | Quantity |
| --- | --- | --- | --- |
| A | Công nghệ | Booth | 45 |
| B | Giáo dục | Booth | 45 |
| C | Sáng tạo | Booth | 45 |
| D | Doanh nghiệp | Booth | 45 |
| M | Phòng họp | Meeting Room | 16 |
| H | Hội trường | Auditorium | 4 |
|  | Tổng đối tượng nghiệp vụ |  | 200 |

### 6.2. Tiện ích và thành phần nền

- Tiện ích P0: nhà vệ sinh, lối thoát, quầy hỗ trợ; lối vào có thể làm điểm xuất phát. Có mã riêng, nhãn/ký hiệu và nút tiếp cận trên đồ thị nếu được dùng làm điểm đến.
- Thành phần nền: tường, lối đi, đường phân cách, nhãn phân khu. Không phải đối tượng đăng ký.
- 200 đối tượng nghiệp vụ không bao gồm tiện ích. Đề xuất giới hạn số tiện ích tương tác bổ sung không quá 50 để tổng số đối tượng tương tác vẫn nằm trong khoảng 150–250. Số lượng/vị trí tiện ích cụ thể chốt khi thiết kế sơ đồ.
- Tất cả hình học, biểu tượng, tuyến đường và đối tượng bản đồ được vẽ trên một Canvas của màn hình bản đồ, không dùng các View riêng thay thế. Explore và Routes dùng lại cùng thành phần Canvas, không tạo nhiều lớp Canvas chồng lên để chia đối tượng.

### 6.3. Thông tin nghiệp vụ tối thiểu

| Nhóm | Thông tin |
| --- | --- |
| Đối tượng nghiệp vụ | ID, tên, loại, phân khu, mô tả, trạng thái mở/đóng, tổng sức chứa, số suất khả dụng ban đầu |
| Hồ sơ đơn vị triển lãm | ID đơn vị, tên, giới thiệu ngắn, lĩnh vực, logo/ảnh cục bộ, liên kết đến gian hàng |
| Tiện ích | ID, loại, tên, vị trí, thông tin hỗ trợ; không có sức chứa đăng ký |
| Hình học và dẫn đường | Biên đối tượng, nút lối đi, cạnh/trọng số, điểm tiếp cận, ràng buộc khu vực có thể đi qua |
| Dữ liệu khách | ID đang chọn, ID yêu thích, trạng thái đăng ký theo ID (NONE/REGISTERED/CANCELLED), nguồn/đích, danh sách điểm dừng, bộ lọc/truy vấn, góc nhìn |

Hồ sơ doanh nghiệp và ảnh dùng dữ liệu giả lập/tài nguyên cục bộ có quyền sử dụng; đối tượng phòng họp/hội trường có thông tin hoạt động tương ứng thay vì bắt buộc có doanh nghiệp. Kiểu dữ liệu, hình học và lớp triển khai sẽ được quyết định ở các task thiết kế.

## 7. Business Rules

Giữ nguyên định danh BR-01–BR-63, cập nhật các quy tắc liên quan đến đăng ký/hủy và bổ sung BR-64–BR-71 để đặc tả trạng thái CANCELLED.

### 7.1. Quy tắc đối tượng

| ID | Business Rule |
| --- | --- |
| BR-01 | Mỗi đối tượng có ID duy nhất, ổn định trong bộ dữ liệu sự kiện. |
| BR-02 | Mỗi đối tượng nghiệp vụ thuộc một loại và một phân khu; tiện ích có loại riêng. |
| BR-03 | Sơ đồ có 200 đối tượng nghiệp vụ; tổng đối tượng tương tác kể cả tiện ích không vượt 250. |
| BR-04 | Các vùng tương tác không chồng lấn ngoài chủ đích thiết kế; quy tắc hit-testing tại biên phải nhất quán. |
| BR-05 | Số suất còn lại không âm và không vượt số suất khả dụng ban đầu; số suất khả dụng ban đầu không vượt tổng sức chứa. |

### 7.2. Quy tắc lựa chọn

| ID | Business Rule |
| --- | --- |
| BR-06 | Chỉ đối tượng đăng ký được, khả dụng, chưa đăng ký và phù hợp kết quả tìm/lọc mới được chọn mới. |
| BR-07 | Cho phép chọn nhiều đối tượng; đây không phải đăng ký hàng loạt. |
| BR-08 | Mỗi ID xuất hiện tối đa một lần trong tập lựa chọn. |
| BR-09 | Chạm lại mục đang chọn và phù hợp kết quả tìm/lọc sẽ bỏ chọn. |
| BR-10 | Bỏ chọn không thay đổi sức chứa, yêu thích hoặc đăng ký. |
| BR-11 | Chạm đối tượng đã đăng ký, không khả dụng hoặc tiện ích chỉ mở thông tin, không thêm vào tập chọn. |
| BR-12 | Chạm vùng trống không tự động xóa danh sách lựa chọn. |
| BR-13 | Xóa mục từ Bottom Sheet tương đương bỏ chọn trên Canvas. |

### 7.3. Quy tắc đăng ký

| ID | Business Rule |
| --- | --- |
| BR-14 | Đăng ký yêu cầu một đối tượng cụ thể đủ điều kiện; có thể chọn từ danh sách đang chọn. |
| BR-15 | Mỗi đăng ký sử dụng đúng một suất tham dự của một đối tượng. |
| BR-16 | Kiểm tra lại tính khả dụng và số suất ngay khi xác nhận. |
| BR-17 | Không cho đăng ký nếu trạng thái hiện tại là REGISTERED; NONE hoặc CANCELLED có thể đăng ký nếu đủ điều kiện. |
| BR-18 | Đăng ký từng đối tượng, cập nhật nguyên tử; đăng ký hàng loạt thuộc P1 (REG-09). |
| BR-19 | Đăng ký thành công giảm một suất của đối tượng. |
| BR-20 | Xóa ID vừa đăng ký khỏi tập lựa chọn; giữ các lựa chọn khác. |
| BR-21 | Đối tượng đóng, hết suất hoặc không hỗ trợ đăng ký bị từ chối. |
| BR-22 | Đối tượng đã đăng ký vẫn hiển thị Registered dù hết suất/đóng; thông tin khả dụng thực tế vẫn được hiển thị riêng. |
| BR-23 | Cho phép hủy một đăng ký của khách hiện tại sau xác nhận; chuyển REGISTERED sang CANCELLED và hoàn trả đúng một suất. |
| BR-24 | Đăng ký/hủy chỉ mô phỏng cục bộ, không phát hành vé hay gửi yêu cầu ra ngoài. |

### 7.4. Quy tắc tìm kiếm và lọc

| ID | Business Rule |
| --- | --- |
| BR-25 | Hỗ trợ lọc theo phân khu, loại và trạng thái hiển thị. |
| BR-26 | Các nhóm tiêu chí khác nhau và truy vấn văn bản kết hợp AND. |
| BR-27 | Các giá trị cùng nhóm lọc kết hợp OR. |
| BR-28 | Đối tượng không phù hợp được làm mờ, không nhận thao tác chọn mới. |
| BR-29 | Tìm kiếm/lọc không tự động xóa lựa chọn, yêu thích, đăng ký hoặc lộ trình. |
| BR-30 | Bottom Sheet giữ lựa chọn ngoài kết quả và chỉ rõ trạng thái đó. |
| BR-31 | Xóa tất cả truy vấn và bộ lọc khôi phục hiển thị đầy đủ; xóa từng điều kiện không xóa điều kiện khác. |
| BR-32 | Kết quả rỗng phải được thông báo rõ ràng. |

### 7.5. Quy tắc góc nhìn và đồng bộ

| ID | Business Rule |
| --- | --- |
| BR-33 | Reset View chỉ khôi phục Scale và Offset mặc định bằng animation. |
| BR-34 | Reset View không xóa lựa chọn, truy vấn, bộ lọc, yêu thích, đăng ký hoặc lộ trình. |
| BR-35 | Canvas, Filter, Bottom Sheet, Routes và My Space dùng chung nguồn trạng thái. |
| BR-36 | Không có mục trùng lặp trong các danh sách cá nhân. |
| BR-37 | Xoay màn hình giữ lựa chọn, truy vấn, bộ lọc, yêu thích, trạng thái đăng ký (bao gồm CANCELLED) và cấu hình lộ trình trong phiên. |
| BR-38 | Định vị một mục không tự thay đổi lựa chọn hoặc đăng ký. |
| BR-39 | Định vị mục ngoài kết quả: báo rõ và làm nổi bật tạm thời, không tự xóa điều kiện lọc hoặc cho chọn mới. |
| BR-40 | Điều chỉnh góc nhìn theo kích thước màn hình mới và giới hạn pan/zoom. |

### 7.6. Quy tắc bổ sung cho P0

| ID | Business Rule |
| --- | --- |
| BR-41 | Guest Visitor mở ứng dụng trực tiếp, không yêu cầu tài khoản hoặc thông tin cá nhân. |
| BR-42 | Yêu thích là tập ID độc lập; có thể đánh dấu/bỏ đánh dấu địa điểm nghiệp vụ hoặc tiện ích đã có thông tin. |
| BR-43 | Một ID không thể xuất hiện hai lần trong tập yêu thích; bỏ yêu thích không hủy đăng ký. |
| BR-44 | My Space hiển thị danh sách yêu thích và đăng ký đang hiệu lực (REGISTERED) của cùng phiên khách; mỗi danh sách có trạng thái rỗng. |
| BR-45 | Hủy đăng ký chỉ thực hiện khi trạng thái là REGISTERED; hủy lặp khi NONE hoặc CANCELLED không hoàn thêm suất. |
| BR-46 | Sau hủy, lưu CANCELLED; không tự thêm ID vào tập lựa chọn; trạng thái hiển thị Canvas được tính lại theo mở/đóng và số suất. |
| BR-47 | Nếu đối tượng đang chọn trở thành không khả dụng, loại ID khỏi tập chọn và thông báo; không tự xóa yêu thích/đăng ký. |
| BR-48 | Tìm theo tên hoặc mã, không phân biệt hoa/thường; bỏ khoảng trắng thừa ở hai đầu; không bắt buộc tìm gần đúng. |
| BR-49 | Số kết quả là số ID tương tác khớp đồng thời truy vấn và bộ lọc, không đếm thành phần nền hoặc tuyến đường. |
| BR-50 | Hồ sơ doanh nghiệp và ảnh là dữ liệu cục bộ; thiếu ảnh dùng placeholder, không làm lỗi màn hình. |
| BR-51 | Tiện ích không tham gia đăng ký hoặc sức chứa; có thể xem, yêu thích và dẫn đường nếu có điểm tiếp cận hợp lệ. |
| BR-52 | Nguồn/đích dẫn đường phải ánh xạ tới nút hoặc cạnh đi bộ hợp lệ; chọn thủ công, không dùng GPS. |
| BR-53 | Đồ thị lối đi chỉ chứa cạnh có thể đi qua và trọng số không âm; điểm tiếp cận không nằm xuyên vật cản. |
| BR-54 | Tuyến giữa hai điểm tối thiểu hóa tổng trọng số trên đồ thị; không có đường phải thông báo. |
| BR-55 | Lộ trình nhiều điểm nối các chặng ngắn nhất theo đúng thứ tự khách chọn; không tối ưu hoán vị điểm dừng. |
| BR-56 | Điểm dừng trùng liên tiếp được gộp; nguồn trùng đích không tạo đường giả; người dùng có thể xóa/đổi thứ tự điểm dừng. |
| BR-57 | Nếu một chặng không khả thi, không công bố tuyến hoàn chỉnh; hiển thị chặng lỗi và cho sửa danh sách. |
| BR-58 | Lọc/tìm kiếm không đổi tính đi được của đồ thị; tuyến vẫn hiển thị qua lối đi hợp lệ. |
| BR-59 | Thay nguồn/đích hoặc danh sách điểm dừng phải tính lại tuyến; xóa lộ trình không xóa yêu thích/đăng ký. |
| BR-60 | Dữ liệu khách được giữ trong phiên và qua xoay màn hình; lưu bền qua lần khởi chạy khác thuộc SYS-10 (P1) cho đến khi được nâng ưu tiên. |
| BR-61 | Logo/ảnh, dữ liệu sự kiện và đồ thị có thể dùng khi không có Internet; không đồng bộ máy chủ. |
| BR-62 | Trạng thái mở/đóng giả lập độc lập với bộ lọc; sức chứa là số suất mô phỏng, không phản ánh sức chứa thật của sự kiện. |
| BR-63 | Không có tính năng định tuyến khẩn cấp hoặc xác nhận an toàn lối thoát; tuyến chỉ mô phỏng đường tham quan trên dữ liệu có sẵn. |

### 7.7. Quy tắc trạng thái hủy đăng ký (P0)

| ID | Business Rule |
| --- | --- |
| BR-64 | Registration Status độc lập với Availability, Selection, Favorite và Focus; gồm NONE, REGISTERED, CANCELLED. |
| BR-65 | Hủy thành công chuyển REGISTERED sang CANCELLED; không xóa dấu vết trạng thái trong phiên hiện tại. |
| BR-66 | Chuyển REGISTERED sang CANCELLED hoàn trả đúng một suất; tính số suất từ trạng thái đăng ký để tránh cập nhật trùng. |
| BR-67 | Không cho hủy lại khi trạng thái là CANCELLED hoặc NONE; hủy hộp thoại không chuyển trạng thái. |
| BR-68 | Cho phép chuyển CANCELLED sang REGISTERED nếu đối tượng mở, còn suất và hỗ trợ đăng ký; đăng ký lại tiêu thụ đúng một suất. |
| BR-69 | Hủy hoặc đăng ký lại không làm thay đổi yêu thích; hủy không tự chọn lại địa điểm. |
| BR-70 | CANCELLED là trạng thái đăng ký cá nhân, không phải trạng thái khả dụng. Canvas tiếp tục hiển thị theo khả dụng/lựa chọn; Bottom Sheet hiển thị nhãn Đã hủy đăng ký. |
| BR-71 | Danh sách Đã đăng ký chỉ chứa REGISTERED; CANCELLED được giữ trong phiên, kể cả khi xoay/chuyển màn hình. Lịch sử nhiều lần đăng ký/hủy và lưu bền thuộc P1. |

## 8. State Model

### 8.1. Trạng thái nghiệp vụ

- AVAILABLE: đối tượng có thể đăng ký, đang mở và còn suất.
- UNAVAILABLE: đối tượng có thể đăng ký nhưng đóng hoặc hết suất.
- NOT_APPLICABLE: tiện ích không áp dụng nghiệp vụ đăng ký; hiển thị bằng ký hiệu loại tiện ích riêng.

Đề xuất duy trì `initialAvailableSlots` (số suất khả dụng ban đầu) và `registrationStatusById` làm nguồn sự thật duy nhất cho đăng ký. `registeredIds` được suy ra từ các ID có trạng thái REGISTERED, không duy trì như một nguồn dữ liệu độc lập có thể ghi riêng. Với mỗi đối tượng nghiệp vụ:

```text
remainingSlots = initialAvailableSlots - (registrationStatus == REGISTERED ? 1 : 0)
```

NONE và CANCELLED không chiếm suất. Đăng ký/hủy là thao tác cập nhật trạng thái nhất quán; không giảm/hoàn suất thêm bằng một biến đếm riêng. Không có cập nhật sức chứa từ máy chủ trong P0. Tiện ích có Availability NOT_APPLICABLE và không tham gia nghiệp vụ đăng ký.

### 8.2. Các nhóm trạng thái độc lập

| Nhóm | State | Ý nghĩa |
|---|---|---|
| Registration | NONE | Chưa đăng ký trong phiên hiện tại; mặc định nếu chưa có bản ghi |
| Registration | REGISTERED | Đã đăng ký, đang chiếm một suất |
| Registration | CANCELLED | Đã hủy đăng ký, không chiếm suất; có thể đăng ký lại |
| Selection | UNSELECTED | Không thuộc selectedIds |
| Selection | SELECTED | Thuộc selectedIds |
| Favorite | NOT_FAVORITED | Không thuộc favoriteIds |
| Favorite | FAVORITED | Thuộc favoriteIds |
| Focus | UNFOCUSED | Không phải đối tượng đang xem/làm nổi bật |
| Focus | FOCUSED | Đang xem thông tin hoặc được làm nổi bật |

`selectedIds` và tập `registeredIds` suy ra không giao nhau. Đối tượng CANCELLED có thể được chọn lại nếu đủ điều kiện, nhưng không tự động được chọn sau hủy. `favoriteIds` độc lập với lựa chọn và đăng ký. Kết quả lọc, focus, viewport và route là trạng thái hiển thị, không ghi đè trạng thái nghiệp vụ.

### 8.3. Trạng thái hiển thị

Ưu tiên trạng thái chính trên Canvas đối với đối tượng nghiệp vụ: REGISTERED → UNAVAILABLE → SELECTED → AVAILABLE. CANCELLED không phải màu nền/trạng thái chính riêng trên Canvas; sau hủy, đối tượng hiển thị AVAILABLE hoặc UNAVAILABLE theo khả dụng thực tế (hoặc SELECTED nếu người dùng chọn lại sau đó). Ký hiệu yêu thích và focus được vẽ bổ sung, không thay màu/trạng thái chính. Đối tượng ngoài kết quả được làm mờ, trừ làm nổi bật tạm thời theo BR-39. Tuyến và điểm dừng được vẽ phân biệt với đối tượng; không ảnh hưởng hit-testing. Legend giải thích đầy đủ các ký hiệu, tối thiểu bốn trạng thái trực quan chính theo phương án dự án.

| Vị trí | Xử lý CANCELLED |
|---|---|
| Canvas | Hiển thị theo khả dụng và lựa chọn; không đánh dấu đỏ cả địa điểm vì khách đã hủy |
| Bottom Sheet | Hiển thị nhãn Đã hủy đăng ký, số suất hiện tại và nút Đăng ký lại khi đủ điều kiện |
| My Space – Đã đăng ký | Không hiển thị mục CANCELLED trong danh sách đang hiệu lực |
| My Space – Yêu thích | Giữ mục nếu đã yêu thích, không phụ thuộc trạng thái đăng ký |
| Lịch sử đăng ký/hủy | Không triển khai màn hình lịch sử trong P0; thuộc P1 |

### 8.4. State Transition

#### 8.4.1. Registration Status

| Current | Event | Condition | Next | Số suất còn lại |
|---|---|---|---|---|
| NONE | Confirm Registration | Đủ điều kiện | REGISTERED | Giảm 1 |
| REGISTERED | Confirm Cancellation | Có đăng ký đang hiệu lực | CANCELLED | Tăng 1 |
| CANCELLED | Confirm Registration | Đủ điều kiện đăng ký lại | REGISTERED | Giảm 1 |
| NONE / CANCELLED | Confirm Cancellation | Không có đăng ký đang hiệu lực | Giữ nguyên | Không đổi |
| REGISTERED | Confirm Registration | Đăng ký trùng | REGISTERED | Không đổi |
| NONE / CANCELLED | Confirm Registration | Không khả dụng | Giữ nguyên | Không đổi |
| Bất kỳ | Dismiss Confirmation | Hủy hộp thoại | Giữ nguyên | Không đổi |
| Bất kỳ | Rotate / Filter / Reset / Toggle Favorite | Thao tác không phải đăng ký | Giữ nguyên | Không đổi |

```mermaid
stateDiagram-v2
    [*] --> NONE
    NONE --> REGISTERED: Xac nhan dang ky hop le
    REGISTERED --> CANCELLED: Xac nhan huy
    CANCELLED --> REGISTERED: Dang ky lai hop le
```

#### 8.4.2. Selection, Availability và hiển thị

| Current (hiển thị) | Event | Condition | Next (hiển thị) |
|---|---|---|---|
| Available | Tap | Đủ điều kiện, kể cả Registration CANCELLED | Selected |
| Selected | Tap / Remove | Bỏ chọn | Available |
| Selected hoặc Available | Confirm Registration | Một đối tượng hợp lệ | Registered; xóa khỏi selectedIds |
| Selected | Dismiss Registration Confirmation | Hủy hộp thoại | Selected |
| Registered | Confirm Cancellation | Có đăng ký của khách | Available nếu mở/còn suất; nếu không, Unavailable. Registration Status là CANCELLED |
| Registered | Dismiss Cancellation Confirmation | Hủy hộp thoại | Registered |
| Selected | Availability Invalidated | Đóng hoặc hết suất | Unavailable; xóa khỏi selectedIds |
| Available | Availability Invalidated | Đóng hoặc hết suất | Unavailable |
| Unavailable | Availability Restored | Mở và còn suất | Available |
| Registered | Availability Changed | Đang có đăng ký | Registered; hiển thị khả dụng riêng |
| Bất kỳ | Toggle Favorite | Địa điểm có thông tin | Không đổi trạng thái chính; đảo cờ yêu thích |
| Bất kỳ | Focus / Filter / Reset | Thao tác hiển thị | Không đổi trạng thái nghiệp vụ |

#### 8.4.3. Ví dụ kiểm chứng

| Thao tác với M-001 (ban đầu còn 10 suất) | Registration Status | Selection | Số suất |
|---|---|---|---:|
| Mở ứng dụng | NONE | UNSELECTED | 10 |
| Chọn đối tượng | NONE | SELECTED | 10 |
| Xác nhận đăng ký | REGISTERED | UNSELECTED | 9 |
| Xác nhận hủy | CANCELLED | UNSELECTED | 10 |
| Yêu cầu hủy lần nữa | CANCELLED | UNSELECTED | 10 |
| Xác nhận đăng ký lại khi đủ điều kiện | REGISTERED | UNSELECTED | 9 |

Nếu đã yêu thích M-001, cờ FAVORITED không đổi trong toàn bộ luồng trên.

### 8.5. Mô hình Guest-first và vòng đời dữ liệu

| Nhóm dữ liệu | Vòng đời P0 |
|---|---|
| Dữ liệu sự kiện, logo/ảnh, đồ thị | Đóng gói cục bộ; tải lại khi khởi chạy |
| Yêu thích, Registration Status (kể cả CANCELLED) và suất còn lại suy ra | Dùng chung trong phiên; giữ khi xoay và khi chuyển Explore/Routes/My Space |
| Lựa chọn, bộ lọc, focus, góc nhìn và lộ trình | Giữ trong phiên; điều chỉnh viewport khi đổi kích thước |
| Lưu bền sau khi tiến trình kết thúc | Chưa cam kết trong P0; SYS-10 thuộc P1 |

Đề xuất kỹ thuật: state holder/ViewModel chia sẻ cấp ứng dụng hoặc cấp luồng sự kiện, không tạo state riêng rời rạc cho từng tab. Cơ chế cụ thể chốt ở task kiến trúc. Không cần tài khoản để lưu dữ liệu cục bộ; nếu SYS-10 được nâng ưu tiên sau này, có thể dùng DataStore hoặc giải pháp tương đương cho ID yêu thích và đăng ký mà không cần backend. Với P0 hiện tại, giao diện cần nói rõ đăng ký là giả lập và dữ liệu cá nhân chỉ được bảo đảm trong phiên.

## 9. Minimum Viable Product & Feature Catalogue

### 9.1. Quy ước phạm vi

- **P0 – Current Scope:** 49 đầu mục triển khai hiện tại. Trong đó 33 đầu mục thuộc phương án đáp ứng đề thi (Core), 16 đầu mục bổ sung theo quyết định sản phẩm (Extension). Core không đồng nghĩa mọi chi tiết đều được đề yêu cầu nguyên văn (ví dụ 200 đối tượng, chọn nhiều mục).
- **P1 – Future Scope:** 53 đầu mục phát triển dài hạn; hợp nhất toàn bộ mức ưu tiên mở rộng trước đây. Không cam kết triển khai trong bài thi.
- ID giữ nguyên để truy vết. Không tạo thêm ID chức năng ngoài 102 đầu mục đã duyệt.
- Yêu cầu nộp bài DEL-01–DEL-09 được quản lý riêng và vẫn bắt buộc.

### 9.2. Map Exploration – Khám phá bản đồ

| ID | Chức năng / Yêu cầu kỹ thuật | Phạm vi |
| --- | --- | --- |
| MAP-01 | Hiển thị sơ đồ trên một Canvas duy nhất | P0 – Core |
| MAP-02 | Hiển thị 200 đối tượng tương tác nghiệp vụ | P0 – Core |
| MAP-03 | Hiển thị phân khu, lối đi và nhãn | P0 – Core |
| MAP-04 | Hiển thị gian hàng, phòng họp, hội trường | P0 – Core |
| MAP-05 | Di chuyển bản đồ có giới hạn biên | P0 – Core |
| MAP-06 | Phóng to/thu nhỏ quanh tâm hai ngón tay, có giới hạn | P0 – Core |
| MAP-07 | Hit-testing chính xác sau Pan/Zoom và gần biên | P0 – Core |
| MAP-08 | Hiển thị bảng chú thích | P0 – Core |
| MAP-09 | Reset View bằng animation | P0 – Core |
| MAP-11 | Hiển thị nhà vệ sinh, lối thoát, quầy hỗ trợ | P0 – Extension |
| MAP-10 | Hiển thị Mini Map | P1 |
| MAP-12 | Bản đồ nhiều tầng | P1 |
| MAP-13 | Bản đồ nhiều tòa nhà | P1 |
| MAP-14 | Bản đồ 3D | P1 |

### 9.3. Search & Discovery – Tìm kiếm và bộ lọc

| ID | Chức năng / Yêu cầu kỹ thuật | Phạm vi |
| --- | --- | --- |
| SRC-01 | Lọc đối tượng theo tiêu chí | P0 – Core |
| SRC-02 | Hiển thị điều kiện lọc hiện tại | P0 – Core |
| SRC-03 | Xóa điều kiện lọc | P0 – Core |
| SRC-04 | Thông báo khi không có kết quả | P0 – Core |
| SRC-05 | Tìm kiếm theo tên hoặc mã đối tượng | P0 – Extension |
| SRC-06 | Kết hợp nhiều tiêu chí lọc | P0 – Extension |
| SRC-07 | Hiển thị số lượng kết quả | P0 – Extension |
| SRC-08 | Tìm kiếm gần đúng, xử lý lỗi chính tả | P1 |
| SRC-09 | Lưu lịch sử tìm kiếm | P1 |
| SRC-10 | Gợi ý gian hàng theo sở thích | P1 |

### 9.4. Place Information – Thông tin địa điểm

| ID | Chức năng / Yêu cầu kỹ thuật | Phạm vi |
| --- | --- | --- |
| PLC-01 | Xem thông tin tóm tắt đối tượng | P0 – Core |
| PLC-02 | Xem thông tin chi tiết đối tượng | P0 – Core |
| PLC-03 | Xem trạng thái đối tượng | P0 – Core |
| PLC-04 | Thu gọn và mở rộng Bottom Sheet | P0 – Core |
| PLC-05 | Cuộn nội dung chi tiết, giữ vùng tương tác bản đồ | P0 – Core |
| PLC-06 | Hiển thị logo và ảnh đại diện | P0 – Extension |
| PLC-07 | Xem hồ sơ doanh nghiệp triển lãm | P0 – Extension |
| PLC-08 | Xem website và thông tin liên hệ | P1 |
| PLC-09 | Xem danh mục sản phẩm, dịch vụ | P1 |
| PLC-10 | Xem thư viện ảnh và video | P1 |
| PLC-11 | Đặt lịch gặp doanh nghiệp | P1 |

### 9.5. Selection & Registration – Lựa chọn và đăng ký

| ID | Chức năng / Yêu cầu kỹ thuật | Phạm vi |
| --- | --- | --- |
| REG-01 | Chọn đối tượng trên bản đồ | P0 – Core |
| REG-02 | Bỏ chọn và khôi phục trạng thái trước đó | P0 – Core |
| REG-03 | Phản hồi trực quan khi lựa chọn | P0 – Core |
| REG-04 | Xem danh sách đối tượng đã chọn | P0 – Core |
| REG-05 | Xóa từng mục khỏi danh sách lựa chọn | P0 – Core |
| REG-06 | Đồng bộ hai chiều Canvas và Bottom Sheet | P0 – Core |
| REG-07 | Đăng ký tham dự mẫu | P0 – Core |
| REG-08 | Kiểm tra suất tham dự còn lại | P0 – Extension |
| REG-10 | Đánh dấu và bỏ đánh dấu địa điểm yêu thích | P0 – Extension |
| REG-12 | Hủy đăng ký tham dự (CANCELLED, đăng ký lại nếu đủ điều kiện) | P0 – Extension |
| REG-09 | Xác nhận đăng ký nhiều hoạt động cùng lúc | P1 |
| REG-11 | Quản lý hoạt động đã đăng ký nâng cao | P1 |
| REG-13 | Đăng ký bằng tài khoản thật | P1 |
| REG-14 | Vé điện tử và QR Check-in | P1 |
| REG-15 | Thanh toán trực tuyến | P1 |

### 9.6. Navigation & Wayfinding – Định vị và dẫn đường

| ID | Chức năng / Yêu cầu kỹ thuật | Phạm vi |
| --- | --- | --- |
| NAV-01 | Làm nổi bật đối tượng từ Bottom Sheet | P0 – Core |
| NAV-02 | Tự động di chuyển góc nhìn đến đối tượng | P0 – Extension |
| NAV-03 | Xác định điểm xuất phát thủ công | P0 – Extension |
| NAV-04 | Tìm đường đi ngắn nhất | P0 – Extension |
| NAV-05 | Hiển thị tuyến đường trên Canvas | P0 – Extension |
| NAV-07 | Lập lộ trình qua nhiều gian hàng | P0 – Extension |
| NAV-06 | Ước tính khoảng cách và thời gian di chuyển | P1 |
| NAV-08 | Tìm tuyến đường hỗ trợ người khuyết tật | P1 |
| NAV-09 | Xác định vị trí bằng QR Code | P1 |
| NAV-10 | Định vị trong nhà theo thời gian thực | P1 |
| NAV-11 | Dẫn đường giữa nhiều tầng | P1 |
| NAV-12 | Dẫn đường bằng công nghệ AR | P1 |

### 9.7. Event Agenda – Lịch trình sự kiện

| ID | Chức năng / Yêu cầu kỹ thuật | Phạm vi |
| --- | --- | --- |
| EVT-01 | Xem danh sách hoạt động | P1 |
| EVT-02 | Xem lịch trình theo ngày và giờ | P1 |
| EVT-03 | Xem thông tin diễn giả | P1 |
| EVT-04 | Xem vị trí tổ chức hoạt động trên bản đồ | P1 |
| EVT-05 | Xây dựng lịch tham dự cá nhân | P1 |
| EVT-06 | Kiểm tra trùng lịch tham dự | P1 |
| EVT-07 | Nhắc nhở trước giờ hoạt động | P1 |
| EVT-08 | Đồng bộ với lịch điện thoại | P1 |
| EVT-09 | Nhận thông báo thay đổi lịch trực tiếp | P1 |
| EVT-10 | Gợi ý hoạt động theo sở thích | P1 |

### 9.8. My Space – Không gian cá nhân

| ID | Chức năng / Yêu cầu kỹ thuật | Phạm vi |
| --- | --- | --- |
| MY-01 | Xem danh sách địa điểm yêu thích | P0 – Extension |
| MY-02 | Xem danh sách hoạt động đã đăng ký | P0 – Extension |
| MY-03 | Quản lý và lưu lịch trình tham quan cá nhân | P1 |
| MY-04 | Xem lịch sử tham dự, đăng ký/hủy | P1 |
| MY-05 | Ghi chú cá nhân về gian hàng | P1 |
| MY-06 | Chia sẻ lịch trình với người khác | P1 |
| MY-07 | Quản lý hồ sơ cá nhân | P1 |
| MY-08 | Đồng bộ dữ liệu giữa nhiều thiết bị | P1 |

### 9.9. System & Experience – Hệ thống và trải nghiệm

| ID | Chức năng / Yêu cầu kỹ thuật | Phạm vi |
| --- | --- | --- |
| SYS-01 | Quản lý dữ liệu độc lập Canvas | P0 – Core |
| SYS-02 | Quản lý trạng thái thống nhất, nhất quán khi lọc và Reset | P0 – Core |
| SYS-03 | Chuyển đổi tọa độ Screen và World | P0 – Core |
| SYS-04 | Tối ưu tài nguyên đồ họa và hiệu năng Canvas | P0 – Core |
| SYS-05 | Hỗ trợ giao diện ngang và dọc | P0 – Core |
| SYS-06 | Bảo toàn trạng thái khi xoay màn hình | P0 – Core |
| SYS-07 | Sử dụng Mock Data cục bộ | P0 – Core |
| SYS-08 | Hỗ trợ Dark Mode | P1 |
| SYS-09 | Hỗ trợ đa ngôn ngữ | P1 |
| SYS-10 | Lưu trữ dữ liệu cá nhân trên thiết bị | P1 |
| SYS-11 | Tải và đồng bộ bản đồ để sử dụng offline | P1 |
| SYS-12 | Tích hợp Backend và API | P1 |
| SYS-13 | Cập nhật dữ liệu thời gian thực | P1 |

### 9.10. Event Management – Quản lý triển lãm

| ID | Chức năng / Yêu cầu kỹ thuật | Phạm vi |
| --- | --- | --- |
| ADM-01 | Quản lý sự kiện | P1 |
| ADM-02 | Thiết kế và chỉnh sửa sơ đồ | P1 |
| ADM-03 | Quản lý gian hàng, phòng họp, hội trường | P1 |
| ADM-04 | Quản lý đơn vị triển lãm | P1 |
| ADM-05 | Quản lý đăng ký tham dự | P1 |
| ADM-06 | Thống kê khách tham dự | P1 |
| ADM-07 | Phân tích mật độ và hành vi bằng Heatmap | P1 |
| ADM-08 | Quản lý nhà tài trợ | P1 |
| ADM-09 | Cho thuê và đặt mua gian hàng | P1 |

### 9.11. Thống kê phạm vi

| Nhóm | P0 | P1 | Tổng |
| --- | --- | --- | --- |
| MAP | 10 | 4 | 14 |
| SRC | 7 | 3 | 10 |
| PLC | 7 | 4 | 11 |
| REG | 10 | 5 | 15 |
| NAV | 6 | 6 | 12 |
| EVT | 0 | 10 | 10 |
| MY | 2 | 6 | 8 |
| SYS | 7 | 6 | 13 |
| ADM | 0 | 9 | 9 |
| Tổng | 49 | 53 | 102 |

### 9.12. Phạm vi giao diện và điều hướng

| Màn hình | Vai trò P0 |
|---|---|
| Explore (mặc định) | Canvas, Search, Filter, Legend, Reset, Bottom Sheet, lựa chọn, thông tin, đăng ký/hủy/yêu thích |
| Routes | Chọn nguồn/đích, thêm/xóa/sắp thứ tự điểm dừng, tìm đường và xem tuyến trên Canvas dùng lại |
| My Space | Hai danh sách yêu thích và đã đăng ký; định vị, bỏ yêu thích, hủy đăng ký |

Không tạo màn hình đăng nhập, đăng ký tài khoản, Agenda, Admin hay tab rỗng cho P1. Điều hướng và cách bố trí chi tiết sẽ được thiết kế trong task UI/UX; ba nhóm màn hình là phạm vi trải nghiệm, không ràng buộc phải dùng ba Activity.

### 9.13. Out of Scope (P1)

Toàn bộ 53 đầu mục P1 tại danh mục trên nằm ngoài phiên bản hiện tại. Đặc biệt: đăng ký hàng loạt, lịch trình theo giờ và kiểm tra trùng lịch, tài khoản/hồ sơ thực, lưu bền dữ liệu cá nhân, đồng bộ nhiều thiết bị, API/backend, vé điện tử, thanh toán, định vị trong nhà thời gian thực, bản đồ nhiều tầng/3D và quản trị sự kiện. Không đưa các mục này vào luồng bắt buộc P0.

### 9.14. Yêu cầu nộp bài (không tính trong 102 đầu mục)

| ID | Yêu cầu |
|---|---|
| DEL-01 | Dự án biên dịch và chạy được |
| DEL-02 | Cấu trúc dự án, tên lớp/biến rõ ràng; không nộp tệp sinh tự động hoặc không cần thiết |
| DEL-03 | Repository có thể truy cập |
| DEL-04 | Lịch sử 05–07 commit có ý nghĩa theo đề; mục tiêu dự án ít nhất 07 commit thực tế phân bổ trong thời gian thực hiện |
| DEL-05 | Video 01–05 phút, truy cập được, thể hiện đầy đủ Pan/Zoom, chọn/bỏ chọn, lọc/tìm kiếm, Bottom Sheet, đồng bộ, Reset và xoay màn hình |
| DEL-06 | README đầy đủ mô tả, cách chạy, kiến trúc, dữ liệu, công thức tọa độ, hit-testing, state, tối ưu, link video |
| DEL-07 | Nhật ký AI Agent trong README: Agent, nhiệm vụ, mã hỗ trợ, hạn chế, kiểm tra và điều chỉnh |
| DEL-08 | Kiểm tra luồng chính và trường hợp biên; không có lỗi nghiêm trọng |
| DEL-09 | Sinh viên hiểu, kiểm tra, điều chỉnh và chịu trách nhiệm về mã; tuân thủ quy định học thuật |

## 10. Assumptions & Implementation Priorities

- Một sự kiện giả lập, một tầng, một khách không có tài khoản, không cần Internet.
- 200 đối tượng nghiệp vụ, tiện ích bổ sung không vượt giới hạn tổng tương tác 250; số lượng và vị trí cụ thể chốt ở task bố cục.
- Sức chứa là số suất tham dự/trải nghiệm mô phỏng; không có giao dịch thật hay tranh chấp suất giữa nhiều khách.
- P0 cho phép chọn nhiều mục nhưng đăng ký/hủy từng mục. Đồ thị và đường đi là dữ liệu giả lập; lộ trình nhiều điểm theo thứ tự chọn, không tối ưu toàn cục.
- Yêu thích và trạng thái đăng ký (NONE/REGISTERED/CANCELLED) tồn tại trong phiên, kể cả xoay màn hình. Lưu bền sau khi tiến trình kết thúc chưa thuộc phạm vi đã chốt (SYS-10 vẫn P1).
- Định hướng triển khai trong 7 ngày là mục tiêu đề thi, không phải khẳng định 49 đầu mục chắc chắn hoàn thành. 16 đầu mục P0 mở rộng làm tăng độ phức tạp, nhất là dẫn đường.
- Thứ tự triển khai: (1) Canvas, dữ liệu, tọa độ, pan/zoom/hit-testing; (2) trạng thái, lọc, Bottom Sheet, đăng ký và xoay; (3) tìm kiếm, hồ sơ, yêu thích/hủy/My Space; (4) đồ thị và tuyến nhiều điểm; (5) kiểm thử, tài liệu, video. Tất cả 49 đầu mục vẫn là P0; thứ tự này chỉ để bảo vệ tiến độ và điểm thi.
- Không tạo chức năng P1 giả, màn hình trống hoặc module rỗng. Thiết kế dữ liệu tách lớp để có thể mở rộng về sau.

## 11. Acceptance Criteria

### 11.1. Nghiệm thu tài liệu T03

| ID | Tiêu chí nghiệm thu T03 |
| --- | --- |
| AC-01 | Xác định rõ Guest Visitor, hành trình và giá trị sản phẩm. |
| AC-02 | User Stories truy vết FR T02 hoặc ID chức năng đã duyệt. |
| AC-03 | Use Cases mô tả luồng chính và ngoại lệ cho nghiệp vụ cốt lõi và mở rộng P0. |
| AC-04 | 200 đối tượng nghiệp vụ; tiện ích và nền được phân biệt rõ. |
| AC-05 | Quy tắc chọn, đăng ký từng mục, hủy, sức chứa và yêu thích không mâu thuẫn. |
| AC-06 | Tách trạng thái nghiệp vụ, lựa chọn, đăng ký (NONE/REGISTERED/CANCELLED), yêu thích, focus và route; xác định rõ cách hiển thị sau hủy. |
| AC-07 | Quy tắc tìm/lọc, Reset và xoay giữ dữ liệu đúng vòng đời. |
| AC-08 | 49 P0 gồm 33 Core và 16 Extension; có đầy đủ yêu cầu nộp bài. |
| AC-09 | 53 P1 nằm dưới P0 theo từng nhóm; không lẫn vào phạm vi hiện tại. |
| AC-10 | Không yêu cầu đăng nhập; rủi ro tiến độ và giả định được ghi rõ. |
| AC-11 | Quy tắc tìm đường và nhiều điểm dừng xác định nguồn, đích, điều kiện lỗi, giới hạn. |
| AC-12 | Tài liệu được người dùng rà soát, lưu Git và nghiệm thu trước T04. |

### 11.2. Tiêu chí kiểm chứng sản phẩm P0 (chưa phải kết quả kiểm thử)

| ID | Phạm vi | Kịch bản kiểm chứng |
| --- | --- | --- |
| AT-01 | MAP-01–04, MAP-11 | Đếm 200 đối tượng nghiệp vụ và tiện ích; tổng tương tác 150–250; kiểm tra một Canvas, phân khu/nhãn/lối đi và ký hiệu tiện ích. |
| AT-02 | MAP-05–07, SYS-03 | Pan không kéo mất toàn bộ sơ đồ; zoom đúng tâm và giới hạn; hit-test ở gần biên và nhiều Scale/Offset. |
| AT-03 | MAP-08–09, SYS-02 | Legend đầy đủ; Reset có animation và không xóa dữ liệu tương tác. |
| AT-04 | SRC-01–07 | Tìm tên/mã, AND/OR nhiều nhóm, đếm kết quả, thông báo rỗng và xóa điều kiện; giữ các lựa chọn ngoài bộ lọc. |
| AT-05 | PLC-01–07 | Xem tóm tắt/chi tiết, cuộn sheet, còn vùng bản đồ, hồ sơ/logo/ảnh và placeholder khi thiếu. |
| AT-06 | REG-01–06 | Chọn nhiều, bỏ chọn và xóa từng mục; không trùng; Canvas/Sheet đồng bộ; không nhận nhầm gesture. |
| AT-07 | REG-07–08, REG-12 | Đăng ký từ NONE sang REGISTERED giảm một suất; chặn hết suất/trùng; hủy sang CANCELLED hoàn đúng một suất; hủy lặp không hoàn thêm; hủy hộp thoại giữ REGISTERED; đăng ký lại hợp lệ từ CANCELLED giảm một suất. |
| AT-08 | REG-10, MY-01–02 | Yêu thích độc lập đăng ký; xem hai danh sách, trạng thái rỗng, bỏ yêu thích/hủy/định vị; mục CANCELLED biến mất khỏi Đã đăng ký nhưng giữ yêu thích và nhãn hủy trong Bottom Sheet; hoạt động không đăng nhập. |
| AT-09 | NAV-01–05 | Focus và đưa viewport đến đích; chọn nguồn thủ công; đường ngắn nhất trên đồ thị kiểm thử có kết quả đã biết; không xuyên vật cản; báo lỗi nếu không có đường. |
| AT-10 | NAV-07 | Nhiều điểm dừng đúng thứ tự; đổi thứ tự, xóa, tính lại; xử lý điểm trùng và chặng không liên thông. |
| AT-11 | SYS-01–02, SYS-04–07 | Review phân lớp, tái sử dụng tài nguyên, redraw hợp lý; thao tác mượt; chạy offline; xoay và chuyển màn hình không mất trạng thái trong phiên, kể cả CANCELLED và số suất đã hoàn. |
| AT-12 | DEL-01–09 | Build/chạy thử, rà soát repo/Git/README/AI log, video và quyền truy cập; kiểm tra các trường hợp biên. |
| AT-13 | REG-07–08, REG-12; BR-64–71 | Kiểm thử hủy khi địa điểm đóng: CANCELLED nhưng Canvas vẫn Unavailable, không tự chọn lại; đăng ký lại bị từ chối cho đến khi khả dụng. Kiểm tra giữ CANCELLED qua xoay và Reset; số suất không âm hoặc vượt ban đầu. |

## 12. References

- `De_thi_giua_ky_CNTN2024.pdf`, trang 1–5: nội dung đề, yêu cầu chức năng/kỹ thuật, hồ sơ và thang điểm.
- `docs/planning/01-topic-selection.md`.
- `docs/planning/02-requirements.md`.
- T03 v1.0.0 và danh sách chức năng Revision 2 đã được người dùng chốt.
- Trello T03: https://trello.com/c/FzZsaSLI/3-t03-product-scope-business-rules.
