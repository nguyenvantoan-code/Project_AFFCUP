# Hướng Dẫn Integration API Bóng Đá - Bước 3 Hoàn Thành

## 📋 Tóm Tắt Những Gì Đã Thực Hiện

Chúng tôi đã hoàn thành bước 3 tích hợp dữ liệu từ external API (api-football) với logic find-or-create cho teams và tournaments.

### 1. **Các DTO Classes Được Tạo** (Mapping JSON → Java Objects)

```
src/main/java/com/rikkie/bongda/dto/
├── FixtureResponseDto.java       # Response wrapper từ API
├── FixtureDto.java               # Single fixture (trận đấu)
├── FixtureInfoDto.java           # Chi tiết về fixture (id, date, venue, status)
├── ApiTeamDto.java               # Thông tin team từ API (id, name, logo)
├── TeamsDto.java                 # Wrapper cho home/away teams
├── LeagueDto.java                # Thông tin giải đấu (id, name, season, logo)
├── GoalsDto.java                 # Điểm số (home/away)
├── ScoreDto.java                 # Chi tiết score (halftime, fulltime, extratime, penalty)
├── HalfScoreDto.java             # Score của một khoảng thời gian
├── VenueDto.java                 # Thông tin sân vận động
└── StatusDto.java                # Trạng thái trận đấu
```

**Tất cả DTO đều dùng:**
- `@Data` từ Lombok (tự sinh getter/setter)
- `@JsonIgnoreProperties(ignoreUnknown = true)` để bỏ qua các field thừa từ API

---

### 2. **Cập Nhật Entity Models**

#### **Team Entity** (Team.java)
- ✅ Thêm field `apiId` (Long, unique) để lưu ID từ external API
- Dùng để tìm team đã tồn tại khi fetch từ API

#### **Tournament Entity** (Tournament.java)
- ✅ Thêm field `apiId` (Long, unique) để lưu ID từ external API
- Dùng để tìm tournament đã tồn tại khi fetch từ API

#### **Match Entity** (Match.java)
- ✅ Thêm field `fixtureId` (Long, unique) để lưu ID của fixture từ API
- Tránh tạo duplicate match khi API được gọi nhiều lần

---

### 3. **Cập Nhật Repository Classes**

#### **TeamRepository**
```java
Optional<Team> findByApiId(Long apiId);
```

#### **TournamentRepository**
```java
Optional<Tournament> findByApiId(Long apiId);
```

#### **MatchRepository**
```java
Optional<Match> findByFixtureId(Long fixtureId);
```

---

### 4. **Service - FootballApiService.java**

**Chức năng chính:**

1. **`fetchUpcomingMatches()`** - Method tính năng chính
   - Gọi external API GET tới URL: `https://v3.football.api-sports.io/fixtures?league=AFF_CUP_ID`
   - Thiết lập header `x-apisports-key` với API key từ `application.properties`
   - Parse JSON response thành `FixtureResponseDto`
   - Xử lý từng fixture

2. **`findOrCreateTournament(FixtureDto)`**
   - Tìm kiếm tournament bằng `apiId`
   - **Nếu không tồn tại:** Tạo tournament mới với thông tin từ API (name, season, country, logo)
   - Lưu xuống DB và log

3. **`findOrCreateTeam(ApiTeamDto)`**
   - Tìm kiếm team bằng `apiId`
   - **Nếu không tồn tại:** Tạo team mới với thông tin từ API (name, logo)
   - Lưu xuống DB và log

4. **`mapFixtureToMatch(...)`**
   - Chuyển FixtureDto thành Match entity
   - Lấy home team, away team, tournament từ bước find-or-create
   - Chuyển đổi timestamp (Unix epoch) → LocalDateTime
   - Map status từ API format (TBD, LIVE, FT, AET, PEN) → MatchStatus enum (UPCOMING, LIVE, FINISHED)
   - Lấy score từ `goals` hoặc `fulltime score`
   - Lấy venue/stadium từ fixture

5. **Logging được gắn @Slf4j**
   - Log mỗi khi **tạo tournament mới** → `log.info("Created new tournament: ...")`
   - Log mỗi khi **tạo team mới** → `log.info("Created new team: ...")`
   - Log mỗi khi **lưu match thành công** → `log.info("Successfully saved match: ...")`
   - Log lỗi với full exception stack trace

---

### 5. **RestTemplate & ObjectMapper Bean** (RestTemplateConfig.java)

```java
@Bean
public RestTemplate restTemplate() { ... }

@Bean
public ObjectMapper objectMapper() { ... }
```

---

### 6. **Controller Endpoint** (FootballApiController.java)

**Endpoint:** `POST /api/admin/football-api/fetch-matches`

**Mục đích:** Cho phép bạn trigger fetch dữ liệu từ API thông qua HTTP request

**Response:**
- ✅ Thành công: `{ "message": "Successfully fetched and saved matches from external API" }`
- ❌ Lỗi: `{ "message": "Error: ..." }`

---

### 7. **Cấu Hình application.properties**

Thêm vào file `src/main/resources/application.properties`:

```properties
# ==================== EXTERNAL API ====================
# Football API key for external calls (example: api-football / apisports)
# Replace the value below with your real API key. The service injects this using @Value("${api.football.key}").
api.football.key=YOUR_API_KEY_HERE
```

