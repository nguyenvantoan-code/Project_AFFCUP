# 📝 Code Thay đổi - Tóm tắt chi tiết

## 1️⃣ application.properties - Cấu hình Database

**File:** `src/main/resources/application.properties`

```properties
# ==================== JPA / HIBERNATE ====================
# IMPORTANT: Use 'create' to reset database completely (drops all tables and recreates)
# Use 'update' for normal development (safer, keeps existing data)
# After this run, change back to 'update' for safety
spring.jpa.hibernate.ddl-auto=create
spring.jpa.show-sql=false
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
```

**Thay đổi chính:**
- ✅ `ddl-auto=create` (từ `update`)
- ✅ `show-sql=false` (tắt SQL logs để output sạch hơn)

---

## 2️⃣ DataSeeder.java - Dữ liệu AFF Cup

**File:** `src/main/java/com/rikkie/bongda/config/DataSeeder.java`

### Toàn bộ code:

```java
package com.rikkie.bongda.config;

import com.rikkie.bongda.entity.*;
import com.rikkie.bongda.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired private TournamentRepository tournamentRepository;
    @Autowired private TeamRepository teamRepository;
    @Autowired private PlayerRepository playerRepository;
    @Autowired private MatchRepository matchRepository;
    @Autowired private MatchEventRepository matchEventRepository;
    @Autowired private AwardRepository awardRepository;

    @Override
    public void run(String... args) throws Exception {
        if (tournamentRepository.count() > 0) return; // already seeded

        // ===== CREATE TEAMS (4 đội) =====
        Team vietnam = Team.builder()
                .name("Việt Nam")
                .shortName("VIE")
                .logoUrl("https://via.placeholder.com/150?text=Vietnam")
                .stadium("Mỹ Đình")
                .coach("Park Hang-seo")
                .foundedYear(1954)
                .city("Hà Nội")
                .build();

        Team thailand = Team.builder()
                .name("Thái Lan")
                .shortName("THA")
                .logoUrl("https://via.placeholder.com/150?text=Thailand")
                .stadium("Rajamangala")
                .coach("Akira Nishino")
                .foundedYear(1916)
                .city("Bangkok")
                .build();

        Team malaysia = Team.builder()
                .name("Malaysia")
                .shortName("MAS")
                .logoUrl("https://via.placeholder.com/150?text=Malaysia")
                .stadium("Merdeka")
                .coach("Tan Cheng Hoe")
                .foundedYear(1921)
                .city("Kuala Lumpur")
                .build();

        Team indonesia = Team.builder()
                .name("Indonesia")
                .shortName("INA")
                .logoUrl("https://via.placeholder.com/150?text=Indonesia")
                .stadium("Gelora Bung Karno")
                .coach("Shin Tae-yong")
                .foundedYear(1930)
                .city("Jakarta")
                .build();

        teamRepository.saveAll(List.of(vietnam, thailand, malaysia, indonesia));

        // ===== CREATE PLAYERS (5 cầu thủ) =====
        Player leCongVinh = Player.builder()
                .name("Lê Công Vinh")
                .position(Player.Position.FWD)
                .jerseyNumber(9)
                .nationality("Việt Nam")
                .dateOfBirth(LocalDate.of(1985, 12, 10))
                .goals(6)
                .assists(2)
                .photoUrl("https://via.placeholder.com/100?text=Le+Cong+Vinh")
                .team(vietnam)
                .build();

        Player nguyenQuangHai = Player.builder()
                .name("Nguyễn Quang Hải")
                .position(Player.Position.MID)
                .jerseyNumber(19)
                .nationality("Việt Nam")
                .dateOfBirth(LocalDate.of(1997, 3, 23))
                .goals(3)
                .assists(4)
                .photoUrl("https://via.placeholder.com/100?text=Quang+Hai")
                .team(vietnam)
                .build();

        Player chanathip = Player.builder()
                .name("Chanathip Songkrasin")
                .position(Player.Position.MID)
                .jerseyNumber(10)
                .nationality("Thái Lan")
                .dateOfBirth(LocalDate.of(1991, 4, 22))
                .goals(5)
                .assists(3)
                .photoUrl("https://via.placeholder.com/100?text=Chanathip")
                .team(thailand)
                .build();

        Player safriSilalam = Player.builder()
                .name("Safri Silalam")
                .position(Player.Position.DEF)
                .jerseyNumber(3)
                .nationality("Malaysia")
                .dateOfBirth(LocalDate.of(1988, 5, 15))
                .goals(0)
                .assists(0)
                .photoUrl("https://via.placeholder.com/100?text=Safri")
                .team(malaysia)
                .build();

        Player bambangSubianto = Player.builder()
                .name("Bambang Subianto")
                .position(Player.Position.GK)
                .jerseyNumber(1)
                .nationality("Indonesia")
                .dateOfBirth(LocalDate.of(1990, 8, 20))
                .goals(0)
                .assists(0)
                .photoUrl("https://via.placeholder.com/100?text=Bambang")
                .team(indonesia)
                .build();

        playerRepository.saveAll(List.of(
                leCongVinh, nguyenQuangHai, chanathip, safriSilalam, bambangSubianto
        ));

        // ===== CREATE TOURNAMENTS (2 giải) =====
        Tournament t2008 = Tournament.builder()
                .year(2008)
                .season("AFF Cup 2008")
                .hostCountry("Việt Nam & Indonesia")
                .startDate(LocalDate.of(2008, 11, 17))
                .endDate(LocalDate.of(2008, 12, 29))
                .description("AFF Cup 2008 - Việt Nam lần đầu vô địch")
                .championTeam(vietnam)
                .runnerUpTeam(thailand)
                .build();

        Tournament t2018 = Tournament.builder()
                .year(2018)
                .season("AFF Cup 2018")
                .hostCountry("Singapore")
                .startDate(LocalDate.of(2018, 11, 8))
                .endDate(LocalDate.of(2018, 12, 15))
                .description("AFF Cup 2018 - Vinh quang lần thứ hai cho Việt Nam")
                .championTeam(vietnam)
                .runnerUpTeam(malaysia)
                .build();

        tournamentRepository.saveAll(List.of(t2008, t2018));

        // ===== CREATE MATCHES (3 trận) =====
        // Match 1: AFF 2008 Final - Vietnam vs Thailand
        Match final2008 = Match.builder()
                .homeTeam(vietnam)
                .awayTeam(thailand)
                .tournament(t2008)
                .matchDate(LocalDateTime.of(2008, 12, 29, 19, 30))
                .homeScore(1)
                .awayScore(0)
                .status(Match.MatchStatus.FINISHED)
                .stadium("Mỹ Đình")
                .round("Chung kết")
                .build();

        // Match 2: AFF 2018 Final 2nd Leg - Vietnam vs Malaysia
        Match final2018Leg2 = Match.builder()
                .homeTeam(vietnam)
                .awayTeam(malaysia)
                .tournament(t2018)
                .matchDate(LocalDateTime.of(2018, 12, 15, 19, 30))
                .homeScore(1)
                .awayScore(0)
                .status(Match.MatchStatus.FINISHED)
                .stadium("Mỹ Đình")
                .round("Chung kết lượt về")
                .build();

        // Match 3: AFF 2018 Semifinal - Vietnam vs Indonesia
        Match semifinal2018 = Match.builder()
                .homeTeam(vietnam)
                .awayTeam(indonesia)
                .tournament(t2018)
                .matchDate(LocalDateTime.of(2018, 12, 11, 19, 30))
                .homeScore(2)
                .awayScore(1)
                .status(Match.MatchStatus.FINISHED)
                .stadium("Mỹ Đình")
                .round("Bán kết lượt 1")
                .build();

        matchRepository.saveAll(List.of(final2008, final2018Leg2, semifinal2018));

        // ===== CREATE MATCH EVENTS =====
        // Goal Event: Lê Công Vinh in 2008 Final
        MatchEvent goalEvent2008 = MatchEvent.builder()
                .match(final2008)
                .eventType(MatchEvent.EventType.GOAL)
                .minute(94)
                .player(leCongVinh)
                .team(vietnam)
                .description("Lê Công Vinh đánh đầu ghi bàn ở phút 90+4 (bàn quyết định)")
                .build();

        // Goal Events: Nguyễn Quang Hải in 2018 Final 2nd Leg
        MatchEvent goalEvent2018 = MatchEvent.builder()
                .match(final2018Leg2)
                .eventType(MatchEvent.EventType.GOAL)
                .minute(7)
                .player(nguyenQuangHai)
                .team(vietnam)
                .description("Nguyễn Quang Hải mở tỷ số phút 7")
                .build();

        // Yellow Card Event
        MatchEvent yellowCard = MatchEvent.builder()
                .match(final2018Leg2)
                .eventType(MatchEvent.EventType.YELLOW_CARD)
                .minute(45)
                .player(safriSilalam)
                .team(malaysia)
                .description("Safri Silalam nhận thẻ vàng")
                .build();

        matchEventRepository.saveAll(List.of(goalEvent2008, goalEvent2018, yellowCard));

        // ===== CREATE AWARDS (4 vinh danh) =====
        // Award 1: Golden Boot 2008
        Award award2008GoldenBoot = Award.builder()
                .awardType(Award.AwardType.GOLDEN_BOOT)
                .tournament(t2008)
                .player(leCongVinh)
                .description("Vua phá lưới AFF Cup 2008")
                .value(6)
                .build();

        // Award 2: Best Player 2008
        Award award2008BestPlayer = Award.builder()
                .awardType(Award.AwardType.BEST_PLAYER)
                .tournament(t2008)
                .player(leCongVinh)
                .description("Cầu thủ xuất sắc nhất AFF Cup 2008")
                .value(null)
                .build();

        // Award 3: Golden Boot 2018
        Award award2018GoldenBoot = Award.builder()
                .awardType(Award.AwardType.GOLDEN_BOOT)
                .tournament(t2018)
                .player(nguyenQuangHai)
                .description("Vua phá lưới AFF Cup 2018")
                .value(5)
                .build();

        // Award 4: Best Young Player 2018
        Award award2018YoungPlayer = Award.builder()
                .awardType(Award.AwardType.BEST_YOUNG_PLAYER)
                .tournament(t2018)
                .player(nguyenQuangHai)
                .description("Cầu thủ trẻ hay nhất AFF Cup 2018")
                .value(null)
                .build();

        awardRepository.saveAll(List.of(
                award2008GoldenBoot, award2008BestPlayer,
                award2018GoldenBoot, award2018YoungPlayer
        ));

    }
}
```

