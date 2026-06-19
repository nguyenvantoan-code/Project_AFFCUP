# 🚀 Hướng dẫn Dọn sạch Database & Chạy lại với dữ liệu AFF Cup

## ✅ Các file đã được sửa:

### 1. `application.properties`
```properties
spring.jpa.hibernate.ddl-auto=create  # ← Đã thay đổi từ 'update' thành 'create'
```
**Tác dụng**: Spring Boot sẽ xóa sạch tất cả bảng cũ và tạo lại từ đầu

### 2. `DataSeeder.java` - Dữ liệu AFF Cup mới
Các dữ liệu được thêm:

**🏆 Đội tuyển (4 đội):**
- Việt Nam (VIE)
- Thái Lan (THA)
- Malaysia (MAS)
- Indonesia (INA)

**⚽ Cầu thủ (5 cầu thủ):**
- Lê Công Vinh (Việt Nam, FWD, 9 bàn, 2 kiến tạo)
- Nguyễn Quang Hải (Việt Nam, MID, 3 bàn, 4 kiến tạo)
- Chanathip Songkrasin (Thái Lan, MID, 5 bàn, 3 kiến tạo)
- Safri Silalam (Malaysia, DEF)
- Bambang Subianto (Indonesia, GK)

**🎯 Giải đấu (2 giải):**
- AFF Cup 2008 (Việt Nam vô địch, Thái Lan á quân)
- AFF Cup 2018 (Việt Nam vô địch, Malaysia á quân)

**🏅 Vinh danh:**
- Golden Boot 2008: Lê Công Vinh (6 bàn)
- Best Player 2008: Lê Công Vinh
- Golden Boot 2018: Nguyễn Quang Hải (5 bàn)
- Best Young Player 2018: Nguyễn Quang Hải

**⌚ Trận đấu (3 trận):**
- AFF 2008 Final: Việt Nam 1-0 Thái Lan (29/12/2008)
- AFF 2018 Final 2nd Leg: Việt Nam 1-0 Malaysia (15/12/2018)
- AFF 2018 Semifinal: Việt Nam 2-1 Indonesia (11/12/2018)

### 3. `home.html` - ✅ Verified Clean
Tất cả dữ liệu động:
- ✓ Lịch sử giải đấu: `th:each="t : ${tournaments}"`
- ✓ Top ghi bàn: `th:each="p, iterStat : ${topScorers}"`
- ✓ Vinh danh: `th:each="a : ${awards}"`
- ✓ Trận đấu: `th:each="m : ${matches}"`
- ✓ Không có: "Manchester United", "Liverpool", "Haaland", v.v.

---

## 🔧 Các bước chạy lại (Dọn sạch Database):

### **Bước 1: Dọng dài database**

Vì `application.properties` đã được thay đổi `ddl-auto=create`, bước tiếp theo chỉ cần khởi động lại ứng dụng.

### **Bước 2: Khởi động ứng dụng**

**Cách 1: Sử dụng Gradle (Recommended)**
```bash
cd C:\Users\Toan\Downloads\bongda\bongda

# Windows (PowerShell)
.\gradlew bootRun

# hoặc Windows (CMD)
gradlew bootRun
```

**Cách 2: Sử dụng IDE (IntelliJ)**
1. Open project
2. Right-click `BongdaApplication.java`
3. Click "Run 'BongdaApplication.main()'"

**Cách 3: Build JAR & Run**
```bash
.\gradlew clean build
java -jar build/libs/bongda-0.0.1-SNAPSHOT.jar
```

### **Bước 3: Xem log khi khởi động**

Khi ứng dụng khởi động, bạn sẽ thấy:
```
...
Hibernate: drop table if exists tournaments
Hibernate: drop table if exists teams
Hibernate: drop table if exists players
...
Hibernate: create table tournaments (...)
Hibernate: create table teams (...)
Hibernate: create table players (...)
...
[DataSeeder] Seeding AFF Cup data...
```

✅ **Nếu thấy các log này = Database đã được tạo lại thành công!**

### **Bước 4: Truy cập trang chủ**

```
http://localhost:8081
```

