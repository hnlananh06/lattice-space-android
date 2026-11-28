# Lattice Space — Map Digitizer (T07)

Công cụ tái tạo baseline hình học T07, không phải công cụ trích xuất CAD tự động hoặc Android runtime. Python 3, Shapely, Matplotlib. Dữ liệu T08 sẽ có schema nghiệp vụ riêng.

```bash
python -m venv .venv
source .venv/bin/activate
pip install -r tools/map-digitizer/requirements.txt
python tools/map-digitizer/build_map.py
```

Kết quả ghi vào `docs/architecture/map-design/` tính từ gốc repo. Script sử dụng macro đã đánh dấu thủ công trên PDF, không cần PDF để tái tạo baseline; nếu có PDF tại đường dẫn biến môi trường `LATTICE_SOURCE_PDF`, đối chiếu SHA-256 với nguồn. Không đưa PDF nguồn lên GitHub khi chưa xác minh quyền. Bản đồ dẫn xuất cũng cần xem xét quyền công bố.

`id-manifest-snapshot.json` là baseline có kiểm tra lệch ID khi tái sinh cùng cấu hình. Khi thay đổi bố cục, cần cấp ID mới qua manifest có quản lý vòng đời; script không tự giải quyết migration hoặc tombstone. Không xóa manifest để lách kiểm tra.

`validation.json` ghi kết quả kiểm tra thực thi; `validation-report.md` ghi cả giới hạn. Chạy lại script sau khi sửa hình học. Bản vẽ màu theo phân khu là chế độ hiển thị/kiểm chứng riêng, không thay trạng thái nghiệp vụ. Không sử dụng file ảnh làm background thay cho Canvas.
