# T07 – Spatial Validation Report

**Phiên bản:** baseline thiết kế 1.0.0 — 28/11/2026.

## Phương pháp

Chạy `build_map.py` bằng Python, Shapely 2.1.2; đối chiếu SHA-256 PDF người dùng cung cấp, xuất và đọc lại JSON trước kiểm chứng. Chạy lại với manifest baseline để phát hiện ID drift. So sánh với bản v2: toàn bộ places, nodes, edges, accessPoints, walkways, walkableArea, boundary, restrictedAreas, coordinateSystem, zoneRegions giống nhau. Chỉ thay metadata hiển thị và bản vẽ.

## Kết quả

| Chỉ số | Giá trị |
|---|---:|
| Địa điểm | 226 |
| Phân khu logic / vùng | 8 / 18 |
| Nút / cạnh | 222 / 253 |
| Access point | 230 |
| Kiểm tra tự động | 24/24 PASS |
| Độ dài tuyến mẫu | 327.86 m mô phỏng |

| # | Phép kiểm tra thực thi | Kết quả | Chi tiết |
|---:|---|---|---|
| 1 | Place count 220-240 | PASS | 226 |
| 2 | Unique internal IDs | PASS |  |
| 3 | Unique place codes | PASS |  |
| 4 | Finite valid positive area footprints | PASS |  |
| 5 | All places in boundary and outside restricted area | PASS |  |
| 6 | No place overlap | PASS | [] |
| 7 | Zone containment | PASS |  |
| 8 | No zone region interior overlap | PASS |  |
| 9 | Zone regions valid, inside boundary and outside restricted area | PASS |  |
| 10 | Eight explicit zones with valid region references | PASS |  |
| 11 | Label and focus anchors valid | PASS |  |
| 12 | Walkable area valid | PASS |  |
| 13 | Walkable area excludes occupied and restricted | PASS | (0.0, 0.0) |
| 14 | Edge endpoint and weight integrity | PASS |  |
| 15 | Undirected positive edges | PASS |  |
| 16 | Edge geometries unique | PASS |  |
| 17 | Edges in walkable area with 0.3m footprint clearance | PASS | [] |
| 18 | Access connectors valid with own door exception | PASS | [] |
| 19 | All graph nodes connected | PASS | 222/222 |
| 20 | All navigable places reachable | PASS | 226/226 |
| 21 | Facility registration disabled | PASS |  |
| 22 | DP matches exhaustive access-point combinations | PASS | 327.86m |
| 23 | Sample route geometry continuous and matches distance | PASS | 327.86m |
| 24 | Dijkstra agrees with Bellman-Ford for every node from sample origin | PASS |  |

Tuyến mẫu: S07 → A012 → H02 → M04 → L02. Dijkstra so sánh với Bellman–Ford từ nguồn mẫu đến mọi nút; DP so sánh exhaustive trên cùng thứ tự điểm dừng. Không phải kiểm thử tất cả tổ hợp lộ trình hoặc mã Java.

## Phân loại và giới hạn nghiệm thu

| Mức | Nội dung | Trạng thái |
|---|---|---|
| ERROR | 24 phép kiểm tra thực thi | Không có lỗi trong phạm vi kiểm tra |
| WARNING | Bề rộng hữu dụng sau clipping; tường/cửa vật lý chi tiết | Chưa kiểm chứng toàn bộ; không tuyên bố đạt chuẩn công trình |
| WARNING | ID lifecycle | Guard baseline đã kiểm tra khi chạy lại; chưa triển khai migration/tombstones cho thay đổi topology |
| WARNING | Nguồn | Macro đánh dấu thủ công; không có phép đo sai số overlay tự động; kích thước mô phỏng |
| WARNING | Quyền công bố PDF/bản vẽ dẫn xuất | Chưa xác minh; gói dùng để lưu/duyệt nội bộ, không tự công bố |
| INFO | T08 | Schema hiện tại là spatial baseline; chưa có đầy đủ business mock, domain Java |
| INFO | Android | Chưa kiểm tra touch, LOD/hysteresis, TalkBack, UI state, JUnit, benchmark |
| INFO | Bản vẽ | PNG/SVG tĩnh; font DejaVu Sans của Matplotlib, Android áp dụng Plus Jakarta Sans |

Bản vẽ zone-focus minh họa dim; marker lối ra/vào và nhãn cấu trúc vẫn giữ để định hướng. Không phải kiểm thử tương tác của selector. Chỉ 24 kiểm tra trên dữ liệu được công nhận PASS. Thiết kế được duyệt không đồng nghĩa hoàn tất các kiểm thử triển khai hoặc quyền công bố.

[JSON kết quả](validation.json) · [Log thực thi](validation-log.txt)
