# 🔄 DATA FLOW GIỮA 3 ACTORS - HOÀN CHỈNH

## 📋 Tổng Quan Hệ Thống

Hệ thống **Vaccination Management System** bao gồm **3 actors chính**, tất cả đều kết nối với nhau qua **DATABASE THỰC** (SQLite):

1. **👤 CITIZEN (Bệnh nhân)** - Đặt lịch, xem hồ sơ
2. **🏥 CLINIC (Trung tâm tiêm)** - Quản lý tiêm chủng, kho vaccine
3. **👨‍💼 ADMIN** - Quản lý chiến dịch, thống kê toàn hệ thống

---

## 🔐 THÔNG TIN ĐĂNG NHẬP

### Default Users (đã tạo sẵn trong database):

| Role     | Username  | Password | Mô tả                        |
|----------|-----------|----------|------------------------------|
| Admin    | `admin`   | `admin123` | Quản trị viên hệ thống     |
| Clinic   | `clinic`  | `clinic123` | Trung tâm tiêm chủng       |
| Citizen  | `citizen` | `citizen123` | Bệnh nhân/công dân         |

---

## 🔗 DATA FLOW CHI TIẾT

### 1️⃣ CITIZEN → CLINIC (Đặt lịch tiêm)

**Flow:**
```
Citizen đăng ký đặt lịch
    ↓
Tạo record trong TABLE: waiting_list
    ↓
Clinic xem trong WaitingListActivity
    ↓
Clinic liên hệ → cập nhật status = "contacted"
    ↓
Citizen nhận NOTIFICATION
    ↓
Clinic xếp lịch → tạo record trong TABLE: appointments
    ↓
Citizen xem lịch hẹn trong ứng dụng
    ↓
Ngày hẹn → Citizen đến trung tâm → Check-in (Clinic)
    ↓
Clinic ghi nhận tiêm → TABLE: vaccination_records
    ↓
Cập nhật TABLE: vaccine_batches (giảm số lượng)
    ↓
Citizen nhận NOTIFICATION "Hoàn thành tiêm chủng"
```

**Tables liên quan:**
- `waiting_list` - Danh sách chờ
- `appointments` - Lịch hẹn
- `vaccination_records` - Hồ sơ tiêm
- `vaccine_batches` - Kho vaccine
- `notifications` - Thông báo

---

### 2️⃣ ADMIN → CLINIC (Chiến dịch tiêm chủng)

**Flow:**
```
Admin tạo Campaign mới
    ↓
Tạo record trong TABLE: campaigns
    ↓
Admin tạo Time Slots cho campaign
    ↓
Tạo records trong TABLE: time_slots
    ↓
Clinic nhận được Time Slots trong ClinicTimeSlotsActivity
    ↓
Clinic quản lý Inventory (vaccine batches)
    ↓
Admin xem Statistics toàn hệ thống
```

**Tables liên quan:**
- `campaigns` - Chiến dịch tiêm
- `time_slots` - Khung giờ tiêm
- `vaccine_batches` - Kho vaccine
- `vaccination_records` - Dùng cho thống kê

---

### 3️⃣ CLINIC → ADMIN (Báo cáo & Thống kê)

**Flow:**
```
Clinic ghi nhận tiêm chủng
    ↓
Cập nhật TABLE: vaccination_records
    ↓
Admin truy cập Statistics
    ↓
Đọc từ TABLE: vaccination_records, appointments, campaigns
    ↓
Hiển thị:
  - Tổng số lượng tiêm
  - Tỷ lệ hoàn thành chiến dịch
  - Tỷ lệ no-show
  - Báo cáo theo ngày/tuần/tháng
```

---

## 🎯 CÁC CHỨC NĂNG LIÊN KẾT THỰC TẾ

### ✅ Đã Hoàn Thành & Kiểm Tra

#### 🏥 CLINIC ACTOR - 7 Activities

1. **ClinicActivity** (Dashboard)
   - Hiển thị thống kê real-time từ database
   - Số lịch hẹn hôm nay
   - Số ca check-in pending
   - Số lượng vaccine còn lại

