# Lattice Space

> Connect. Explore. Expand.

**Trạng thái:** Khởi tạo tài liệu (T01 – chờ nghiệm thu). Chưa có Android Project, APK hoặc video demo.

## 1. Giới thiệu

Lattice Space là dự án Android cá nhân cho bài thi giữa kỳ học phần Phát triển phần mềm cho thiết bị di động. Đề tài số 4: sơ đồ phòng hội nghị/triển lãm tương tác.

Tên Lattice lấy cảm hứng từ mạng tinh thể có cấu trúc; Space biểu thị không gian khám phá và tương tác. Dự án hướng đến biến sơ đồ tĩnh thành không gian tương tác, có khả năng mở rộng. Phạm vi bài thi hiện tại chỉ bao gồm hội nghị và triển lãm.

## 2. Chức năng dự kiến

| Chức năng | Task | Trạng thái |
| --- | --- | --- |
| Sơ đồ trên một Canvas, phân khu, lối đi, nhãn và trạng thái | T07, T10, T12, T13 | Chưa triển khai |
| Pan giới hạn biên, Pinch-to-Zoom đúng tâm | T15, T16 | Chưa triển khai |
| Chuyển đổi tọa độ, Hit-testing, chọn/bỏ chọn | T14, T17, T18 | Chưa triển khai |
| Legend, bộ lọc, Reset View có animation | T19–T21 | Chưa triển khai |
| Expandable Bottom Sheet, đăng ký mẫu và đồng bộ hai chiều | T22–T24 | Chưa triển khai |
| Giữ lựa chọn khi xoay, giao diện dọc/ngang | T25 | Chưa triển khai |
| Kiểm thử và tối ưu hiệu năng | T26–T28 | Chưa triển khai |

Đề thi yêu cầu 50–250 đối tượng; tiêu chí chấm điểm Canvas hướng đến 150–250 đối tượng. Quy mô cụ thể sẽ được chốt ở T03. Dữ liệu giả lập, không bắt buộc API hoặc cơ sở dữ liệu.

## 3. Công nghệ và kiến trúc

Dự kiến Kotlin, Android Custom View/Canvas, MVVM và ViewModel/StateFlow. Đây là đề xuất chưa được nghiệm thu; lựa chọn chính thức thuộc T04 và T05. Thiết kế phải tách dữ liệu, trạng thái và lớp vẽ; Canvas, bộ lọc và Bottom Sheet dùng một nguồn trạng thái thống nhất.

## 4. Cấu trúc repository

Cấu trúc hiện có:

```text
LatticeSpace/
├── .github/
│   └── pull_request_template.md
├── docs/
│   ├── planning/
│   │   └── 01-topic-selection.md
│   └── ai-agent-log.md
├── .editorconfig
├── .gitignore
├── CONTRIBUTING.md
└── README.md
```

Cấu trúc mục tiêu (chỉ tạo khi task tương ứng được duyệt):

```text
LatticeSpace/
├── .github/                         # Quy trình review, CI tùy chọn
├── app/                             # Khởi tạo ở T09
│   └── src/
│       ├── main/
│       │   ├── java/com/lattice/space/
│       │   │   ├── core/
│       │   │   ├── data/
│       │   │   ├── domain/
│       │   │   └── presentation/
│       │   ├── res/
│       │   └── AndroidManifest.xml
│       ├── test/
│       └── androidTest/
├── docs/
│   ├── planning/
│   ├── architecture/
│   ├── design/
│   ├── testing/
│   ├── screenshots/
│   ├── demo/
│   └── ai-agent-log.md
├── gradle/                          # T09
├── gradlew                          # T09
├── gradlew.bat                      # T09
├── build.gradle.kts                 # T09, nếu chọn Kotlin DSL
├── settings.gradle.kts              # T09, nếu chọn Kotlin DSL
├── gradle.properties                # T09
├── .editorconfig
├── .gitignore
├── CONTRIBUTING.md
└── README.md
```

Tên package `com.lattice.space` và cấu trúc phân lớp là đề xuất, sẽ được xác nhận tại T04–T05. Không tạo thư mục rỗng hoặc mã nguồn giả để làm đẹp cây thư mục.

## 5. Hướng dẫn cài đặt và chạy

Hiện repository chỉ có tài liệu. Chưa thể chạy Android hoặc sử dụng Gradle Wrapper. Sau T09 sẽ cập nhật yêu cầu JDK, Android SDK, phiên bản Gradle và lệnh build thực tế.

## 6. Thiết kế kỹ thuật

Các mục sau sẽ được cập nhật theo mã nguồn thực tế, không phải tuyên bố chức năng đã hoàn thành:

- T08–T10: mô hình dữ liệu, Mock Repository, tổ chức hình học.
- T12–T16: Canvas, chuyển đổi Screen/World Coordinates, Pan/Zoom.
- T17–T18: phương pháp Hit-testing và phản hồi chọn/bỏ chọn.
- T11, T24–T25: quản lý và đồng bộ trạng thái, xoay màn hình.
- T26–T28: kiểm thử, tối ưu tài nguyên đồ họa và độ ổn định.

## 7. Quản lý dự án

- [Trello Board – Lattice Space](https://trello.com/b/STMArniT/lattice-space-android-development)
- [T01 – Topic Selection & Branding](https://trello.com/c/0qo912Mk/1-t01-topic-selection-branding)
- [Tài liệu lựa chọn đề tài](docs/planning/01-topic-selection.md)
- [Quy trình Git và nghiệm thu](CONTRIBUTING.md)

Backlog: 32 task, 8 Epic. T01 đang chờ nghiệm thu; T02–T32 chưa được phép bắt đầu. Mỗi task phải đáp ứng điều kiện tiên quyết và có lệnh bắt đầu từ chủ dự án.

## 8. Kiểm thử, hiệu năng và video

Chưa có kết quả kiểm thử hoặc đo hiệu năng. Báo cáo sẽ được cập nhật tại T26–T28. Video minh họa dài 1–5 phút sẽ được bổ sung sau T31.

## 9. Nhật ký sử dụng AI Agent

| AI Agent | Nhiệm vụ | Kết quả / mã được hỗ trợ | Hạn chế và kiểm tra |
| --- | --- | --- | --- |
| ChatGPT | Phân tích đề thi, đề xuất đề tài, tên và backlog | Kế hoạch 32 task và nội dung Trello | Đề tài 4 và tên Lattice Space được người dùng xác nhận; các đề xuất kỹ thuật chưa chốt |
| ChatGPT | Chuẩn bị bộ khung tài liệu repository | README, tài liệu T01, quy chuẩn Git và mẫu PR; chưa sinh mã Android | Cần người dùng review và xác nhận nội dung; chưa tạo repo từ phiên làm việc này |

Chi tiết và cập nhật theo từng task: [docs/ai-agent-log.md](docs/ai-agent-log.md). Sinh viên có trách nhiệm kiểm tra, điều chỉnh và hiểu toàn bộ mã nguồn nộp bài.

## 10. Tác giả và nộp bài

Thông tin tác giả, phiên bản phát hành và đường dẫn video sẽ được bổ sung trước khi nộp. Chưa xác định giấy phép phân phối; không mặc định áp dụng giấy phép mã nguồn mở.
