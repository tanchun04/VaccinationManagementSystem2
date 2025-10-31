# 🔐 TÀI KHOẢN ĐĂNG NHẬP - VACCINATION MANAGEMENT SYSTEM

## 📋 DANH SÁCH TÀI KHOẢN MẪU

Hệ thống đã tạo sẵn 3 tài khoản với các role khác nhau để test:

---

### 1. 👨‍💼 ADMIN (Quản Trị Viên)

**Đăng nhập:**
- **Username:** `admin`
- **Password:** `admin123`

**Quyền truy cập:**
- ✅ Quản lý chiến dịch tiêm chủng (Campaign Management)
- ✅ Quản lý trung tâm tiêm chủng (Center Management)
- ✅ Quản lý lô vaccine (Batch Management)
- ✅ Quản lý danh sách chờ (Waiting List Management)
- ✅ Xem báo cáo phân tích nâng cao (Advanced Analytics)
- ✅ Quản lý người dùng (User Management)
- ✅ Quản lý lịch hẹn toàn hệ thống
- ✅ Xem thống kê & báo cáo
- ✅ Cài đặt hệ thống

**Thông tin:**
- Họ tên: Quản Trị Viên Hệ Thống
- Email: admin@vaccination.com
- SĐT: 0901234567

---

### 2. 🏥 CLINIC (Phòng Khám)

**Đăng nhập:**
- **Username:** `clinic`
- **Password:** `clinic123`

**Quyền truy cập:**
- ✅ QR Check-in (quét mã QR của người dân)
- ✅ Xem lịch hẹn tại phòng khám
- ✅ Cập nhật trạng thái tiêm chủng
- ✅ Xem danh sách chờ
- ✅ Quản lý slot của phòng khám

**Thông tin:**
- Tên: Phòng Khám Đa Khoa ABC
- Email: clinic@vaccination.com
- SĐT: 0287654321

---

### 3. 👤 CITIZEN (Người Dân)

**Đăng nhập:**
- **Username:** `citizen`
- **Password:** `citizen123`

**Quyền truy cập:**
- ✅ Đặt lịch hẹn tiêm chủng
- ✅ Xem lịch sử tiêm chủng
- ✅ Xem chứng nhận tiêm chủng
- ✅ Xuất PDF chứng nhận
- ✅ Nhận thông báo nhắc lịch
- ✅ Tìm kiếm vaccine
- ✅ Xem thông tin cá nhân

**Thông tin:**
- Họ tên: Nguyễn Văn A
- Email: citizen@gmail.com
- SĐT: 0909999999

---

## 🚀 HƯỚNG DẪN SỬ DỤNG

### Bước 1: Khởi động ứng dụng lần đầu
- Khi khởi động lần đầu, database sẽ tự động tạo 3 tài khoản mẫu trên
- Nếu đã cài đặt app trước đó, vui lòng **Xóa dữ liệu ứng dụng** hoặc **Gỡ cài đặt và cài lại**

### Bước 2: Đăng nhập
1. Mở ứng dụng
2. Nhập username và password (theo bảng trên)
3. Nhấn "Đăng nhập"

### Bước 3: Test chức năng theo role

#### 🔹 Test với ADMIN:
```
1. Đăng nhập với: admin / admin123
2. Vào menu → Campaign Management
3. Thêm chiến dịch mới
4. Vào Center Management → Thêm trung tâm
5. Vào Batch Management → Quản lý lô vaccine
6. Vào Advanced Analytics → Xem báo cáo
```

#### 🔹 Test với CLINIC:
```
1. Đăng nhập với: clinic / clinic123
2. Vào QR Check-in
3. Quét mã QR (hoặc test với mock data)
4. Xem danh sách lịch hẹn tại phòng khám
```

#### 🔹 Test với CITIZEN:
```
1. Đăng nhập với: citizen / citizen123
2. Đặt lịch hẹn tiêm chủng
3. Xem lịch sử tiêm chủng
4. Xuất PDF chứng nhận
```

---

## 📝 GHI CHÚ

- **Password mặc định:** Tất cả đều là `[role]123` (admin123, clinic123, citizen123)
- **Reset database:** Nếu muốn reset về trạng thái ban đầu, xóa dữ liệu app trong Settings
- **Tạo tài khoản mới:** Có thể đăng ký tài khoản mới (mặc định sẽ là role "citizen")

---

## ⚠️ QUAN TRỌNG

### Để test FULL tính năng mới:
**👉 SỬ DỤNG TÀI KHOẢN: `admin / admin123`**

Chỉ admin mới có quyền:
- ✅ Campaign Management
- ✅ Center Management  
- ✅ Batch Management
- ✅ Waiting List Management
- ✅ Advanced Analytics

---

## 🔒 BẢO MẬT

⚠️ **LƯU Ý:** Đây là tài khoản demo/test. 
Trong production, cần:
- Hash password
- Xóa tài khoản mặc định
- Cấu hình quyền truy cập chặt chẽ hơn
- Thêm xác thực 2 lớp (2FA)

---

**Chúc bạn test app thành công! 🎉**