2. **ClinicAppointmentsActivity**
   - Xem tất cả lịch hẹn (từ `appointments` table)
   - Filter: Today / Upcoming / Completed
   - Check-in bệnh nhân
   - Gửi thông báo đến Citizen

3. **ClinicInventoryActivity** ⭐
   - CRUD đầy đủ cho vaccine batches
   - Thêm lô vaccine mới
   - Cập nhật số lượng đã sử dụng/hao hụt
   - Xóa lô vaccine (nếu chưa sử dụng)
   - Cảnh báo hết hạn (trong vòng 30 ngày)

4. **ClinicVaccinationActivity** ⭐
   - Full workflow tiêm chủng:
     - Tìm bệnh nhân (theo User ID)
     - Chọn lô vaccine từ inventory
     - Ghi nhận tiêm → Lưu vào `vaccination_records`
     - Tự động giảm số lượng vaccine trong batch
     - Cập nhật appointment status = "completed"
     - Gửi notification cho bệnh nhân

5. **ClinicStatisticsActivity** ⭐
   - Thống kê thực từ database:
     - Tổng số lượt tiêm (total, today, week, month)
     - Tỷ lệ no-show
     - Tỷ lệ hoàn thành tiêm
     - Trung bình số ca/ngày

6. **ClinicTimeSlotsActivity** ⭐
   - CRUD time slots:
     - Tạo khung giờ mới
     - Cập nhật sức chứa
     - Xóa khung giờ (nếu chưa có booking)
   - Hiển thị trạng thái: Còn trống / Đầy / Gần đầy

7. **ClinicWaitingListActivity** ⭐
   - Xem danh sách chờ theo độ ưu tiên
   - Filter: Tất cả / Ưu tiên cao / Đang chờ / Đã liên hệ / Đã xếp lịch
   - Workflow xử lý:
     - Đánh dấu "Đã liên hệ" → Gửi notification
     - Xếp lịch hẹn → Tạo appointment + cập nhật waiting list
     - Tự động cập nhật time slot capacity

---

## 📊 DATABASE SCHEMA OVERVIEW

### Core Tables:

```
users
├── id (PK)
├── username
├── password
├── full_name
├── email
├── phone_number
├── role (admin/clinic/citizen)
└── created_at

appointments
├── id (PK)
├── user_id (FK → users)
├── date
├── time
├── vaccine_type
├── location
├── status (scheduled/completed/cancelled)
└── created_at

vaccination_records
├── id (PK)
├── user_id (FK → users)
├── vaccine_name
├── vaccination_date
├── batch_number
├── dose_number
├── total_doses
├── next_dose_date
├── doctor_name
└── side_effects

vaccine_batches
├── id (PK)
├── vaccine_id
├── batch_number
├── quantity
├── used_quantity
├── wasted_quantity
├── received_date
├── expiry_date
└── center_id

waiting_list
├── id (PK)
├── user_id (FK → users)
├── vaccine_type
├── center_id
├── priority_score
├── status (pending/contacted/scheduled)
└── added_at

time_slots
├── id (PK)
├── center_id
├── date
├── time_slot
├── max_capacity
├── current_bookings
└── is_active

campaigns
├── id (PK)
├── name
├── description
├── start_date
├── end_date
├── vaccine_type
├── target_group
├── target_goal
├── current_count
├── status
└── created_by

notifications
├── id (PK)
├── user_id (FK → users)
├── title
├── message
└── created_at
```

---

## 🚀 TESTING SCENARIO (Cho thầy xem)

### Scenario 1: **Citizen đặt lịch → Clinic tiêm**

1. **Login as Citizen** (`citizen` / `citizen123`)
2. Đăng ký waiting list (chọn vaccine)
3. **Login as Clinic** (`clinic` / `clinic123`)
4. Vào **WaitingListActivity**
5. Click vào entry → "Liên hệ" → Citizen nhận notification
6. Click "Xếp lịch" → Chọn time slot → Tạo appointment
7. **Ngày hẹn đến**: Vào **AppointmentsActivity**
8. Check-in bệnh nhân
9. Vào **VaccinationActivity** → Ghi nhận tiêm
   - Nhập User ID
   - Chọn batch vaccine
   - Lưu → Vaccine giảm, notification gửi