**Hướng dẫn:**
1. Truy cập https://www.api-football.com/ để lấy API key miễn phí
2. Thay `YOUR_API_KEY_HERE` bằng API key thực của bạn
3. Khi app khởi động, Spring sẽ inject key này vào `FootballApiService` qua `@Value`

---

## 🚀 Cách Sử Dụng

### **Cách 1: Gọi từ HTTP Request (Dễ nhất)**

Mở **Postman**, **cURL**, hoặc **Thunder Client** và gửi request:

```bash
POST http://localhost:8081/api/admin/football-api/fetch-matches
```

**cURL example:**
```bash
curl -X POST http://localhost:8081/api/admin/football-api/fetch-matches
```

### **Cách 2: Gọi từ Code (Java)**

```java
@Autowired
private FootballApiService footballApiService;

// Somewhere in your code:
footballApiService.fetchUpcomingMatches();
```

### **Cách 3: Tự động khi App Khởi Động (Optional)**

Tạo `CommandLineRunner` bean:

```java
@Bean
public CommandLineRunner fetchOnStartup(FootballApiService footballApiService) {
    return args -> {
        log.info("Fetching latest matches from API on startup...");
        footballApiService.fetchUpcomingMatches();
    };
}
```

---

## 📝 Luồng Xử Lý Chi Tiết

```
1. Gọi fetchUpcomingMatches()
   ↓
2. HTTP GET request tới API-Football
   ↓
3. Parse JSON response → FixtureResponseDto
   ↓
4. Lặp qua từng FixtureDto:
   ├─ Kiểm tra fixture đã tồn tại? (findByFixtureId)
   │  └─ Nếu có: Skip (tránh duplicate)
   ├─ Find-or-Create Tournament (bằng apiId)
   ├─ Find-or-Create Home Team (bằng apiId)
   ├─ Find-or-Create Away Team (bằng apiId)
   ├─ Map DTO → Match Entity
   └─ Save Match → Database
   ↓
5. Log success/error cho từng step
```

---

## ✅ Testing Checklist

- [ ] **Compile thành công:** `./gradlew compileJava` ✓
- [ ] **Có API key?** Thay đúng API key vào `application.properties`
- [ ] **App khởi động:** `./gradlew bootRun`
- [ ] **Gọi endpoint:** `POST /api/admin/football-api/fetch-matches`
- [ ] **Check logs:** Xem có log "Created new tournament", "Created new team", "Successfully saved match"?
- [ ] **Check DB:** Kiểm tra tables `tournaments`, `teams`, `matches` có dữ liệu mới?

---

## 🛠️ Các Field Được Lưu

### **Tournament**
- `apiId` - ID từ API
- `name` - Tên giải (VD: "Premier League", "AFF Championship")
- `season` - Season/năm
- `year` - Năm
- `country` - Quốc gia
- `logoUrl` - Logo giải đấu

### **Team**
- `apiId` - ID từ API
- `name` - Tên đội
- `logoUrl` - Logo đội

### **Match**
- `fixtureId` - ID fixture từ API (unique, tránh duplicate)
- `homeTeam` - Đội nhà
- `awayTeam` - Đội khách
- `tournament` - Giải đấu
- `matchDate` - Thời gian trận (chuyển từ Unix timestamp)
- `homeScore` - Bàn thắng nhà
- `awayScore` - Bàn thắng khách
- `status` - Trạng thái (UPCOMING, LIVE, FINISHED)
- `stadium` - Sân vận động
- `round` - Vòng đấu

---

## 🐛 Lỗi Thường Gặp & Cách Khắc Phục

### **"Cannot connect to API"**
- ✅ Kiểm tra API key có đúng không?
- ✅ Kiểm tra internet connection
- ✅ API endpoint có hợp lệ không? (URL có thể thay đổi)

### **"Duplicate entry for unique key 'fixture_id'"**
- ✅ Đó là bình thường - API được gọi lần thứ 2 sẽ skip vì `fixtureId` đã tồn tại
- ✅ Code đã xử lý việc này trong `findByFixtureId` check

### **"API key is missing or invalid"**
- ✅ Log sẽ báo "api.football.key" property không tìm thấy
- ✅ Kiểm tra `application.properties` đã có property này chưa?
- ✅ API key đã được set đúng chưa?

---

## 🎯 Tiếp Theo (Optional Enhancements)

1. **Scheduled Task:** Fetch dữ liệu tự động mỗi giờ/ngày
   ```java
   @Scheduled(cron = "0 0 * * * *") // Mỗi ngày lúc 0:00
   public void fetchMatchesScheduled() { ... }
   ```

2. **Error Handling:** Retry logic khi API fail

3. **Partial Updates:** Update trận đấu đang diễn (LIVE) mà không tạo mới

4. **Webhook:** Trigger từ external source thay vì HTTP endpoint

5. **Caching:** Cache response từ API để giảm request

---

## 📞 Câu Hỏi?

Nếu có vấn đề gì, hãy kiểm tra:
1. Console logs (tìm "ERROR" hoặc "Exception")
2. Database logs
3. HTTP status code từ API
4. Cấu hình trong `application.properties`

---

**Hoàn thành! 🎉 Tính năng tích hợp API Football đã sẵn sàng sử dụng.**

