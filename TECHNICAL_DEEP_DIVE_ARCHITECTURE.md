# 🔬 Technical Deep Dive: Matches Filter Architecture

## 🏗️ Architecture Overview

```
┌─────────────────────────────────────────────────────────────┐
│ User Interface (matches.html)                               │
│ ✅ Form with tournament & status filters                   │
│ ✅ Submits: /matches?tournamentIdParam=X&status=Y         │
└──────────────────┬──────────────────────────────────────────┘
                   │ HTTP GET Request
                   ↓
┌─────────────────────────────────────────────────────────────┐
│ MatchController.matchesPage()                               │
│ ✅ Receives String parameters                               │
│ ✅ Validates & converts types                               │
│ ✅ Handles empty strings & invalid values                  │
└──────────────────┬──────────────────────────────────────────┘
                   │ Calls Service
                   ↓
┌─────────────────────────────────────────────────────────────┐
│ MatchService.getMatches()                                   │
│ ✅ Determines which filtering strategy to use              │
│ ✅ Routes to appropriate Repository method                 │
└──────────────────┬──────────────────────────────────────────┘
                   │ Calls Repository
                   ↓
┌─────────────────────────────────────────────────────────────┐
│ MatchRepository.find*()                                     │
│ ✅ findByTournamentIdAndStatusOrderByMatchDateAsc()        │
│ ✅ findByStatusOrderByMatchDateAsc()                       │
│ ✅ findByTournamentIdOrderByMatchDateAsc()                 │
│ ✅ findAllByOrderByMatchDateDesc()                         │
└──────────────────┬──────────────────────────────────────────┘
                   │ Queries Database
                   ↓
                Database (matches table)
                   ↓
┌─────────────────────────────────────────────────────────────┐
│ Returns List<Match>                                         │
│ + Model Attributes                                          │
└──────────────────┬──────────────────────────────────────────┘
                   │ Render View
                   ↓
                matches.html (Response)
```

---

## 🔄 Request/Response Flow Detailed

### Phase 1: User Interaction → HTTP Request

```
User Action: Select Tournament=2 + Status=FINISHED + Click Lọc
    ↓
HTML Form captures:
  {
    "tournamentIdParam": "2",    // String from <input>
    "status": "FINISHED"         // String from <option>
  }
    ↓
Form submits as GET request:
  GET /matches?tournamentIdParam=2&status=FINISHED
```

### Phase 2: HTTP Request → Controller Processing

```
@GetMapping("/matches") Handler receives:
  - @RequestParam(required = false) String status = "FINISHED"
  - @RequestParam(required = false) String tournamentIdParam = "2"
    ↓
Step 1: Validate and Normalize
  if (status != null && status.isBlank()) {
      status = null;  // Handle empty string
  }
  if (tournamentIdParam != null && tournamentIdParam.isBlank()) {
      tournamentIdParam = null;  // Handle empty string
  }
    ↓
Step 2: Type Conversion
  Long tournamentId = null;
  if (tournamentIdParam != null) {
      try {
          tournamentId = Long.parseLong(tournamentIdParam);
          // "2" → 2L ✅
      } catch (NumberFormatException e) {
          tournamentId = null;  // Invalid number → null
      }
  }
    ↓
Step 3: Enum Conversion
  Match.MatchStatus matchStatus = null;
  if (status != null) {
      try {
          matchStatus = Match.MatchStatus.valueOf(status);
          // "FINISHED" → Match.MatchStatus.FINISHED ✅
      } catch (Exception e) {
          matchStatus = null;  // Invalid status → null
      }
  }
    ↓
Result passed to Service:
  {
    matchStatus: Match.MatchStatus.FINISHED,
    tournamentId: 2L
  }
```

### Phase 3: Controller → Service → Repository

```
MatchService.getMatches(Match.MatchStatus.FINISHED, 2L)
    ↓
Decision Logic:
  if (status != null && tournamentId != null) {  ✅ TRUE
      // Both parameters provided
      return matchRepository
          .findByTournamentIdAndStatusOrderByMatchDateAsc(2L, FINISHED);
  }
  // ... other conditions skipped ...
    ↓
Repository Method (Spring Data JPA):
  findByTournamentIdAndStatusOrderByMatchDateAsc(Long tournamentId, Match.MatchStatus status)
    ↓
Generated SQL Query:
  SELECT * FROM matches
  WHERE tournament_id = 2 
    AND status = 'FINISHED'
  ORDER BY match_date ASC;
```

