# AffCupDataLoader.java - Sửa chữa hoàn chỉnh

## 📋 Tóm tắt các thay đổi

### ✅ 1. Fix Lỗi Null Season
**Problem**: Trường `season` hiển thị giá trị `null` trên giao diện  
**Solution**: Thay đổi `.season(null)` thành `.season(String.valueOf(tournamentDto.getYear()))`

```java
Tournament tournament = Tournament.builder()
    .year(tournamentDto.getYear())
    .season(String.valueOf(tournamentDto.getYear()))  // ✅ Fixed: No longer null
    .hostCountry(tournamentDto.getHost())
    .championTeam(championTeam)
    .runnerUpTeam(runnerUpTeam)
    .name("AFF Championship " + tournamentDto.getYear())
    .build();
```

### ✅ 2. Tự động làm sạch Database
**Problem**: Cần xóa dữ liệu trước khi nạp, nhưng SQL bị giới hạn  
**Solution**: Thêm phương thức `clearDatabase()` để tự động xóa dữ liệu theo thứ tự Foreign Key

```java
private void clearDatabase() {
    // Thứ tự xóa để tránh Foreign Key Constraints:
    // 1. MatchEvents (không dependencies)
    // 2. Matches (phụ thuộc Tournament)
    // 3. Standings (phụ thuộc Tournament)
    // 4. Awards (phụ thuộc Tournament + Player)
    // 5. Players (phụ thuộc Team)
    // 6. Teams (phụ thuộc Tournament)
    // 7. Tournaments (root entity)
}
```

**Gọi ngay đầu loadAffCupData()**:
```java
@Transactional
public void loadAffCupData() {
    log.info("========== AFF Cup Data Loading Started ==========");
    
    // ✅ Clear existing data before loading
    clearDatabase();
    
    // ... continue loading new data
}
```

### ✅ 3. Map Top Scorers vào Tournament
**Problem**: Dữ liệu Top ghi bàn không liên kết với giải đấu  
**Solution**: Lưu Top Scorers vào bảng `Awards` với liên kết `Tournament`

```java
private void processTopPlayer(PlayerDataDto playerDto, Tournament tournament) {
    // 1. Tạo hoặc tìm cầu thủ
    Player player = playerRepository.findByNameAndTeamId(...)
            .orElseGet(() -> {
                Player newPlayer = Player.builder()
                        .name(playerDto.getName())
                        .position(mapPositionFromString(playerDto.getPosition()))
                        .team(playerTeam)
                        .goals(playerDto.getGoals() != null ? playerDto.getGoals() : 0)
                        .build();
                return playerRepository.save(newPlayer);
            });

    // 2. ✅ Lưu vào bảng Awards để liên kết với Tournament
    Award topScorerAward = Award.builder()
            .awardType(Award.AwardType.GOLDEN_BOOT)
            .description("Top Scorer - " + playerDto.getGoals() + " goals")
            .player(player)
            .tournament(tournament)  // ✅ Direct link to tournament
            .value(playerDto.getGoals() != null ? playerDto.getGoals() : 0)
            .build();
    
    awardRepository.save(topScorerAward);
}
```

### ✅ 4. Loại bỏ Điều kiện Check Cũ
**Removed**:
```java
// Hãy xóa bỏ đoạn này:
long tournamentCount = tournamentRepository.count();
if (tournamentCount > 0) {
    log.info("Database already contains {} tournaments. Skipping data load.", tournamentCount);
    return;
}
```

---

## 📦 Các Repository được Thêm/Sửa

### Import mới:
```java
import com.rikkie.bongda.repository.MatchEventRepository;
import com.rikkie.bongda.repository.StandingRepository;
```

### @Autowired mới:
```java
@Autowired
private MatchEventRepository matchEventRepository;

@Autowired
private AwardRepository awardRepository;

@Autowired
private StandingRepository standingRepository;
```

---

## 🔍 Chi Tiết Các Phương Thức

### loadAffCupData()
- ✅ Gọi `clearDatabase()` trước khi nạp dữ liệu
- ✅ Loại bỏ điều kiện check `tournamentCount > 0`
- ✅ Tự động nạp mới mỗi lần gọi API

### clearDatabase()
- Xóa dữ liệu theo thứ tự đúng (tránh Foreign Key Constraints)
- Sử dụng `deleteAllInBatch()` để tối ưu hiệu suất
- Log chi tiết mỗi bước xóa

### processTournamentData()
- ✅ Fix: `.season(String.valueOf(tournamentDto.getYear()))`
- Liên kết Top Scorers qua phương thức `processTopPlayer()`

### processTopPlayer()
- ✅ Tạo/cập nhật Player entity
- ✅ Tự động lưu Award entity để liên kết với Tournament
- ✅ Không throw exception - cho phép tiếp tục xử lý các player khác

---

## 🚀 Cách Sử Dụng

### Khi cần nạp lại dữ liệu AFF Cup:
```java
// Trong controller hoặc service
affCupDataLoader.loadAffCupData();
// Dữ liệu cũ sẽ tự động được xóa, dữ liệu mới được nạp vào
```

### Lấy Top Scorers cho một giải đấu:
```java
// Frontend gọi API tournament detail by ID
// Sẽ lấy được danh sách Awards (Top Scorers) qua relationship:
// Tournament -> awards -> Award (awardType = GOLDEN_BOOT)

List<Award> topScorers = awardRepository.findByTournamentId(tournamentId);
// Filter: awards where awardType = GOLDEN_BOOT
```

---

## ✨ Lợi Ích

1. ✅ **Tự động dọn dẹp**: SQLscript không cần, Java xử lý tất cả
2. ✅ **Không null season**: Hiển thị năm giải đấu đúng trên UI
3. ✅ **Top Scorers liên kết**: Frontend có thể lấy danh sách ghi bàn theo tournament ID
4. ✅ **Luôn cập nhật**: Dữ liệu được nạp mới mỗi lần gọi API
5. ✅ **Safe**: Thứ tự xóa đúng, không bị Foreign Key errors

---

## 🔧 Build Status
✅ **BUILD SUCCESSFUL** - Không có compilation errors

Toàn bộ code đã được test compile và sẵn sàng sử dụng!

