# 📺 Step-by-Step Guide - Khởi động từng bước

## 🎬 BAI TẬP THỰC HÀNH

---

## **PHẦN 1: CHUẨN BỊ (1 phút)**

### Bước 1: Mở IDE/Terminal

```
Windows: PowerShell hoặc CMD
Path: C:\Users\Toan\Downloads\bongda\bongda
```

### Bước 2: Kiểm tra MySQL

```bash
# Kiểm tra MySQL server đang chạy
mysql -u root -p

# Nếu kết nối được → Tốt! (Ctrl+C để thoát)
```

Nếu lỗi:
- 🔧 Vào Services → Tìm "MySQL" → Start

---

## **PHẦN 2: KHỞI ĐỘNG (5 phút)**

### Bước 1: Đi vào project folder

```powershell
cd C:\Users\Toan\Downloads\bongda\bongda
```

### Bước 2: Chạy ứng dụng

```powershell
.\gradlew bootRun
```

### Bước 3: Chờ...

```
🕐 Lần đầu chạy: 30-60 giây
   (Gradle download dependencies)

🕐 Lần khác nhau: 10-20 giây
   (Spring Boot khởi động)
```

### Bước 4: Xác nhận thành công

Khi thấy dòng này = ✅ **Done!**

```
Started BongdaApplication in ... seconds
Tomcat started on port(s): 8081 (http) with context path ''
```

---

## **PHẦN 3: KIỂM TRA KÊTS QUẢ (2 phút)**

### Bước 1: Mở trình duyệt

```
Chrome, Firefox, Edge,...
```

### Bước 2: Truy cập URL

```
http://localhost:8081
```

### Bước 3: Đợi trang tải

```
⏳ 2-3 giây...
```

### Bước 4: Kiểm tra dữ liệu

**Bạn sẽ thấy:**

✅ **Hero Banner**
```
Chào mừng đến AFF Cup

Gradient: Đỏ (AFF) → Xanh (AFF)
Button: "Khám phá ngay" & "Xem lịch thi đấu"
```

✅ **Kỳ giải gần nhất**
```
AFF Cup 2018
Địa điểm: Singapore
Nhà vô địch: Việt Nam
```

✅ **Lịch sử các kỳ AFF Cup**
```
[Card 1] 2008 - AFF Cup 2008
         Việt Nam & Indonesia
         Champion: Việt Nam

[Card 2] 2018 - AFF Cup 2018
         Singapore
         Champion: Việt Nam
```

✅ **Vinh danh cá nhân**
```
Những vinh danh              Top ghi bàn
─────────────────────────────────────────
🥇 Vua phá lưới              1. Lê Công Vinh (6 bàn)
   Lê Công Vinh (6 bàn)      2. Nguyễn Quang Hải (3 bàn)
                              3. Chanathip (5 bàn)
🌟 Cầu thủ xuất sắc
   Lê Công Vinh
```

✅ **Trận đấu nổi bật**
```
[Card 1] AFF 2008 Final
         Vietnam 1 - 0 Thailand
         29/12/2008 - Mỹ Đình

[Card 2] AFF 2018 Final Lượt 2
         Vietnam 1 - 0 Malaysia
         15/12/2018 - Mỹ Đình

[Card 3] AFF 2018 Bán kết
         Vietnam 2 - 1 Indonesia
         11/12/2018 - Mỹ Đình
```

**❌ BẠN KHÔNG SẼ THẤY:**

```
❌ Manchester United
❌ Liverpool  
❌ Erling Haaland
❌ Mohammed Salah
❌ Premier League
❌ Bất kỳ dữ liệu bóng đá Anh
```

---

## **PHẦN 4: TROUBLESHOOTING (Nếu có vấn đề)**

### Problem 1: Vẫn thấy dữ liệu cũ (MU, Liverpool, v.v.)

**Giải pháp:**
```bash
# 1. Dừng ứng dụng
Ctrl+C

# 2. Xoá folder build
Remove-Item -Recurse -Force build

# 3. Chạy lại
.\gradlew clean bootRun

# 4. Mở trình duyệt mới (hoặc Incognito)
# 5. Ctrl+Shift+Delete để xoá cache
# 6. Truy cập http://localhost:8081 lại
```

### Problem 2: Port 8081 đã được sử dụng