### Phase 4: Database → Results → View

```
Database query executes:
  ↓
Returns rows matching criteria:
  [Match#1, Match#3, Match#5, ...]
    ↓
Wrapped in List<Match> object
    ↓
Passed to Service, which returns to Controller
    ↓
Controller adds to Model:
  model.addAttribute("matches", matchesList);
  model.addAttribute("tournaments", tournamentList);
  model.addAttribute("currentStatus", "FINISHED");
  model.addAttribute("currentTournamentId", 2L);
    ↓
Thymeleaf renders matches.html:
  <div th:each="m : ${matches}">
      <!-- Render each match -->
  </div>
```

---

## 🎯 Service Decision Tree

```
MatchService.getMatches(status, tournamentId)
│
├─ IF status != null AND tournamentId != null
│  └─ → findByTournamentIdAndStatusOrderByMatchDateAsc(tournamentId, status)
│     └─ Filters by BOTH parameters
│        Ascending by date (oldest first)
│
├─ ELSE IF status != null
│  └─ → findByStatusOrderByMatchDateAsc(status)
│     └─ Filters by status only
│        Ascending by date (oldest first)
│
├─ ELSE IF tournamentId != null
│  └─ → findByTournamentIdOrderByMatchDateAsc(tournamentId)
│     └─ Filters by tournament only
│        Ascending by date (oldest first)
│
└─ ELSE (both null)
   └─ → findAllByOrderByMatchDateDesc()
      └─ No filters (all matches)
         Descending by date (newest first)
```

---

## 💾 Repository Method Explanations

### Method 1: Combined Filtering (NEW)
```java
List<Match> findByTournamentIdAndStatusOrderByMatchDateAsc(
    Long tournamentId, 
    Match.MatchStatus status
);

// SQL: SELECT * FROM matches 
//      WHERE tournament_id = ? AND status = ?
//      ORDER BY match_date ASC
```
**Usage:** When user filters by both tournament AND status
**Example:** Show FINISHED matches from AFF Cup 2024

### Method 2: Status Only
```java
List<Match> findByStatusOrderByMatchDateAsc(
    Match.MatchStatus status
);

// SQL: SELECT * FROM matches
//      WHERE status = ?
//      ORDER BY match_date ASC
```
**Usage:** When user filters by status only
**Example:** Show all FINISHED matches (all tournaments)

### Method 3: Tournament Only
```java
List<Match> findByTournamentIdOrderByMatchDateAsc(
    Long tournamentId
);

// SQL: SELECT * FROM matches
//      WHERE tournament_id = ?
//      ORDER BY match_date ASC
```
**Usage:** When user filters by tournament only
**Example:** Show all matches from AFF Cup 2024 (all statuses)

### Method 4: All Matches
```java
List<Match> findAllByOrderByMatchDateDesc();

// SQL: SELECT * FROM matches
//      ORDER BY match_date DESC
```
**Usage:** When no filters selected
**Example:** Show all matches (sorted newest first)

---

## 🔍 Parameter Validation Flow

```
Input from Form
    ↓
┌─────────────────────────────────┐
│ IS BLANK CHECK?                 │
│ .isBlank() returns:             │
│ - "" → true                     │
│ - "   " → true                  │
│ - null → false (needs null)     │
└─────────────────────────────────┘
    ↓
IF BLANK → SET TO NULL
    ↓
┌─────────────────────────────────┐
│ TYPE CONVERSION                 │
│ For tournamentIdParam:          │
│   Long.parseLong(string)        │
│ For status:                     │
│   Enum.valueOf(string)          │
└─────────────────────────────────┘
    ↓
IF EXCEPTION → SET TO NULL
    ↓
PASS TO SERVICE
```

---

## 🗄️ Database Schema Context

