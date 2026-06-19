# 🚀 QUICK START - Tích Hợp API Football (Bước 3)

## ⚡ 5 Bước Khởi Động Nhanh

### **Bước 1: Cấu Hình API Key**

Mở file `src/main/resources/application.properties`:

```properties
api.football.key=YOUR_API_KEY_HERE
```

Thay `YOUR_API_KEY_HERE` bằng API key thực từ https://www.api-football.com/

**Ví dụ:**
```properties
api.football.key=c1d2e3f4g5h6i7j8k9
```

---

### **Bước 2: Khởi Động Ứng Dụng**

```bash
./gradlew bootRun
```

Chờ cho đến khi thấy:
```
... Started BongdaApplication in XX.XXX seconds
```

---

### **Bước 3: Trigger Fetch API**

**Option A: Dùng cURL**
```bash
curl -X POST http://localhost:8081/api/admin/football-api/fetch-matches
```

**Option B: Dùng Postman**
- URL: `http://localhost:8081/api/admin/football-api/fetch-matches`
- Method: `POST`
- Click **Send**

**Option C: Dùng Thunder Client (VS Code)**
- Extension: Thunder Client
- URL: `http://localhost:8081/api/admin/football-api/fetch-matches`
- Method: `POST`
- Click **Send**

---

### **Bước 4: Kiểm Tra Logs**

Trong console output, tìm các dòng như:

```
Successfully fetched response from API. Parsing fixtures...
Found X fixtures to process

Created new tournament: Premier League (API ID: 2)
Created new team: Manchester United (API ID: 33)
Created new team: Manchester City (API ID: 50)
Successfully saved match: Manchester United vs Manchester City on 2024-09-10T20:00
```

---

### **Bước 5: Kiểm Tra Database**

Dùng database client (MySQL Workbench, DBeaver, etc.) hoặc command line:

```sql
-- Xem tournaments mới
SELECT id, api_id, name, year FROM tournaments LIMIT 10;

-- Xem teams mới
SELECT id, api_id, name, logo_url FROM teams LIMIT 10;

-- Xem matches mới
SELECT id, fixture_id, home_team_id, away_team_id, match_date, home_score, away_score 
FROM matches LIMIT 10;
```

---

## ✅ Kết Quả Mong Đợi

Sau khi chạy, bạn sẽ thấy:

✓ Dữ liệu tournament từ API được lưu vào DB  
✓ Dữ liệu team được tạo tự động (find-or-create)  
✓ Trận đấu được lưu với fixture_id unique  
✓ Logs in console chi tiết mỗi bước  
✓ Không có lỗi, không có exception  

---

## 🔧 Troubleshooting

### ❌ "Invalid API key"
**Giải pháp:**
- Kiểm tra API key có chính xác?
- Truy cập https://www.api-football.com/ để lấy key mới
- Thay trong `application.properties`

### ❌ "Connection refused"
**Giải pháp:**
- Kiểm tra app có chạy? (bootRun)
- Port 8081 có free?
- Firewall có block?

### ❌ "No fixtures in response"
**Giải pháp:**
- API endpoint có hợp lệ?
- League ID có đúng?
- Thay `AFF_CUP_ID` bằng league ID thực trong URL

### ❌ "Duplicate key 'fixture_id'"
**Giải pháp:**
- Bình thường! Có nghĩa fixture đã tồn tại
- Lần fetch tiếp theo sẽ skip (find-or-create logic)

---

## 📂 File Quan Trọng

| File | Chức Năng |
|------|---------|
| `FootballApiService.java` | Main logic fetch & process |
| `FootballApiController.java` | HTTP endpoint trigger |
| `application.properties` | API key config |
| DTO files (11 files) | JSON mapping |
| Entity updates | Add apiId, fixtureId |

---

## 🎯 Tiếp Theo (Optional)

1. **Auto-fetch mỗi đêm:**
   ```java
   @Scheduled(cron = "0 0 2 * * *") // 2 AM mỗi ngày
   public void fetchEveryNight() {
       footballApiService.fetchUpcomingMatches();
   }
   ```

2. **Batch fetch multiple leagues:**
   ```java
   footballApiService.fetchUpcomingMatches("league=2"); // Premier League
   footballApiService.fetchUpcomingMatches("league=39"); // Serie A
   ```

3. **Update live scores:**
   ```java
   // Fetch matches có status = LIVE
   footballApiService.fetchLiveMatches();
   ```

---

## 📞 Support

- Xem logs chi tiết: `tail -f app.log`
- Check DB queries: `application.properties` → `spring.jpa.show-sql=true`
- Debug API response: Thêm breakpoint trong `FootballApiService`

---

**Hoàn tất! Dữ liệu API đã tích hợp vào hệ thống. 🎉**

Mỗi lần gọi endpoint, hệ thống sẽ:
1. ✓ Fetch dữ liệu từ API-Football
2. ✓ Tự động tạo Tournaments/Teams nếu chưa có
3. ✓ Lưu Matches vào database
4. ✓ Skip nếu match đã tồn tại (tránh duplicate)
5. ✓ Log tất cả operations để bạn dễ debug

