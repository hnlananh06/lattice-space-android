# Đồng bộ đặc tả T03, T05, T06 với T07

Đây là bảng handoff chính thức cho việc cập nhật tài liệu liên quan, không phải bản sao thay thế toàn bộ ba tài liệu. Các đặc tả mới đã được duyệt trong T06/T07, chi phối các mục tương ứng khi có khác biệt. Các phần khác không đổi.

| Tài liệu | Nội dung đồng bộ bắt buộc |
|---|---|
| T03 – Spatial Scope, MAP-02, BR-03, AC-04, AT-01 | Một tầng, 226 tương tác gồm 196 booth, 5 conference, 12 meeting, 4 demonstration, 9 facility; 8 zone A/B/C/D/H/M/L/S; mục tiêu 220–240, giới hạn 250. |
| T03 – Search, Filter, Wayfinding, UI scope | Search code/name/shortName, không dấu và không phân biệt hoa thường; quick zone selector dùng cùng applied filter. Map-first, không tab Routes; Personal Space + My Places (favorite, registered, selected); nguồn chỉ entrance/place; khoảng cách ước tính theo mô phỏng; nhiều access tối ưu DP, giữ thứ tự. |
| T05 – Architecture, Navigation, State | Explore, PersonalSpace, MyPlaces, EventInformation, About; route planner/overview trong contextual sheet Explore; một viewport. MapDisplayMode STATUS/ZONE, SetQuickZoneFilter và SetMapDisplayMode; projection derived, không thêm nguồn state. Domain routing Dijkstra + Layered DP, request cache, stale guard. |
| T06 – Brand, Canvas, LOD, Filter, Legend | T07 section 9: màu phân khu ở overview, neutral underlay trong STATUS LOD 1–3, ZONE dùng palette riêng và state border/icons; quick selector dưới search, cuộn ngang; chế độ trong Legend/Map Controls; pure map ẩn selector; filter/route/state giữ nguyên. |
| T08 – Schema, mock data | Zone overviewColor, zoneRegions có inner rings, stable IDs/capabilities/shortName; access connectors, graph weights, schema và mock business data. |

Tài liệu [07-map-design.md](../07-map-design.md) là đặc tả chi tiết của mặt bằng và Adaptive Zone Visualization. Chưa sửa trực tiếp ba tệp T03/T05/T06 trong gói T07 này; áp dụng các cập nhật trên trong lượt đồng bộ riêng để không ghi đè ngoài phạm vi bàn giao. Không thay đổi tổng feature catalogue 49 P0 + 53 P1 bằng cách tự cấp thêm ID backlog.