```sql
CREATE TABLE matches (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    home_team_id BIGINT NOT NULL,
    away_team_id BIGINT NOT NULL,
    tournament_id BIGINT,  -- Can be NULL
    match_date DATETIME NOT NULL,
    home_score INT DEFAULT 0,
    away_score INT DEFAULT 0,
    status VARCHAR(20) NOT NULL,  -- UPCOMING, LIVE, FINISHED
    stadium VARCHAR(100),
    round VARCHAR(50),
    FOREIGN KEY (tournament_id) REFERENCES tournaments(id)
);

-- Indexes to consider for performance:
-- ALTER TABLE matches ADD INDEX idx_tournament (tournament_id);
-- ALTER TABLE matches ADD INDEX idx_status (status);
-- ALTER TABLE matches ADD INDEX idx_tournament_status (tournament_id, status);
```

---

## 📊 Scenarios & Behavior

### Scenario 1: No Filters
```
Input: /matches
Service: getMatches(null, null)
Decision: Both null → Use findAllByOrderByMatchDateDesc()
Result: All matches sorted by newest first
```

### Scenario 2: Status Filter Only
```
Input: /matches?status=FINISHED
Service: getMatches(FINISHED, null)
Decision: status != null, tournamentId == null → Use findByStatusOrderByMatchDateAsc()
Result: All FINISHED matches sorted by oldest first
```

### Scenario 3: Tournament Filter Only
```
Input: /matches?tournamentIdParam=1
Service: getMatches(null, 1L)
Decision: status == null, tournamentId != null → Use findByTournamentIdOrderByMatchDateAsc()
Result: All matches from tournament 1, sorted by oldest first
```

### Scenario 4: Both Filters
```
Input: /matches?tournamentIdParam=1&status=FINISHED
Service: getMatches(FINISHED, 1L)
Decision: Both != null → Use findByTournamentIdAndStatusOrderByMatchDateAsc()
Result: FINISHED matches from tournament 1, sorted by oldest first
```

### Scenario 5: Empty String Values
```
Input: /matches?tournamentIdParam=&status=
Controller processes:
  - tournamentIdParam: "" → isBlank() → null
  - status: "" → isBlank() → null
Service: getMatches(null, null)
Result: Same as Scenario 1 (all matches)
```

### Scenario 6: Invalid Values
```
Input: /matches?tournamentIdParam=abc&status=INVALID
Controller processes:
  - tournamentIdParam: "abc" → NumberFormatException → null
  - status: "INVALID" → IllegalArgumentException → null
Service: getMatches(null, null)
Result: Same as Scenario 1 (all matches, graceful fallback)
```

---

## 🔐 Error Handling Strategy

```
Try-Catch Blocks:

1. Long.parseLong(string)
   └─ Catch: NumberFormatException
      └─ Action: Set tournamentId = null
      └─ Behavior: Falls back to all/status-only filter

2. Enum.valueOf(string)
   └─ Catch: IllegalArgumentException
      └─ Action: Set matchStatus = null
      └─ Behavior: Falls back to all/tournament-only filter
```

**Philosophy:** Fail gracefully - show all data rather than error page

---

## ⚡ Performance Considerations

### Query Optimization

**Best Case (Combined Filter):**
```sql
SELECT * FROM matches
WHERE tournament_id = 1 AND status = 'FINISHED'

-- Performance: Fast with proper indexing
-- Index suggestion: (tournament_id, status) or (status, tournament_id)
```

**Medium Case (Single Filter):**
```sql
SELECT * FROM matches WHERE tournament_id = 1
SELECT * FROM matches WHERE status = 'FINISHED'

-- Performance: Fast with individual indexes
```

**Worst Case (No Filter):**
```sql
SELECT * FROM matches ORDER BY match_date DESC LIMIT N

-- Performance: Can be slow for large datasets
-- Solution: Add LIMIT or pagination
```

### Recommended Indexes
```sql
-- Add these to improve query performance:
CREATE INDEX idx_tournament ON matches(tournament_id);
CREATE INDEX idx_status ON matches(status);
CREATE INDEX idx_tournament_status ON matches(tournament_id, status);
CREATE INDEX idx_match_date ON matches(match_date);
```

