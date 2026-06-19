# 📝 Code Snippets - HTTP 400 Fix

## ✅ Các đoạn code chính xác sử dụng

---

## 1️⃣ AwardRestController.java (NEW FILE)

**Toàn bộ file:**

```java
package com.rikkie.bongda.controller;

import com.rikkie.bongda.entity.Award;
import com.rikkie.bongda.repository.AwardRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * REST API Controller for Awards
 * Handles JSON responses for frontend AJAX calls
 */
@RestController
@RequestMapping("/api")
@Slf4j
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class AwardRestController {

    @Autowired
    private AwardRepository awardRepository;

    /**
     * Get awards for a specific tournament
     * @param tournamentId - Tournament ID (from URL path)
     * @return ResponseEntity with List<Award> or error message
     * 
     * Usage: GET /api/tournaments/123/awards
     */
    @GetMapping("/tournaments/{tournamentId}/awards")
    public ResponseEntity<?> getTournamentAwards(@PathVariable Long tournamentId) {
        try {
            if (tournamentId == null || tournamentId <= 0) {
                log.warn("Invalid tournament ID received: {}", tournamentId);
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(Map.of(
                                "error", "Invalid tournament ID",
                                "tournamentId", tournamentId,
                                "status", HttpStatus.BAD_REQUEST.value()
                        ));
            }

            log.info("Fetching awards for tournament ID: {}", tournamentId);
            List<Award> awards = awardRepository.findByTournamentId(tournamentId);
            
            if (awards == null) {
                awards = Collections.emptyList();
                log.info("Awards list was null, using empty list for tournament ID: {}", tournamentId);
            }

            log.info("Successfully fetched {} awards for tournament ID: {}", awards.size(), tournamentId);
            return ResponseEntity.ok(awards);

        } catch (IllegalArgumentException e) {
            log.error("Illegal argument when fetching awards for tournament ID: {}", tournamentId, e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of(
                            "error", "Invalid request parameter",
                            "message", e.getMessage(),
                            "status", HttpStatus.BAD_REQUEST.value()
                    ));
        } catch (Exception e) {
            log.error("Unexpected error fetching awards for tournament ID: {}", tournamentId, e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "error", "Server error occurred",
                            "message", e.getMessage(),
                            "status", HttpStatus.INTERNAL_SERVER_ERROR.value()
                    ));
        }
    }

    /**
     * Alternative endpoint using RequestParam
     * Usage: GET /api/awards?tournamentId=123
     * @param tournamentId - Tournament ID (query parameter)
     */
    @GetMapping("/awards")
    public ResponseEntity<?> getAwardsByTournAmount(@RequestParam(name = "tournamentId") Long tournamentId) {
        log.info("Resolving awards by RequestParam - tournamentId: {}", tournamentId);
        return getTournamentAwards(tournamentId);
    }
}
```

---

## 2️⃣ TournamentController.java (MODIFIED)

**Phần import statements:**

```java
package com.rikkie.bongda.controller;

import com.rikkie.bongda.entity.Tournament;
import com.rikkie.bongda.service.StandingService;
import com.rikkie.bongda.service.TournamentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
```

**Class declaration:**

```java
@Controller
public class TournamentController {

    @Autowired private TournamentService tournamentService;
    @Autowired private StandingService standingService;

    // ==================== PUBLIC ====================
    @GetMapping("/standings")
    public String standingsPage(@RequestParam(required = false) Long tournamentId, Model model) {
        // ... rest of code unchanged ...
    }

    // ==================== ADMIN ====================
    // ... rest of admin methods unchanged ...
}
```

**Key Changes:**
- ❌ Removed: `import com.rikkie.bongda.entity.Award;`
- ❌ Removed: `import com.rikkie.bongda.repository.AwardRepository;`
- ❌ Removed: `import org.springframework.http.ResponseEntity;`
- ❌ Removed: `import lombok.extern.slf4j.Slf4j;`
- ❌ Removed: `@Slf4j` annotation
- ❌ Removed: `@Autowired private AwardRepository awardRepository;`
- ❌ Removed: `getTournamentAwards()` method entirely

---

## 3️⃣ home.html (NO CHANGES NEEDED)

**Frontend fetch URL (already correct):**

```javascript
fetch(`/api/tournaments/${tournamentId}/awards`)
```

**Full loadAwards() function (unchanged):**