**Thay đổi chính:**
- ✅ Thêm 4 đội tuyển: Việt Nam, Thái Lan, Malaysia, Indonesia
- ✅ Thêm 5 cầu thủ với goals & assists
- ✅ Thêm 2 giải đấu: 2008 & 2018
- ✅ Thêm 3 trận đấu mẫu
- ✅ Thêm Match Events (Goal, Yellow Card)
- ✅ Thêm Awards (Golden Boot, Best Player, v.v.)

---

## 3️⃣ home.html - Xác nhận Clean (Không có thay đổi cần thiết)

**File:** `src/main/resources/templates/home.html`

✅ **Kiểm tra chi tiết:**

| Phần | Code | Trạng thái |
|-----|------|-----------|
| Tournament Loop | `th:each="t : ${tournaments}"` | ✅ Dynamic |
| Top Scorers | `th:each="p, iterStat : ${topScorers}"` | ✅ Dynamic |
| Awards | `th:each="a : ${awards}"` | ✅ Dynamic |
| Featured Matches | `th:each="m : ${matches}"` | ✅ Dynamic |
| Team Names | `th:text="${m.homeTeam.name}"` | ✅ Dynamic |
| Scores | `th:text="${m.homeScore}"` | ✅ Dynamic |
| Player Names | `th:text="${a.player.name}"` | ✅ Dynamic |
| Goals | `th:text="${p.goals + ' bàn'}"` | ✅ Dynamic |

