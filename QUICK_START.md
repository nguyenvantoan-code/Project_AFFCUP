# ⚡ Quick Start - Khởi động ngay

## ✅ Tất cả đã sẵn sàng! (3 bước xong)

### 📋 Checklist hoàn thành:

- ✅ `application.properties` - Set `ddl-auto=create`
- ✅ `DataSeeder.java` - Insert dữ liệu AFF Cup
- ✅ `home.html` - Verified 100% clean (không hardcode)

---

## 🚀 Bước tiếp theo - Chỉ 3 bước:

### **1️⃣ Mở Terminal/PowerShell**

```bash
cd C:\Users\Toan\Downloads\bongda\bongda
```

### **2️⃣ Chạy ứng dụng**

```bash
.\gradlew bootRun
```

**⏳ Chờ ~30-60 giây cho lần chạy đầu tiên**

Khi hoàn thành, bạn sẽ thấy:
```
Tomcat started on port(s): 8081 (http)
Started BongdaApplication in ... seconds
```

### **3️⃣ Truy cập trang chủ**

Mở trình duyệt:
```
http://localhost:8081
```

---

## 🎯 Kỳ vọng thấy:

✅ **Hero Banner** - Chào mừng AFF Cup (Gradient Đỏ-Xanh)

✅ **Latest Tournament Block** - AFF Cup 2018 (Việt Nam vô địch)

✅ **Tournament History** - 2 card:
- AFF Cup 2008 (Việt Nam vô địch)
- AFF Cup 2018 (Việt Nam vô địch)

✅ **Awards & Top Scorers** - Lê Công Vinh & Nguyễn Quang Hải

✅ **Featured Matches** - 3 trận đấu AFF Cup

✅ **NO MU, Liverpool, Haaland, etc.** ✓

---

## ❌ Nếu vẫn thấy dữ liệu cũ:

### **Kiểm tra:**

1. **Xác nhận `application.properties`:**
   ```properties
   spring.jpa.hibernate.ddl-auto=create
   ```

2. **Xóa cache & rebuild:**
   ```bash
   .\gradlew clean bootRun
   ```

3. **Xóa browser cache:**
   - Ctrl+Shift+Delete
   - Chọn "Clear all"
   - Refresh F5

4. **Xoá MySQL data (Nuclear option):**
   ```bash
   # Delete database & recreate
   mysql -u root -p
   DROP DATABASE bongda_db;
   CREATE DATABASE bongda_db;
   EXIT;
   
   # Then run:
   .\gradlew clean bootRun
   ```

---

## 📊 Dữ liệu được thêm:

**Teams (4):** Việt Nam, Thái Lan, Malaysia, Indonesia

**Players (5):** 
- Lê Công Vinh (9 bàn, FWD)
- Nguyễn Quang Hải (3 bàn, MID)
- Chanathip (5 bàn, MID)
- + 2 thủ thành

**Tournaments (2):** AFF 2008 & 2018

**Matches (3):** VN vs THA, VN vs MAS, VN vs INA

**Awards (4):** Golden Boot, Best Player, Best Young Player

---

## 🔧 Khi hoàn thành xong:

### **Dừng ứng dụng:**
```bash
Ctrl+C
```

### **Đổi lại để bảo toàn dữ liệu:**
```properties
# Trong application.properties, thay:
spring.jpa.hibernate.ddl-auto=create

# Thành:
spring.jpa.hibernate.ddl-auto=update
```

### **Khởi động lại:**
```bash
.\gradlew bootRun
```

---

## 📞 Liên hệ nếu gặp sự cố:

| Vấn đề | Giải pháp |
|-------|----------|
| Lỗi connection MySQL | Bật MySQL Server |
| Port 8081 bị dùng | Đổi `server.port=8082` |
| Gradle build fail | Xoá folder `build`, chạy lại |
| Still see old data | Run `.\gradlew clean bootRun` |

---

## ✨ Final Checklist:

- [ ] Terminal đã mở?
- [ ] Chạy `.\gradlew bootRun`?
- [ ] Chờ app khởi động?
- [ ] http://localhost:8081 hiển thị AFF Cup?
- [ ] Không còn MU/Liverpool/Haaland?
- [ ] ✅ Success!

**Hãy báo cho tôi kết quả! 🚀**

