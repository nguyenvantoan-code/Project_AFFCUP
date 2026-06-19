# 🎯 Hướng Dẫn Sử Dụng AffCupDataLoader - Phiên Bản Hoàn Thiện

## 📌 Các Vấn Đề Đã Được Giải Quyết

### 1️⃣ Lỗi Null Season trên Giao Diện
**Trước**: Hiển thị chữ `null` ❌
```
Season: null
```

**Sau**: Hiển thị năm giải đấu ✅
```
Season: 2022
```

**Code Fix**:
```java
.season(String.valueOf(tournamentDto.getYear()))  // Thay vì .season(null)
```

---

### 2️⃣ Tự Động Làm Sạch Database
**Trước**: 
- Phải chạy SQL TRUNCATE (IntelliJ giới hạn)
- Nếu không xóa: Foreign Key Constraints error
- Cần check điều kiện cũ rồi skip

**Sau**:
- Java tự động xóa toàn bộ dữ liệu
- Thứ tự xóa đúng (không Foreign Key errors)
- Lúc nào gọi API cũng nạp mới

**Flow**:
```
loadAffCupData()
  ├── clearDatabase()
  │   ├── matchEventRepository.deleteAllInBatch()
  │   ├── matchRepository.deleteAllInBatch()
  │   ├── standingRepository.deleteAllInBatch()
  │   ├── awardRepository.deleteAllInBatch()
  │   ├── playerRepository.deleteAllInBatch()
  │   ├── teamRepository.deleteAllInBatch()
  │   └── tournamentRepository.deleteAllInBatch()
  │
  └── Load new data from JSON
      ├── processTournamentData()
      │   ├── Create Teams
      │   ├── Save Tournament (với season từ year)
      │   └── processTopPlayer() (cho từng player)
      │       ├── Create Player
      │       └── Save Award (liên kết với Tournament)
```

---

### 3️⃣ Top Scorers Liên Kết Với Tournament
**Trước**: 
- Top Scorers chỉ là Player trong database
- Không có cách để lấy Top Scorers theo tournament ID
- Giao diện không hiển thị được danh sách ghi bàn theo giải

**Sau**:
- Top Scorers được lưu trong bảng `Awards`
- Liên kết trực tiếp đến `Tournament` qua foreign key
- Frontend có thể query: `GET /api/tournaments/{id}/awards`

**Entity Relationship**:
```
Tournament (1)
    ↓
    ├─→ Award (*)
    │   └─→ Player
    │
    ├─→ Match (*)
    └─→ Team
```

---

## 🔧 Cách Sử Dụng

### Trong Controller
```java
@RestController
@RequestMapping("/api/tournaments")
public class TournamentController {
    
    @Autowired
    private AffCupDataLoader affCupDataLoader;
    
    @Autowired
    private AwardRepository awardRepository;
    
    // Nạp/làm mới dữ liệu AFF Cup
    @PostMapping("/load-data")
    public ResponseEntity<String> loadAffCupData() {
        affCupDataLoader.loadAffCupData();
        return ResponseEntity.ok("AFF Cup data loaded successfully");
    }
    
    // Lấy Top Scorers của một giải
    @GetMapping("/{tournamentId}/top-scorers")
    public ResponseEntity<List<AwardDto>> getTopScorers(@PathVariable Long tournamentId) {
        List<Award> topScorers = awardRepository.findByTournamentIdAndAwardType(
            tournamentId, 
            Award.AwardType.GOLDEN_BOOT
        );
        return ResponseEntity.ok(convertToDto(topScorers));
    }
}
```

### Trong Service
```java
@Service
public class TournamentService {
    
    @Autowired
    private AffCupDataLoader affCupDataLoader;
    
    @Autowired
    private TournamentRepository tournamentRepository;
    
    @Autowired
    private AwardRepository awardRepository;
    
    // Nạp dữ liệu từ JSON
    public void initializeAffCupData() {
        affCupDataLoader.loadAffCupData();
    }
    
    // Lấy chi tiết giải kèm Top Scorers
    public TournamentDetailDto getTournamentDetail(Long tournamentId) {
        Tournament tournament = tournamentRepository.findById(tournamentId)
                .orElseThrow(() -> new EntityNotFoundException("Tournament not found"));
        
        List<Award> topScorers = awardRepository.findByTournamentId(tournamentId);
        
        return TournamentDetailDto.builder()
                .id(tournament.getId())
                .name(tournament.getName())
                .year(tournament.getYear())
                .season(tournament.getSeason())  // ✅ Không null
                .hostCountry(tournament.getHostCountry())
                .topScorers(convertAwardsToDto(topScorers))  // ✅ Danh sách ghi bàn
                .build();
    }
}
```

### Trong Thymeleaf Template
```html
<!-- tournament-detail.html -->
<div class="tournament-info">
    <h1>{{ tournament.name }} {{ tournament.season }}</h1>
    
    <div class="top-scorers">
        <h3>Vua Phá Lưới (Top Scorers)</h3>
        <table>
            <thead>
                <tr>
                    <th>Cầu Thủ</th>
                    <th>Câu Lạc Bộ</th>
                    <th>Bàn Thắng</th>
                </tr>
            </thead>
            <tbody>
                <tr th:each="award : ${tournament.topScorers}">
                    <td th:text="${award.player.name}"></td>
                    <td th:text="${award.player.team.name}"></td>
                    <td th:text="${award.value}"></td>
                </tr>
            </tbody>
        </table>
    </div>
</div>
```