---

## 🧪 Unit Test Scenarios

```java
@Test
public void testGetMatches_BothFilters() {
    // Given
    MatchStatus status = MatchStatus.FINISHED;
    Long tournamentId = 1L;
    
    // When
    List<Match> result = matchService.getMatches(status, tournamentId);
    
    // Then
    assertNotNull(result);
    result.forEach(m -> {
        assertEquals(1L, m.getTournament().getId());
        assertEquals(MatchStatus.FINISHED, m.getStatus());
    });
}

@Test
public void testGetMatches_StatusOnly() {
    List<Match> result = matchService.getMatches(MatchStatus.LIVE, null);
    result.forEach(m -> assertEquals(MatchStatus.LIVE, m.getStatus()));
}

@Test
public void testGetMatches_NoFilters() {
    List<Match> result = matchService.getMatches(null, null);
    assertFalse(result.isEmpty());
}

@Test
public void testMatchesController_InvalidTournamentId() {
    // Simulate invalid input: /matches?tournamentIdParam=abc
    MvcResult result = mockMvc.perform(
        get("/matches").param("tournamentIdParam", "abc")
    ).andExpect(status().isOk()).andReturn();
    
    // Should gracefully show all matches, not error
}
```

---

## 📚 Related Components

### Tournament Entity
```java
@Entity
public class Tournament {
    @Id private Long id;
    private String name;
    private Integer season;
    @OneToMany(mappedBy = "tournament")
    private List<Match> matches;
}
```

### Match Entity
```java
@Entity
public class Match {
    @Id private Long id;
    @ManyToOne private Team homeTeam;
    @ManyToOne private Team awayTeam;
    @ManyToOne private Tournament tournament;
    private LocalDateTime matchDate;
    @Enumerated(EnumType.STRING)
    private MatchStatus status;  // UPCOMING, LIVE, FINISHED
    // ... other fields
}
```

### MatchStatus Enum
```java
public enum MatchStatus {
    UPCOMING,   // Match hasn't started
    LIVE,       // Match is currently being played
    FINISHED    // Match has ended
}
```

---

## 🔗 Integration Points

```
matches.html
    ├─ Form sends to /matches endpoint
    ├─ Uses ${tournaments} for dropdown (from TournamentService)
    └─ Displays ${matches} (from MatchService)

MatchController
    ├─ Depends on MatchService
    ├─ Depends on TournamentService
    └─ Renders matches.html

MatchService
    ├─ Depends on MatchRepository
    ├─ Depends on TeamRepository
    ├─ Depends on TournamentRepository
    └─ Depends on StandingService (for result updates)

MatchRepository
    └─ Queries Database (matches table)
```

---

## 🎓 Learning Resources for Developers

### Spring Data JPA Query Methods
- `findBy[Property]` - Filter by single property
- `findByAnd[Property]` - Filter by multiple properties
- `OrderBy[Property]Asc/Desc` - Sort results
- Custom `@Query` for complex queries

### Thymeleaf Template Syntax
- `${variable}` - Access model attributes
- `th:each` - Loop through collections
- `th:value` - Set form input values
- `th:selected` - Mark selected options

### Spring Web Parameters
- `@RequestParam` - Extract query/form parameters
- `required = false` - Optional parameters
- Type conversion happens automatically
- Use String first, then parse for control

---

## 🚀 Future Enhancements

1. **Pagination:** Split results into pages
2. **Sorting:** User selects sort order
3. **Date Range Filtering:** Select date range
4. **Team Filtering:** Filter by specific teams
5. **Caching:** Cache tournament/status lists
6. **API Endpoint:** Expose as REST API
7. **Advanced Search:** Multiple filter combinations

---

## 📞 Debugging Checklist

- [ ] Verify form sends correct parameter names
- [ ] Check browser DevTools Network tab for request URL
- [ ] Log controller parameter values
- [ ] Verify database has test data in all scenarios
- [ ] Test each decision path in service logic
- [ ] Monitor SQL queries being executed
- [ ] Check error logs for exceptions
- [ ] Test with null, empty, and invalid values


