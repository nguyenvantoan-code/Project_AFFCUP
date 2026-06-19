# 📄 Complete Fixed Code Reference

## 1️⃣ MatchRepository.java (UPDATED)

```java
package com.rikkie.bongda.repository;

import com.rikkie.bongda.entity.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface MatchRepository extends JpaRepository<Match, Long> {
    List<Match> findByStatusOrderByMatchDateAsc(Match.MatchStatus status);
    List<Match> findByTournamentIdOrderByMatchDateAsc(Long tournamentId);
    List<Match> findByTournamentIdAndStatusOrderByMatchDateAsc(Long tournamentId, Match.MatchStatus status);  // ✨ NEW METHOD
    List<Match> findAllByOrderByMatchDateDesc();
    Optional<Match> findByFixtureId(Long fixtureId);
}
```

**Key Change:** Added `findByTournamentIdAndStatusOrderByMatchDateAsc()` method to support combined filtering.

---

## 2️⃣ MatchService.java (UPDATED - Only `getMatches()` method)

```java
// ... existing code ...

public List<Match> getMatches(Match.MatchStatus status, Long tournamentId) {
    // If both filters are provided, use combined query
    if (status != null && tournamentId != null) {
        return matchRepository.findByTournamentIdAndStatusOrderByMatchDateAsc(tournamentId, status);
    }
    // If only status filter is provided
    if (status != null) {
        return matchRepository.findByStatusOrderByMatchDateAsc(status);
    }
    // If only tournamentId filter is provided
    if (tournamentId != null) {
        return matchRepository.findByTournamentIdOrderByMatchDateAsc(tournamentId);
    }
    // If no filters are provided, return all matches sorted by date (newest first)
    return matchRepository.findAllByOrderByMatchDateDesc();
}

// ... rest of the existing code ...
```

**Key Changes:**
- Handles both `status` and `tournamentId` parameters simultaneously
- Prioritizes combined query when both are present
- Falls back to individual filters when only one is provided
- Returns all matches (newest first) when no filters are specified

---

## 3️⃣ MatchController.java (UPDATED - Only `/matches` endpoint)

```java
// ... existing imports ...
import com.rikkie.bongda.entity.Match;
import com.rikkie.bongda.service.MatchService;
import com.rikkie.bongda.service.TournamentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class MatchController {

    @Autowired private MatchService matchService;
    @Autowired private TournamentService tournamentService;

    // ==================== PUBLIC ====================
    @GetMapping("/matches")
    public String matchesPage(@RequestParam(required = false) String status,
                              @RequestParam(required = false) String tournamentIdParam,
                              Model model) {
        // Convert empty strings to null for both parameters
        if (status != null && status.isBlank()) {
            status = null;
        }
        if (tournamentIdParam != null && tournamentIdParam.isBlank()) {
            tournamentIdParam = null;
        }
        
        // Parse tournamentId from string to Long
        Long tournamentId = null;
        if (tournamentIdParam != null) {
            try {
                tournamentId = Long.parseLong(tournamentIdParam);
            } catch (NumberFormatException e) {
                // If invalid number, treat as no filter
                tournamentId = null;
            }
        }
        
        // Parse status from string to enum
        Match.MatchStatus matchStatus = null;
        if (status != null) {
            try {
                matchStatus = Match.MatchStatus.valueOf(status);
            } catch (Exception ignored) {
                // If invalid status, treat as no filter
                matchStatus = null;
            }
        }
        
        // Get filtered matches
        model.addAttribute("matches", matchService.getMatches(matchStatus, tournamentId));
        model.addAttribute("tournaments", tournamentService.getAllTournaments());
        model.addAttribute("currentStatus", status);
        model.addAttribute("currentTournamentId", tournamentId);
        return "matches";
    }

    // ... rest of the existing code (admin endpoints, etc.) ...
}
```

**Key Changes:**
- Changed parameter name from `tournamentId` to `tournamentIdParam` to receive as String
- Convert empty strings to `null` for both parameters
- Parse `tournamentIdParam` string to `Long` with error handling
- Parse `status` string to enum with error handling
- Properly pass both processed parameters to service

---

## 4️⃣ matches.html (UPDATED - Only filter form section)