---

## 📊 Cấu Trúc Dữ Liệu

### Tournament Entity
```java
@Entity
public class Tournament {
    @Id
    private Long id;
    private Integer year;           // VD: 2022
    private String season;          // ✅ Giờ là "2022" thay vì null
    private String hostCountry;
    private String name;
    
    @OneToMany(mappedBy = "tournament")
    private List<Award> awards;     // ✅ Top Scorers
    
    @OneToMany(mappedBy = "tournament")
    private List<Match> matches;
}
```

### Award Entity (Mới được sử dụng cho Top Scorers)
```java
@Entity
public class Award {
    @Id
    private Long id;
    
    @Enumerated(EnumType.STRING)
    private AwardType awardType;    // VD: GOLDEN_BOOT
    
    @ManyToOne
    private Tournament tournament;   // ✅ Liên kết với giải
    
    @ManyToOne
    private Player player;          // Cầu thủ ghi bàn
    
    private Integer value;          // Số bàn thắng
    private String description;     // VD: "Top Scorer - 5 goals"
    
    enum AwardType {
        GOLDEN_BOOT,           // ✅ Được dùng cho Top Scorers
        BEST_PLAYER,
        BEST_GOALKEEPER,
        // ...
    }
}
```

### Player Entity
```java
@Entity
public class Player {
    @Id
    private Long id;
    private String name;
    private Integer goals;         // Tổng bàn thắng
    private Position position;
    
    @ManyToOne
    private Team team;
    
    @OneToMany(mappedBy = "player")
    private List<Award> awards;   // Các giải thưởng nhận được
}
```

---

## 🧪 Testing

### Test LoadAffCupData
```java
@SpringBootTest
public class AffCupDataLoaderTest {
    
    @Autowired
    private AffCupDataLoader affCupDataLoader;
    
    @Autowired
    private TournamentRepository tournamentRepository;
    
    @Autowired
    private AwardRepository awardRepository;
    
    @Test
    public void testLoadAffCupData() {
        // Load data
        affCupDataLoader.loadAffCupData();
        
        // Verify tournaments loaded
        long tournamentCount = tournamentRepository.count();
        assertTrue(tournamentCount > 0, "Tournaments should be loaded");
        
        // Verify no null seasons
        tournamentRepository.findAll().forEach(t -> {
            assertNotNull(t.getSeason(), "Season should not be null");
            assertTrue(t.getSeason().matches("\\d+"), "Season should be a year");
        });
        
        // Verify top scorers linked to tournament
        List<Award> awards = awardRepository.findAll();
        assertTrue(awards.size() > 0, "Awards (top scorers) should exist");
        
        awards.forEach(award -> {
            assertNotNull(award.getTournament(), "Award should link to tournament");
            assertNotNull(award.getPlayer(), "Award should link to player");
            assertEquals(Award.AwardType.GOLDEN_BOOT, award.getAwardType());
        });
    }
    
    @Test
    public void testClearDatabase() {
        // Load initial data
        affCupDataLoader.loadAffCupData();
        long firstCount = tournamentRepository.count();
        assertTrue(firstCount > 0);
        
        // Load again - should clear and reload
        affCupDataLoader.loadAffCupData();
        long secondCount = tournamentRepository.count();
        assertEquals(firstCount, secondCount, "Data should be reloaded, not duplicated");
    }
}
```

---

## 📈 Performance Tips

1. **Batch Delete**: Sử dụng `deleteAllInBatch()` thay vì `deleteAll()` để tối ưu
2. **Transaction**: `@Transactional` đảm bảo tất cả được commit hoặc rollback
3. **Logging**: Chi tiết log giúp debug nếu có lỗi
4. **Error Handling**: Không throw exception cho từng player, cho phép tiếp tục

---

## ⚠️ Lưu Ý Quan Trọng

1. **Foreign Key Order**: Database yêu cầu xóa child trước parent
   ✅ Đã implement đúng thứ tự

2. **Lazy Loading**: Cẩn thận với N+1 queries
   ```java
   // ✅ Tốt: Join fetch
   List<Award> awards = awardRepository.findByTournamentIdWithPlayer(tournamentId);
   
   // ❌ Xấu: Lazy load
   for (Award award : awards) {
       Player player = award.getPlayer(); // Hit DB lại
   }
   ```

3. **Transactional Boundary**: Ensure all operations trong transaction
   ✅ `@Transactional` trên `loadAffCupData()`

---

## 🎉 Tóm Tắt

| Vấn Đề | Trước | Sau |
|--------|-------|-----|
| **Null Season** | `null` ❌ | `"2022"` ✅ |
| **Database Cleanup** | SQL Script ❌ | Java Code ✅ |
| **Top Scorers** | Không liên kết ❌ | Liên kết qua Awards ✅ |
| **Foreign Keys** | Lỗi thường xuyên ❌ | Xóa theo thứ tự ✅ |
| **Auto Reload** | Phải check condition ❌ | Tự động nạp mới ✅ |
| **Build Status** | - | Successful ✅ |

---

**Liên hệ**: Nếu có câu hỏi, hãy kiểm tra logs khi chạy `loadAffCupData()` để debug.