Bạn sẽ thấy:
- ✅ Hero Banner: "Chào mừng đến AFF Cup"
- ✅ Kỳ giải gần nhất: AFF Cup 2018 (Việt Nam vô địch)
- ✅ Lịch sử giải: 2 card hiển thị 2008 & 2018
- ✅ Vinh danh: Lê Công Vinh & Nguyễn Quang Hải
- ✅ Top ghi bàn: 5 cầu thủ ghi bàn nhiều nhất
- ✅ Trận đấu nổi bật: 3 trận đấu AFF Cup
- ❌ **KHÔNG CÓ**: MU, Liverpool, Haaland, v.v.

---

## ⚠️ Quan trọng: Sau khi dọn xong!

**Sau khi khởi động thành công & xác nhận dữ liệu đúng:**

1. **Dừng ứng dụng** (Ctrl+C)

2. **Đổi lại `application.properties`:**
```properties
spring.jpa.hibernate.ddl-auto=update  # ← Từ 'create' thành 'update'
```

3. **Lý do**: 
   - `create` chỉ dùng 1 lần duy nhất để reset
   - `update` an toàn cho development (giữ dữ liệu, chỉ update schema)

4. **Khởi động lại ứng dụng:**
```bash
.\gradlew bootRun
```

---

## 🔍 Troubleshooting:

| Vấn đề | Giải pháp |
|-------|----------|
| Database vẫn chứa dữ liệu cũ | Kiểm tra `ddl-auto=create` và xoá file `build/` trước khi build lại |
| Vẫn thấy "Manchester United" | Clear browser cache (Ctrl+Shift+Delete) hoặc F12 xoá local storage |
| Port 8081 đã được sử dụng | Đổi port trong `application.properties`: `server.port=8082` |
| MySQL connection failed | Kiểm tra MySQL server đang chạy, username/password đúng |

---

## 📊 Dữ liệu được insert:

```sql
-- Teams
INSERT INTO teams VALUES (...) -- Việt Nam, Thái Lan, Malaysia, Indonesia

-- Players (với goals & assists)
INSERT INTO players VALUES (... Lê Công Vinh, 9, 6 bàn, 2 kiến tạo ...)

-- Tournaments
INSERT INTO tournaments VALUES (... AFF Cup 2008, Champion: Vietnam ...)
INSERT INTO tournaments VALUES (... AFF Cup 2018, Champion: Vietnam ...)

-- Matches
INSERT INTO matches VALUES (... Vietnam 1-0 Thailand, 29/12/2008 ...)
INSERT INTO matches VALUES (... Vietnam 1-0 Malaysia, 15/12/2018 ...)
INSERT INTO matches VALUES (... Vietnam 2-1 Indonesia, 11/12/2018 ...)

-- Awards
INSERT INTO awards VALUES (... GOLDEN_BOOT, Lê Công Vinh, 6 ...)
INSERT INTO awards VALUES (... BEST_YOUNG_PLAYER, Nguyễn Quang Hải ...)
```

---

## ✨ Kết quả dự kiến:

**Home Page sẽ hiển thị:**
```
┌─────────────────────────────────────────┐
│ 🎉 HERO BANNER: Chào mừng AFF Cup      │
├─────────────────────────────────────────┤
│ 📌 Latest: AFF Cup 2018                │
│    Location: Singapore                  │
│    Champion: Việt Nam                   │
├─────────────────────────────────────────┤
│ 🏆 TOURNAMENT HISTORY                   │
│   ├─ 2008 (Việt Nam vô địch)           │
│   └─ 2018 (Việt Nam vô địch)           │
├─────────────────────────────────────────┤
│ 🥇 AWARDS & TOP SCORERS                │
│   Lê Công Vinh (Golden Boot)            │
│   Nguyễn Quang Hải (5 bàn)              │
├─────────────────────────────────────────┤
│ ⚽ FEATURED MATCHES                     │
│   Vietnam 1-0 Thailand (29/12/2008)     │
│   Vietnam 1-0 Malaysia (15/12/2018)     │
│   Vietnam 2-1 Indonesia (11/12/2018)    │
└─────────────────────────────────────────┘
```

---

## 📝 Checklist:

- [ ] Sửa `application.properties` → `ddl-auto=create` ✓
- [ ] Cập nhật `DataSeeder.java` ✓
- [ ] Kiểm tra `home.html` không có hardcode ✓
- [ ] Khởi động ứng dụng
- [ ] Xác nhận dữ liệu AFF Cup hiển thị đúng
- [ ] Dừng ứng dụng
- [ ] Đổi lại `ddl-auto=update`
- [ ] Khởi động lại

---

Hãy chạy ngay và báo cho tôi kết quả! 🚀

