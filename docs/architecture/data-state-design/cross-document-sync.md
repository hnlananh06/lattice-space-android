# Cross-document synchronization — T08

T08 dùng baseline T07 đã nghiệm thu và UX T06 cho quyết định mới hơn. Không tự chỉnh sửa các tài liệu nguồn trong gói này. Khi đồng bộ, giữ ID yêu cầu, phiên bản và lịch sử thay đổi; không xóa yêu cầu đề thi.

| Nguồn | Điểm cần đồng bộ | Quy tắc hiện hành tại T08 |
|---|---|---|
| T03 §6, BR-03 | 200 đối tượng nghiệp vụ, ≤250 tổng | 217 địa điểm registrable + 9 facility = 226 tương tác; 196 booth, 5 conference, 12 meeting, 4 demo; 8 zone |
| T03 BR-06,09,11; §8 | Tap chọn/bỏ chọn; facility không chọn | T06 BS-04–15: tap chỉ focus, Add/Remove explicit; T07 selectable facility; facility có thể làm selection phục vụ tham quan, không registration; màu neutral + dấu selected |
| T03 BR-25–32,48–49 | Tìm/lọc cơ bản | Accent-insensitive, ranking code/name/shortName; draft/applied, Quick Zone Selector cùng applied group, selected membership cho facility |
| T03 BR-52–59 | Cặp nút, duplicate liên tiếp gộp | T06/T07 explicit origin, stop unique (reject duplicate/origin); Dijkstra + DP tối ưu access với fixed stop order, active/draft/revision |
| T03 §9.12 | Explore/Routes/My Space tabs | T06 map-first, 5 fragment Explore/PersonalSpace/MyPlaces/EventInformation/About, route context sheet |
| T05 §5–6,9,11 | EventMap, MapPlace, RegistrationInfo, WalkwayGraph; 200 đối tượng; viewport riêng Routes | EventData, Place, RegistrationConfig, NavigationGraph; 226; một Explore viewport; 5 JSON payload/manifest; MapPresentationState; derived state; RoutePlanner tách RoutingEngine/DijkstraSolver/AccessPointOptimizer/RouteAssembler |
| T05 §8.3 | Tap thay Selection | Tap focus only; explicit add/remove, pure map/context restore |
| T06 §5,7–9,11,17 | Zone trung tính và filter sheet | T07 LOD0 overviewColor, STATUS/ZONE, Quick Zone Selector cùng applied zone, dim .28, non-registrable selected overlay; state owner MapPresentationState |
| T06 §12–14 | Selection và Route | Giữ Add/Remove, favorite/registration độc lập; facility chọn nếu capability; route distance simulated, DP access fixed order |
| T07 §6,8,10–12 | Mixed geometry; baseline ID manifest; T08 schema | Uppercase kind, WorldPoint object, outerRing/holes không mất lỗ; accessPointIds; ID lifecycle không tái dùng; schema + design fixture; T10 runtime dataset |

Đây là mapping đồng bộ, không phải tuyên bố đã patch T03/T05/T06 hoặc commit Git. Phần lựa chọn facility và filter SELECTED là cách giải quyết cụ thể do T08 đề xuất theo capability T07; cần người dùng nghiệm thu gói T08 trước khi triển khai. Ngày/sức chứa/mô tả trong fixture chỉ phục vụ test, không chốt nội dung sự kiện thực tế.
