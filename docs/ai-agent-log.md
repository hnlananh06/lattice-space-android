# Nhật ký sử dụng AI Agent

Nhật ký ghi nhận công việc thực tế, không ghi trước kết quả kiểm thử hoặc mã chưa được sinh.

| Task | AI Agent | Nhiệm vụ | Kết quả / tệp | Lỗi hoặc hạn chế | Cách kiểm tra và điều chỉnh |
| --- | --- | --- | --- | --- | --- |
| T01 | ChatGPT | Chuẩn bị tài liệu repository | README, CONTRIBUTING, tài liệu T01, mẫu PR, cấu hình Git/editor | Chưa có thao tác tạo repository trực tiếp; chưa có mã Android | Kiểm tra bộ tệp và liên kết nội bộ; chờ chủ dự án review và nghiệm thu |

## T02 – Requirement Analysis

| Thuộc tính | Nội dung |
|---|---|
| Ngày | 27/11/2026 |
| AI Agent | ChatGPT |
| Task | T02 – Requirement Analysis |
| Nhiệm vụ | Phân tích đề thi, định danh yêu cầu, xây dựng tiêu chí nghiệm thu và ma trận truy vết |
| Nguồn đầu vào | De_thi_giua_ky_CNTN2024.pdf |
| Tệp được hỗ trợ | docs/planning/02-requirements.md |
| Phương pháp kiểm chứng | Đối chiếu các yêu cầu với từng mục trong đề thi |

## T05 – Application Architecture

| **Thuộc tính** | **Nội dung** |
|---|---|
| Ngày | 27/11/2026 |
| AI Agent | ChatGPT |
| Task | T05 – Application Architecture |
| Nhiệm vụ | Phân tích các mô hình kiến trúc, thiết kế kiến trúc MVVM kết hợp Layered Architecture và UDF, xác định luồng dữ liệu, trách nhiệm các lớp, cấu trúc thư mục, cơ chế quản lý trạng thái và tiêu chuẩn hiệu năng, độ ổn định |
| Nguồn đầu vào | `De_thi_giua_ky_CNTN2024.pdf`, `02-requirements.md`, `03-product-scope.md`, `04-technology-stack.md` |
| Tệp được hỗ trợ | `docs/architecture/05-architecture.md` |
| Phương pháp kiểm chứng | Đối chiếu kiến trúc với yêu cầu đề thi, phạm vi chức năng, quy tắc nghiệp vụ và bộ công nghệ đã chốt; rà soát luồng dữ liệu, sự phụ thuộc giữa các tầng, tính nhất quán trạng thái và khả năng đáp ứng yêu cầu hiệu năng, độ ổn định ở cấp độ thiết kế. Chưa kiểm thử trên ứng dụng thực tế. |

## T06 – UI/UX & Brand Design

| **Thuộc tính** | **Nội dung** |
|---|---|
| Ngày | 28/11/2026 |
| AI Agent | ChatGPT |
| Task | T06 – UI/UX & Brand Design |
| Nhiệm vụ | Hỗ trợ thiết kế nhận diện thương hiệu Lattice Space, xây dựng Design System, Information Architecture, thiết kế giao diện và luồng tương tác, xác định Design Tokens, Business Rules, bố cục Portrait và Landscape; xây dựng prototype tương tác, 24 wireframe minh họa và tài liệu đặc tả thiết kế. |
| Nguồn đầu vào | `De_thi_giua_ky_CNTN2024.pdf`, `02-requirements.md`, `03-product-scope.md`, `04-technology-stack.md`, `05-architecture.md`, mặt bằng analytica Vietnam 2025 và các quyết định thiết kế của người phát triển. |
| Tệp được hỗ trợ | `docs/design/design-specification.md`, `docs/design/brand-identity.png`, `docs/design/wireframes/*.png` |
| Phương pháp kiểm chứng | Đối chiếu thiết kế với yêu cầu đề thi, phạm vi sản phẩm, quy tắc nghiệp vụ và kiến trúc đã chốt; trực tiếp xem xét, lựa chọn và phê duyệt từng phương án trong 12 hạng mục UI/UX; kiểm tra tính nhất quán của Design System, luồng tương tác, bố cục thích ứng và đường dẫn hình ảnh trong tài liệu Markdown. Wireframe sử dụng dữ liệu minh họa, chưa kiểm thử trên ứng dụng Android thực tế. |