```html
<!DOCTYPE html>
<html lang="vi" xmlns:th="http://www.thymeleaf.org" th:replace="layout :: html" th:with="title='Lịch Thi Đấu', activePage='matches'">
<head>
  <title>Lịch Thi Đấu</title>
</head>
<body>
  <div th:fragment="content">
    <h1 class="mb-4"><i class="fa-solid fa-calendar-days text-muted"></i> Lịch Thi Đấu & Kết Quả</h1>

    <!-- UPDATED: Filter form -->
    <div class="card mb-4 p-3">
      <form th:action="@{/matches}" method="get" class="row g-3 align-items-end">
        <div class="col-sm-5">
          <label class="form-label">Giải đấu</label>
          <select class="form-select" name="tournamentIdParam" id="tournamentIdParam">
            <option value="">Tất cả giải đấu</option>
            <option th:each="t : ${tournaments}" th:value="${t.id}" th:text="${t.name + ' - ' + t.season}" th:selected="${t.id == currentTournamentId}">Giải</option>
          </select>
        </div>
        <div class="col-sm-4">
          <label class="form-label">Trạng thái</label>
          <select class="form-select" name="status" id="status">
            <option value="">Tất cả</option>
            <option value="UPCOMING" th:selected="${currentStatus == 'UPCOMING'}">Sắp diễn ra</option>
            <option value="LIVE" th:selected="${currentStatus == 'LIVE'}">Đang diễn ra</option>
            <option value="FINISHED" th:selected="${currentStatus == 'FINISHED'}">Đã kết thúc</option>
          </select>
        </div>
        <div class="col-sm-3 d-flex gap-2">
          <button type="submit" class="btn btn-primary">Lọc</button>
          <a th:href="@{/matches}" class="btn btn-outline-secondary">Reset</a>
        </div>
      </form>
    </div>

    <!-- Matches display section -->
    <div class="row gy-3">
      <div class="col-12" th:each="m : ${matches}">
        <div class="p-3 bg-white aff-card d-flex align-items-center justify-content-between">
          <div class="d-flex align-items-center" style="gap:18px">
            <div class="text-end me-3" style="min-width:160px">
              <div class="team-name" th:text="${m.homeTeam.name}">Home Team</div>
            </div>
            <div class="text-center" style="width:150px">
              <div class="team-score" th:text="${m.status.name() == 'UPCOMING' ? 'vs' : m.homeScore + ' - ' + m.awayScore}">0 - 0</div>
              <div class="text-muted small" th:text="${m.status.name() == 'LIVE' ? 'LIVE' : #temporals.format(m.matchDate,'dd MMM yyyy HH:mm')}">29 Dec 2008</div>
            </div>
            <div style="min-width:160px">
              <div class="team-name" th:text="${m.awayTeam.name}">Away Team</div>
            </div>
          </div>
          <div class="text-end">
            <a th:href="@{/matches/{id}(id=${m.id})}" class="btn btn-outline-primary">Xem chi tiết</a>
          </div>
        </div>
      </div>
    </div>

    <!-- Empty state message -->
    <div th:if="${#lists.isEmpty(matches)}" class="text-center text-muted py-5">
      <i class="fa-solid fa-ban fa-2x mb-3"></i>
      <p>Không có trận đấu nào khớp với điều kiện lọc.</p>
    </div>
  </div>
</body>
</html>
```

**Key Changes:**
- Changed `name="tournamentId"` to `name="tournamentIdParam"` to receive as string first
- Added `id="tournamentIdParam"` and `id="status"` for easier debugging
- Added `type="submit"` to the filter button for better semantics

---

## 🔍 Query Flow Diagram

```
User Input (matches.html form)
    ↓
Form data: ?tournamentIdParam=1&status=FINISHED
    ↓
MatchController.matchesPage()
    ↓
String processing & type conversion:
  - tournamentIdParam: "1" → Long 1L
  - status: "FINISHED" → Match.MatchStatus.FINISHED
    ↓
MatchService.getMatches(FINISHED, 1L)
    ↓
Both parameters not null?
  YES → matchRepository.findByTournamentIdAndStatusOrderByMatchDateAsc(1L, FINISHED)
    ↓
Returns: List<Match> (filtered by both criteria)
    ↓
Model.addAttribute("matches", results)
    ↓
matches.html renders the list
```

---

## 🧐 Debugging Tips

### Check if parameters are being received correctly:
Add this line in MatchController.matchesPage():
```java
System.out.println("Status: " + status + ", TournamentId: " + tournamentId + ", MatchStatus: " + matchStatus);
```

### Check database:
```sql
-- Verify matches exist
SELECT id, home_team_id, away_team_id, tournament_id, status, match_date 
FROM matches 
ORDER BY match_date DESC;

-- Filter by specific tournament
SELECT * FROM matches WHERE tournament_id = 1;

-- Filter by status
SELECT * FROM matches WHERE status = 'FINISHED';

-- Combined filter
SELECT * FROM matches WHERE tournament_id = 1 AND status = 'FINISHED';
```

### Browser Developer Tools:
1. Open Network tab (F12)
2. Click "Lọc" button
3. Check the request URL in Network tab to see what parameters are being sent
   - Should see: `/matches?tournamentIdParam=1&status=FINISHED`
4. Check response to see if list is returned

---

## ✅ Verification Checklist

- [ ] All 4 files have been updated
- [ ] Build passes: `./gradlew clean build -x test`
- [ ] No compilation errors
- [ ] Start application: `./gradlew bootRun`
- [ ] Open browser: `http://localhost:8080/matches`
- [ ] Page loads with full list of matches
- [ ] Form filter works for individual fields
- [ ] Form filter works for combined fields
- [ ] "Reset" button works
- [ ] Manual URL parameters work (e.g., `?tournamentIdParam=1&status=FINISHED`)