**Giải pháp:**
```bash
# 1. Tìm tiến trình sử dụng port 8081
netstat -ano | findstr :8081

# 2. Kill tiến trình
# hoặc đổi port trong application.properties:
server.port=8082

# 3. Truy cập http://localhost:8082
```

### Problem 3: MySQL Connection Failed

**Giải pháp:**
```bash
# 1. Kiểm tra MySQL đang chạy không
mysql -u root -p

# Nếu lỗi:
# - Mở Services (Win+R → services.msc)
# - Tìm MySQL
# - Right-click → Start

# 2. Kiểm tra credentials trong application.properties
spring.datasource.username=root
spring.datasource.password=123456

# 3. Kiểm tra database đã tạo:
mysql -u root -p
SHOW DATABASES;

# Nếu chưa có bongda_db, MySQL sẽ tự tạo.
```

### Problem 4: Gradle build fail

**Giải pháp:**
```bash
# 1. Xoá tất cả files tạm
.\gradlew clean

# 2. Build lại
.\gradlew build

# 3. Chạy
.\gradlew bootRun

# 4. Nếu vẫn lỗi, cập nhật Gradle thêm:
# https://dành cho advanced users
```

---

## **PHẦN 5: HOÀN THIỆN (2 phút)**

### Bước 1: Xác nhận mọi thứ tốt

```
✅ Database tạo lại từ đầu
✅ Dữ liệu AFF Cup hiển thị
✅ Không còn dữ liệu cũ (MU, Liverpool, v.v.)
✅ Trang chủ hiển thị đúng
```

### Bước 2: Dừng ứng dụng

```bash
Ctrl+C

(hoặc Close terminal)
```

### Bước 3: Đổi application.properties (QUAN TRỌNG!)

```bash
# Mở file: src/main/resources/application.properties
# Tìm dòng:
spring.jpa.hibernate.ddl-auto=create

# Đổi thành:
spring.jpa.hibernate.ddl-auto=update

# Lý do: Nếu còn 'create', dữ liệu mới sẽ bị xoá mỗi lần chạy!
```

### Bước 4: Khởi động lại bình thường

```bash
.\gradlew bootRun

# Lần này:
# - `update` sẽ cập nhật schema (không xoá dữ liệu)
# - Dữ liệu sẽ được giữ lại
# - Mọi thứ hoạt động bình thường
```

---

## **PHẦN 6: THẮC MẮC THƯỜNG GẶP**

### Q: Quá trình Gradle download mất bao lâu?
**A:** 5-10 phút lần đầu (phụ thuộc internet). Lần sau chỉ 30 giây.

### Q: Tôi có thể thay đổi port không?
**A:** Có! 
```properties
server.port=8082  # Sẽ chạy trên http://localhost:8082
```

### Q: Dữ liệu sẽ tồn tại bao lâu?
**A:** 
- Nếu dùng `update`: Mãi mãi (cho đến khi xoá DB)
- Nếu dùng `create`: Chỉ đến lần chạy tiếp theo

### Q: Tôi có thể thêm dữ liệu khác vào DataSeeder không?
**A:** Có! Edit `DataSeeder.java` và thêm code, rồi chạy lại với `create`.

### Q: Cách nào để xoá tất cả dữ liệu?
**A:** 
```bash
# Option 1: Xoá database MySQL
mysql -u root -p
DROP DATABASE bongda_db;
EXIT;

# Option 2: Chạy lại với:
spring.jpa.hibernate.ddl-auto=create
.\gradlew bootRun
```

---

## **✅ FINAL CHECKLIST**

- [ ] MySQL server đang chạy?
- [ ] application.properties có `ddl-auto=create`?
- [ ] Chạy `.\gradlew bootRun`?
- [ ] Chờ app khởi động?
- [ ] Truy cập http://localhost:8081?
- [ ] Thấy AFF Cup data?
- [ ] Không thấy MU/Liverpool?
- [ ] ✅ SUCCESS!

---

## 🎉 **XONG!**

Database đã được dọn sạch.
Dữ liệu AFF Cup đã được insert.
Home page hiển thị đúng.

**Bây giờ bạn có một ứng dụng bóng đá AFF Cup hoàn chinh! 🚀**

---

**Bất kỳ thắc mắc? Hãy kiểm tra lại các file:**
- 📖 `TÓM_TẮT_HOÀN_THÀNH.md`
- 📖 `CODE_THAY_ĐỔI_CHI_TIẾT.md`
- 📖 `QUICK_START.md`