**Không tìm thấy:**
- ❌ Manchester United
- ❌ Liverpool
- ❌ Erling Haaland
- ❌ Salah
- ❌ Text hardcode bóng đá Anh

**Kết luận:** ✅ **home.html 100% Clean - Không cần thay đổi**

---

## 📊 Dữ liệu sẽ được insert:

### Teams
```
ID  | Name     | Short | Coach
----|----------|-------|------------------
1   | Việt Nam | VIE   | Park Hang-seo
2   | Thái Lan | THA   | Akira Nishino
3   | Malaysia | MAS   | Tan Cheng Hoe
4   | Indonesia| INA   | Shin Tae-yong
```

### Players
```
ID  | Name                   | Position | Goals | Assists | Team
----|------------------------|----------|-------|---------|-------
1   | Lê Công Vinh           | FWD      | 6     | 2       | VIE
2   | Nguyễn Quang Hải       | MID      | 3     | 4       | VIE
3   | Chanathip Songkrasin   | MID      | 5     | 3       | THA
4   | Safri Silalam          | DEF      | 0     | 0       | MAS
5   | Bambang Subianto       | GK       | 0     | 0       | INA
```

### Tournaments
```
ID  | Year | Season       | Host Country      | Champion | Runner-up
----|------|--------------|-------------------|----------|----------
1   | 2008 | AFF Cup 2008 | VN & Indonesia    | Vietnam  | Thailand
2   | 2018 | AFF Cup 2018 | Singapore         | Vietnam  | Malaysia
```

### Matches
```
ID  | Home Team | Away Team | Score | Date       | Round
----|-----------|-----------|-------|------------|-------------------
1   | Vietnam   | Thailand  | 1-0   | 29/12/2008 | Chung kết
2   | Vietnam   | Malaysia  | 1-0   | 15/12/2018 | Chung kết lượt về
3   | Vietnam   | Indonesia | 2-1   | 11/12/2018 | Bán kết lượt 1
```

### Awards
```
ID  | Type                | Player           | Tournament | Value
----|---------------------|------------------|------------|-------
1   | GOLDEN_BOOT         | Lê Công Vinh     | 2008       | 6
2   | BEST_PLAYER         | Lê Công Vinh     | 2008       | NULL
3   | GOLDEN_BOOT         | Nguyễn Quang Hải | 2018       | 5
4   | BEST_YOUNG_PLAYER   | Nguyễn Quang Hải | 2018       | NULL
```

---

## 🎯 Tóm tắt thay đổi:

| File | Loại | Thay đổi |
|------|------|---------|
| `application.properties` | Config | ddl-auto: update → create |
| `DataSeeder.java` | Backend | Viết lại hoàn toàn (109 → 300+ dòng) |
| `home.html` | Frontend | ✅ Không thay đổi (đã clean) |

---

## ✨ Kết quả kỳ vọng:

Sau khi khởi động:
```
✅ Database được tạo từ đầu (không còn dữ liệu cũ)
✅ Dữ liệu AFF Cup được insert
✅ Home page hiển thị: 2 giải, 5 cầu thủ, 3 trận đấu, 4 vinh danh
✅ Không có: MU, Liverpool, Haaland, v.v.
```

---