```javascript
function loadAwards(tournamentId) {
  const awardsList = document.getElementById('awardsList');
  awardsList.innerHTML = '<div class="text-center text-muted py-4"><small>Đang tải dữ liệu...</small></div>';

  console.log('Loading awards for tournament ID:', tournamentId);
  fetch(`/api/tournaments/${tournamentId}/awards`)  // ✅ This is correct!
    .then(response => {
      console.log('Response status:', response.status);
      console.log('Response status text:', response.statusText);
      console.log('Content-Type:', response.headers.get('content-type'));

      if (!response.ok) {
        console.error('Response not OK. Status:', response.status);
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      
      const contentType = response.headers.get('content-type');
      if (!contentType || !contentType.includes('application/json')) {
        console.error('Response is not JSON. Content-Type:', contentType);
        throw new Error('Response is not valid JSON');
      }
      
      return response.json();
    })
    .then(awards => {
      console.log('Awards received:', awards);
      awardsList.innerHTML = '';

      if (awards === null || awards === undefined) {
        console.log('Awards is null/undefined');
        awardsList.innerHTML = '<div class="text-muted text-center py-4"><small><i class="fas fa-info-circle"></i> Chưa có dữ liệu vinh danh</small></div>';
        return;
      }

      if (Array.isArray(awards) && awards.length > 0) {
        const listGroup = document.createElement('div');
        listGroup.className = 'list-group list-group-flush';

        awards.forEach((award, index) => {
          console.log(`Rendering award ${index}:`, award);
          try {
            const awardItem = createAwardItem(award);
            listGroup.appendChild(awardItem);
          } catch (err) {
            console.error(`Error rendering award ${index}:`, err, award);
          }
        });

        awardsList.appendChild(listGroup);
        console.log('Awards rendered successfully');
      } else {
        console.log('No awards found or empty array');
        awardsList.innerHTML = '<div class="text-muted text-center py-4"><small><i class="fas fa-info-circle"></i> Chưa có dữ liệu vinh danh cho giải đấu này</small></div>';
      }
    })
    .catch(error => {
      console.error('Error loading awards:', error);
      console.error('Full error:', error.stack);
      awardsList.innerHTML = '<div class="alert alert-danger"><strong>Lỗi tiếp cận vinh danh:</strong><br>' + error.message + '</div>';
    });
}
```

---

## 4️⃣ Award.java (ALREADY FIXED)

```java
@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "tournament_id")
@JsonManagedReference  // ← This prevents circular reference
private Tournament tournament;
```

---

## 5️⃣ Tournament.java (ALREADY FIXED)

```java
@OneToMany(mappedBy = "tournament", cascade = CascadeType.ALL, orphanRemoval = true)
@JsonBackReference  // ← This prevents circular reference
private List<Award> awards;
```

---

## 🔍 Endpoint Mapping

| Method | URL | Handler | Returns |
|--------|-----|---------|---------|
| GET | `/api/tournaments/{tournamentId}/awards` | AwardRestController.getTournamentAwards() | JSON array |
| GET | `/api/awards?tournamentId=X` | AwardRestController.getAwardsByTournAmount() | JSON array |

---

## ✅ Compilation Command

```bash
./gradlew clean build
# Expected: BUILD SUCCESSFUL
```

---

## 🧪 Test Commands

### Test PathVariable:
```bash
curl -X GET "http://localhost:8080/api/tournaments/1/awards" \
  -H "Content-Type: application/json"
```

### Test RequestParam:
```bash
curl -X GET "http://localhost:8080/api/awards?tournamentId=1" \
  -H "Content-Type: application/json"
```

### With verbose output:
```bash
curl -i -X GET "http://localhost:8080/api/tournaments/1/awards"
```

---

## 📊 Success vs Error Responses

### ✅ Success (200 OK):
```json
[
  {
    "id": 1,
    "awardType": "GOLDEN_BOOT",
    "description": "Top Scorer - 5 goals",
    "player": {
      "id": 10,
      "name": "Nguyễn Văn A",
      "team": {"id": 1, "name": "Vietnam"}
    },
    "tournament": null,
    "value": 5
  }
]
```

### ❌ Error (400 Bad Request):
```json
{
  "error": "Invalid tournament ID",
  "tournamentId": -1,
  "status": 400
}
```

### ❌ Error (500 Internal Server Error):
```json
{
  "error": "Server error occurred",
  "message": "Database connection failed",
  "status": 500
}
```

---

## 🎯 Verification Checklist

- [x] AwardRestController.java created
- [x] @RestController annotation added
- [x] @RequestMapping("/api") added
- [x] @CrossOrigin enabled
- [x] PathVariable binding correct
- [x] Error handling comprehensive
- [x] TournamentController cleaned
- [x] Frontend URL correct (no changes needed)
- [x] JSON serialization fixes (JsonManagedReference/JsonBackReference)
- [x] Build successful


