# 🎯 Hướng dẫn Cập nhật Home.html & Layout.html - Bootstrap 5 Modern UI/UX

## ✅ Các thay đổi đã được thực hiện:

### 1️⃣ **Viết lại Home.html** (`src/main/resources/templates/home.html`)
   
**Thay đổi chính:**
- ✨ **Hero Banner**: Tạo vùng banner lớn với gradient màu Đỏ (AFF) & Xanh dương
- 🎨 **Layout Bootstrap 5**: Sử dụng Grid system (col-md-6, col-lg-4) thay vì layout cũ
- 🔄 **Loại bỏ Hardcode**: Hoàn toàn dùng Thymeleaf template để lặp dữ liệu
- 📋 **Lịch sử Giải đấu**: Dùng `th:each="t : ${tournaments}"` để hiển thị:
  - `${t.year}` - Năm giải
  - `${t.season}` - Mùa giải
  - `${t.hostCountry}` - Quốc gia đăng cai
  - `${t.championTeam.name}` - Tên đội vô địch
  - `${t.runnerUpTeam.name}` - Tên đội á quân
- 🏆 **Vinh danh cá nhân**: Hiển thị Awards từ `latest tournament`
  - `${a.awardType}` - Loại vinh danh (GOLDEN_BOOT, BEST_PLAYER, v.v.)
  - `${a.player.name}` - Tên cầu thủ
  - `${a.description}` - Mô tả vinh danh
- ⚽ **Top ghi bàn**: Lặp danh sách từ `${topScorers}`
  - `${p.name}` - Tên cầu thủ
  - `${p.goals}` - Số bàn ghi
  - `${p.assists}` - Số kiến tạo
  - `${p.team.name}` - Tên đội

### 2️⃣ **Cập nhật Layout.html** (`src/main/resources/templates/layout.html`)

**Nâng cấp UI/UX:**
- 📱 Navbar cố định (sticky-top) với gradient
- 🎨 Footer hiện đại với màu gradient xanh
- ✨ Custom styling cho buttons, badges, alerts
- 🌐 Responsive design cho mobile
- 🎯 Thêm navigation links: Trang chủ, Danh sách trận đấu, Các đội, Xếp hạng

### 3️⃣ **Cập nhật CSS** (`src/main/resources/static/css/style.css`)

**Thêm animations & effects:**
- `slideInDown` - Hero banner trượt xuống
- `fadeInUp` - Sections hiện lên
- `pulse` - Icon nhấp nháy
- Card hover animations với transform
- Badge styles cho các loại vinh danh
- Responsive adjustments cho mobile

### 4️⃣ **Cấu hình Database** (`src/main/resources/application.properties`)

Cấu hình Hibernate DDL Auto:
```properties
# Use 'create' to reset database completely (drops all tables)
# Use 'update' for normal development (keeps existing data)
spring.jpa.hibernate.ddl-auto=update
```

---

## 📊 Dữ liệu từ HomeController:

Controller truyền các dữ liệu sau sang Template:

```java
// Danh sách 4 trận đấu gần nhất
model.addAttribute("matches", ...);

// Tất cả các kỳ giải 
model.addAttribute("tournaments", ...);

// Kỳ giải mới nhất
model.addAttribute("latestTournament", ...);

// Vinh danh của kỳ giải mới nhất
model.addAttribute("awards", ...);

// 5 cầu thủ ghi bàn nhiều nhất
model.addAttribute("topScorers", ...);
```

---

## 🔧 Hướng dẫn sử dụng:

### **Chạy bình thường (giữ dữ liệu cũ):**
```properties
spring.jpa.hibernate.ddl-auto=update
```
- Database sẽ được cập nhật theo các entity
- Dữ liệu cũ được giữ lại

### **Dọn sạch Database (xóa tất cả & tạo lại):**

1. **Mở file:** `src/main/resources/application.properties`

2. **Thay đổi dòng 10:**
```properties
# Từ: update
# Thành:
spring.jpa.hibernate.ddl-auto=create
```

3. **Khởi động ứng dụng:**
```bash
./gradlew bootRun
```
hoặc chạy trực tiếp trong IDE

4. **Sau khi khởi động thành công:**
   - Database sẽ được tạo lại hoàn toàn
   - Tất cả các table sẽ được recreate từ entities
   - Dữ liệu cũ sẽ bị xóa

5. **Đổi lại thông thường:**
```properties
spring.jpa.hibernate.ddl-auto=update
```

> ⚠️ **CẢNH BÁO**: Sử dụng `create` sẽ **XÓA TẤT CẢ DỮ LIỆU**. Chỉ sử dụng để dọn sạch development!

---

## 📝 Template Tags Được Sử Dụng:

| Tag | Mục đích |
|-----|---------|
| `th:each="t : ${tournaments}"` | Lặp qua danh sách giải đấu |
| `th:if="${latestTournament != null}"` | Hiển thị nếu có giải mới nhất |
| `th:text="${...}"` | Hiển thị giá trị biến |
| `th:href="@{/matches}"` | Tạo URL được Spring quản lý |
| `th:classappend="${condition ? 'class1' : 'class2'}"` | Điều kiện CSS class |
| `${#temporals.format(date, 'dd/MM/yyyy')}` | Format ngày tháng |

---

## 🎨 Thiết kế UI/UX Highlights:

✨ **Hero Banner:**
- Gradient: Các màu AFF (Đỏ → Xanh dương)
- Kiểu chữ lớn, rõ ràng, căn giữa
- Button call-to-action

🎴 **Card Design:**
- Border-radius: 12px
- Shadow effect trên hover
- Gradient header cho card tournament

📱 **Responsive:**
- Mobile-first approach
- Breakpoints: xs, sm, md, lg, xl
- Collapse navbar trên mobile

🎯 **Color Scheme:**
- Primary: #0b3d91 (AFF Blue)
- Danger: #d62828 (AFF Red)
- Secondary: #ffc107 (Gold)

---

## 🚀 Testing:

Sau khi cập nhật, hãy kiểm tra:

1. ✅ Truy cập http://localhost:8081
2. ✅ Kiểm tra Hero Banner hiển thị đúng
3. ✅ Kiểm tra danh sách giải đấu (phải là từ database)
4. ✅ Kiểm tra Top ghi bàn & Vinh danh hiển thị đúng
5. ✅ Kiểm tra responsive trên mobile view
6. ✅ Không có error trong Console

---

## 📌 File Changes Summary:

| File | Thay đổi |
|------|---------|
| `home.html` | ✅ Hoàn toàn viết lại |
| `layout.html` | ✅ Cập nhật navbar & footer |
| `style.css` | ✅ Thêm animations & new styles |
| `application.properties` | ✅ Thêm comment cấu hình DDL |

---

## ❓ Troubleshooting:

**Q: Database không auto-create?**
A: Đảm bảo MySQL server đang chạy & credentials đúng trong `application.properties`

**Q: Home page không load dữ liệu?**
A: Kiểm tra HomeController có inject các Service không? Check logs xem có error không?

**Q: CSS không áp dụng?**
A: Clear browser cache (Ctrl+Shift+Delete) hoặc F5 refresh hard reload

---

Chúc bạn thành công! 🎉