10. **Login as Citizen** → Xem notification + hồ sơ tiêm

---

### Scenario 2: **Admin tạo Campaign → Clinic quản lý**

1. **Login as Admin** (`admin` / `admin123`)
2. Vào **CampaignManagementActivity**
3. Tạo campaign mới (VD: "Chiến dịch COVID-19 2024")
4. **Login as Clinic** (`clinic` / `clinic123`)
5. Vào **TimeSlotsActivity** → Tạo time slots cho campaign
6. Vào **InventoryActivity** → Thêm lô vaccine
7. **Login as Admin** → Xem Statistics toàn hệ thống

---

### Scenario 3: **Full Cycle với 3 Actors**

1. **Admin**: Tạo campaign + time slots
2. **Citizen**: Đăng ký waiting list
3. **Clinic**: 
   - Xử lý waiting list
   - Xếp lịch hẹn
   - Check-in
   - Ghi nhận tiêm
   - Quản lý kho vaccine
4. **Citizen**: Nhận notifications
5. **Admin**: Xem báo cáo thống kê

---

## 🎨 UI/UX FEATURES

### Material 3 Design:
- ✅ Color-coded cards cho từng actor
- ✅ FABs (Floating Action Buttons) cho add actions
- ✅ Tabs để filter data
- ✅ Real-time stats display
- ✅ Alert dialogs với validation
- ✅ RecyclerView với item click listeners

### Professional Features:
- ✅ Input validation
- ✅ Error handling
- ✅ Toast messages
- ✅ Confirmation dialogs
- ✅ Date/Time pickers
- ✅ Spinner dropdowns cho selections
- ✅ Priority badges
- ✅ Status color coding

---

## 📝 NOTES

### Các File Quan Trọng:

1. **DatabaseHelper.java** (2200+ dòng)
   - Tất cả CRUD operations
   - Migration logic (onUpgrade)
   - Default users creation

2. **Clinic Activities** (7 files)
   - Tất cả đều hoạt động với database thực
   - Không có mock data

3. **Adapters** (mới tạo)
   - `VaccineBatchAdapter`
   - `TimeSlotAdapter`
   - `WaitingListAdapter`
   - `VaccinationRecordAdapter` (inline)

### Features Đặc Biệt:

- **Notification System**: Tự động gửi thông báo giữa các actors
- **Vaccine Inventory**: Tự động giảm số lượng khi tiêm
- **Waiting List Priority**: Sort theo độ ưu tiên
- **Expiry Warning**: Cảnh báo vaccine sắp hết hạn
- **Appointment Flow**: Từ waiting list → scheduled → completed
- **Statistics**: Real-time data từ database

---

## ✅ COMPLETED CHECKLIST

- [x] Clinic Dashboard với dữ liệu thực
- [x] Appointments Management (check-in, filter)
- [x] Inventory CRUD (add/update/delete batches)
- [x] Vaccination Full Workflow (batch tracking)
- [x] Statistics với data thực
- [x] Time Slots CRUD
- [x] Waiting List Management (priority handling)
- [x] Notification System (Clinic ↔ Citizen)
- [x] All Adapters created
- [x] Database methods completed
- [x] 3 Actors fully connected

---

## 🎯 KẾT LUẬN

Hệ thống đã **HOÀN CHỈNH** với:

✅ **3 actors liên kết hoàn toàn qua database**
✅ **Không có dữ liệu tạm bợ**
✅ **Workflow thực tế: Citizen → Clinic → Admin**
✅ **Notification system hoạt động**
✅ **CRUD đầy đủ cho tất cả entities**
✅ **Professional UI/UX với Material 3**
✅ **Build SUCCESS!**

🎉 **SẴN SÀNG DEMO CHO THẦY!**


