Phần 1 – Thiết kế kiến trúc (Architecture Design)
Các Entity cần thiết:

Wallet: quản lý số dư ví của khách hàng.

Product: thông tin sản phẩm, số lượng tồn kho.

Vendor: nhà cung cấp sản phẩm.

Order: đơn hàng tổng, liên kết với khách hàng và nhiều Vendor.

OrderDetail: chi tiết từng sản phẩm trong đơn hàng, gắn với Vendor cụ thể.

Mối quan hệ:

Order – 1..* → OrderDetail

OrderDetail – 1..1 → Product

Product – 1..1 → Vendor

Wallet – 1..1 → Customer

Luồng dữ liệu:

Người dùng thao tác trên Menu Console.

Console gọi Service Layer (OrderService, WalletService).

Service gọi DAO Layer để truy vấn/ghi dữ liệu.

Transaction tổng (Propagation = REQUIRED) bao trùm toàn bộ quá trình thanh toán.

Mỗi Vendor thanh toán trong Transaction con (Propagation = REQUIRES_NEW).

Nếu bất kỳ Vendor nào thất bại → rollback toàn bộ Transaction tổng → không trừ tiền khách hàng.

Phần 2 – Phân tích rủi ro (Edge Cases)
Mất kết nối Database khi đang thanh toán → rollback toàn bộ giao dịch, ví không bị trừ.

Sản phẩm bị xóa khỏi danh mục ngay lúc khách hàng nhấn mua → hệ thống phải báo lỗi “Sản phẩm không còn khả dụng” và rollback.

Khách hàng nhập số âm khi nạp tiền ví → hệ thống phải chặn, không cho nạp.

Khách hàng nhập chữ thay vì số → hệ thống phải validate input, không crash.