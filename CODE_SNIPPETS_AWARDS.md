# 📝 Code Snippets - Đoạn Code Chỉnh Sửa Hoàn Chỉnh

## 1️⃣ TournamentController.java - REST API Endpoint

### 🔹 Import Statements
```java
package com.rikkie.bongda.controller;

import com.rikkie.bongda.entity.Tournament;
import com.rikkie.bongda.entity.Award;  // ← THÊM
import com.rikkie.bongda.service.StandingService;
import com.rikkie.bongda.service.TournamentService;
import com.rikkie.bongda.repository.AwardRepository;  // ← THÊM
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;  // ← THÊM
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
```

### 🔹 Autowired Fields
```java
@Controller
public class TournamentController {

    @Autowired private TournamentService tournamentService;
    @Autowired private StandingService standingService;
    @Autowired private AwardRepository awardRepository;  // ← THÊM
```

### 🔹 REST Endpoint Method
```java
    // ==================== PUBLIC ====================
    @GetMapping("/standings")
    public String standingsPage(@RequestParam(required = false) Long tournamentId, Model model) {
        List<Tournament> tournaments = tournamentService.getAllTournaments();
        model.addAttribute("tournaments", tournaments);

        Long activeId = tournamentId;
        if (activeId == null && !tournaments.isEmpty()) {
            activeId = tournaments.get(0).getId();
        }

        if (activeId != null) {
            model.addAttribute("standings", standingService.getStandingsByTournamentId(activeId));
            model.addAttribute("activeTournamentId", activeId);
        }
        return "standings";
    }

    /**
     * REST API endpoint to get awards for a specific tournament
     * Returns JSON list of awards
     * Usage: /api/tournaments/123/awards
     */
    @GetMapping("/api/tournaments/{tournamentId}/awards")
    @ResponseBody
    public ResponseEntity<List<Award>> getTournamentAwards(@PathVariable Long tournamentId) {
        try {
            List<Award> awards = awardRepository.findByTournamentId(tournamentId);
            return ResponseEntity.ok(awards);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
```

---

## 2️⃣ home.html - Tournament Tabs & JavaScript

### 🔹 Section Header (with dynamic ID)
```html
    <!-- ===== AWARDS & TOP SCORERS ===== -->
    <section class="mb-5" th:if="${latestTournament != null}">
      <h2 class="h2 fw-bold mb-4">
        <i class="fas fa-award me-2" style="color: #d62828;"></i>
        Vinh danh cá nhân - Kỳ giải <span id="selectedTournamentSeason" th:text="${latestTournament.season}"></span>
      </h2>
```

### 🔹 Tournament Selector Tabs
```html
      <!-- Tournament Tabs Selector for Awards -->
      <div class="mb-4" style="display: flex; gap: 10px; flex-wrap: wrap; border-bottom: 2px solid #eee; padding-bottom: 10px;">
        <button type="button" 
                class="tournament-award-tab btn btn-sm btn-outline-primary"
                th:each="t : ${tournaments}"
                th:data-tournament-id="${t.id}"
                th:data-season="${t.season + ' - Năm ' + t.year}"
                th:classappend="${t.id == latestTournament.id} ? 'active btn-primary text-white'"
                th:text="${t.season + ' (' + t.year + ')'}">
          Tournament
        </button>
      </div>
```

### 🔹 Awards Container (with dynamic ID)
```html
      <div class="row g-4">

        <!-- AWARDS COLUMN -->
        <div class="col-lg-6" id="awardsContainer" th:if="${awards != null}">
          <div class="card border-0 shadow-sm h-100">
            <div class="card-header bg-white border-bottom" style="border-bottom: 3px solid #d62828 !important;">
              <h5 class="card-title mb-0 fw-bold">
                <i class="fas fa-medal me-2"></i>Những vinh danh
              </h5>
            </div>
            <div class="card-body" id="awardsList">
              <!-- Dynamic content will be rendered by JavaScript -->
              <div class="list-group list-group-flush" th:if="${awards.size() > 0}">
                <div class="list-group-item border-0 px-0 py-3" th:each="a : ${awards}">
                  <div class="row align-items-center">
                    <div class="col-auto">
                      <span class="badge" th:classappend="${a.awardType == 'GOLDEN_BOOT' ? 'bg-warning text-dark' : a.awardType == 'BEST_PLAYER' ? 'bg-info' : 'bg-success'}">
                        <i th:class="${a.awardType == 'GOLDEN_BOOT' ? 'fas fa-shoe-prints' : a.awardType == 'BEST_PLAYER' ? 'fas fa-star' : 'fas fa-trophy'}"></i>
                        <span th:if="${a.awardType == 'GOLDEN_BOOT'}">Vua phá lưới</span>
                        <span th:if="${a.awardType == 'BEST_PLAYER'}">Cầu thủ xuất sắc</span>
                        <span th:if="${a.awardType == 'BEST_GOALKEEPER'}">Thủ môn xuất sắc</span>
                        <span th:if="${a.awardType == 'BEST_YOUNG_PLAYER'}">Cầu thủ trẻ hay nhất</span>
                        <span th:if="${a.awardType == 'MVP'}">MVP</span>
                      </span>
                    </div>
                    <div class="col">
                      <div class="fw-bold" th:text="${a.player != null ? a.player.name : 'N/A'}"></div>
                      <small class="text-muted" th:text="${a.description}"></small>
                      <div class="mt-1" th:if="${a.value != null}">
                        <small class="badge bg-light text-dark" th:text="${'Giá trị: ' + a.value}"></small>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div class="text-muted text-center py-4" th:if="${awards.isEmpty()}">
                <small><i class="fas fa-info-circle"></i> Chưa có dữ liệu vinh danh</small>
              </div>
            </div>
          </div>
        </div>

        <!-- TOP SCORERS COLUMN (unchanged) -->
        <div class="col-lg-6">
          <div class="card border-0 shadow-sm h-100">
            <div class="card-header bg-white border-bottom" style="border-bottom: 3px solid #0b3d91 !important;">
              <h5 class="card-title mb-0 fw-bold">
                <i class="fas fa-fire me-2"></i>Top ghi bàn
              </h5>
            </div>
            <div class="card-body">
              <div class="list-group list-group-flush" th:if="${topScorers != null and topScorers.size() > 0}">
                <div class="list-group-item border-0 px-0 py-3" th:each="p, iterStat : ${topScorers}">
                  <div class="row align-items-center">
                    <div class="col-auto text-center" style="min-width: 40px;">
                      <span class="fw-bold fs-5" th:text="${iterStat.count}"></span>
                    </div>
                    <div class="col">
                      <div class="fw-bold" th:text="${p.name}"></div>
                      <small class="text-muted" th:text="${p.team != null ? p.team.name : 'N/A'}"></small>
                    </div>
                    <div class="col-auto text-end">
                      <span class="badge bg-danger" th:text="${p.goals + ' bàn'}"></span>
                      <div class="small text-muted" th:if="${p.assists != null}">
                        <span th:text="${p.assists + ' kiến tạo'}"></span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
              <div class="text-muted text-center py-4" th:if="${topScorers == null or topScorers.isEmpty()}">
                <small><i class="fas fa-info-circle"></i> Chưa có dữ liệu ghi bàn</small>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
```

### 🔹 JavaScript - Event Listeners & Functions
```html
    <!-- JavaScript for Dynamic Awards Loading -->
    <script th:inline="javascript">
      // Tournament tab click handler for awards
      document.querySelectorAll('.tournament-award-tab').forEach(function(tab) {
        tab.addEventListener('click', function() {
          const tournamentId = this.dataset.tournamentId;
          const seasonText = this.dataset.season;

          // Update active tab
          document.querySelectorAll('.tournament-award-tab').forEach(function(t) {
            t.classList.remove('active', 'btn-primary', 'text-white');
            t.classList.add('btn-outline-primary');
          });
          this.classList.add('active', 'btn-primary', 'text-white');
          this.classList.remove('btn-outline-primary');

          // Update season text in header
          document.getElementById('selectedTournamentSeason').textContent = seasonText;

          // Load awards for selected tournament
          loadAwards(tournamentId);
        });
      });

      /**
       * Function to load and render awards for a tournament
       * @param {number} tournamentId - The tournament ID
       */
      function loadAwards(tournamentId) {
        // Show loading state
        const awardsList = document.getElementById('awardsList');
        awardsList.innerHTML = '<div class="text-center text-muted py-4"><small>Đang tải dữ liệu...</small></div>';

        // Call API to fetch awards
        fetch(`/api/tournaments/${tournamentId}/awards`)
          .then(response => {
            if (!response.ok) {
              throw new Error('Failed to load awards');
            }
            return response.json();
          })
          .then(awards => {
            // Clear previous content
            awardsList.innerHTML = '';

            if (awards && awards.length > 0) {
              // Create list group
              const listGroup = document.createElement('div');
              listGroup.className = 'list-group list-group-flush';

              // Render each award
              awards.forEach(award => {
                const awardItem = createAwardItem(award);
                listGroup.appendChild(awardItem);
              });

              awardsList.appendChild(listGroup);
            } else {
              // Show empty state
              awardsList.innerHTML = '<div class="text-muted text-center py-4"><small><i class="fas fa-info-circle"></i> Chưa có dữ liệu vinh danh</small></div>';
            }
          })
          .catch(error => {
            console.error('Error loading awards:', error);
            awardsList.innerHTML = '<div class="alert alert-danger">Lỗi khi tải dữ liệu vinh danh</div>';
          });
      }

      /**
       * Create award item HTML element
       * @param {object} award - Award data object
       * @returns {HTMLElement} - Award item element
       */
      function createAwardItem(award) {
        const item = document.createElement('div');
        item.className = 'list-group-item border-0 px-0 py-3';

        // Determine award type icon and label
        let awardTypeClass = 'bg-success';
        let awardTypeIcon = 'fas fa-trophy';
        let awardTypeLabel = 'Giải thưởng';

        if (award.awardType === 'GOLDEN_BOOT') {
          awardTypeClass = 'bg-warning text-dark';
          awardTypeIcon = 'fas fa-shoe-prints';
          awardTypeLabel = 'Vua phá lưới';
        } else if (award.awardType === 'BEST_PLAYER') {
          awardTypeClass = 'bg-info';
          awardTypeIcon = 'fas fa-star';
          awardTypeLabel = 'Cầu thủ xuất sắc';
        } else if (award.awardType === 'BEST_GOALKEEPER') {
          awardTypeClass = 'bg-success';
          awardTypeIcon = 'fas fa-hand-fist';
          awardTypeLabel = 'Thủ môn xuất sắc';
        } else if (award.awardType === 'BEST_YOUNG_PLAYER') {
          awardTypeClass = 'bg-success';
          awardTypeIcon = 'fas fa-crown';
          awardTypeLabel = 'Cầu thủ trẻ hay nhất';
        } else if (award.awardType === 'MVP') {
          awardTypeClass = 'bg-danger';
          awardTypeIcon = 'fas fa-bolt';
          awardTypeLabel = 'MVP';
        }

        const playerName = award.player && award.player.name ? award.player.name : 'N/A';
        const description = award.description || '';
        const value = award.value ? award.value : '';

        item.innerHTML = `
          <div class="row align-items-center">
            <div class="col-auto">
              <span class="badge ${awardTypeClass}">
                <i class="${awardTypeIcon}"></i>
                ${awardTypeLabel}
              </span>
            </div>
            <div class="col">
              <div class="fw-bold">${playerName}</div>
              <small class="text-muted">${description}</small>
              ${value ? `<div class="mt-1"><small class="badge bg-light text-dark">Giá trị: ${value}</small></div>` : ''}
            </div>
          </div>
        `;

        return item;
      }
    </script>
```

---

## 🔑 Key Points

### Tournament Tabs
- **Class:** `tournament-award-tab`
- **Data attributes:** 
  - `data-tournament-id` - Tournament ID để gọi API
  - `data-season` - Season text để update header
- **Active class:** `active btn-primary text-white`

### Awards List Container
- **ID:** `awardsList` - Target cho JavaScript update
- **Initial state:** Render từ Thymeleaf (server-side)
- **Dynamic state:** JavaScript replace content sau khi click tab

### API Endpoint
- **Path:** `/api/tournaments/{tournamentId}/awards`
- **Method:** GET
- **Response:** JSON array of Award objects
- **Error handling:** Try-catch, return 400 badRequest

### JavaScript Functions
1. **Event Listener** - Handle tab click
2. **loadAwards()** - Fetch from API, show loading, render result
3. **createAwardItem()** - Create HTML element for each award

---

## ✅ Checklist Implement

- [ ] Update TournamentController.java
  - [ ] Add imports
  - [ ] Add @Autowired AwardRepository
  - [ ] Add REST endpoint method
- [ ] Update home.html
  - [ ] Add tournament tabs selector
  - [ ] Change award container to dynamic
  - [ ] Add JavaScript event listeners
  - [ ] Add loadAwards() function
  - [ ] Add createAwardItem() function
- [ ] Test
  - [ ] Click tournament tab → awards update
  - [ ] Check API response in F12 Network tab
  - [ ] Verify no page reload
  - [ ] Test error handling
- [ ] Deploy
  - [ ] Run `./gradlew clean build`
  - [ ] Verify build success
  - [ ] Deploy to server
  - [ ] Test in production

---

## 🐛 Common Issues

### Issue 1: Awards không update khi click tab
**Solution:** Check F12 Console & Network
- Network tab: `/api/tournaments/{id}/awards` response có data?
- Console: Có error không?
- HTML: Element `awardsList` tồn tại không?

### Issue 2: Tabs click không work
**Solution:**
```javascript
// F12 Console test
document.querySelectorAll('.tournament-award-tab').length  // Should > 0
```

### Issue 3: API returns 404
**Solution:** Check TournamentController có endpoint chưa
```bash
curl http://localhost:8080/api/tournaments/1/awards
```

### Issue 4: CORS error
**Solution:** Đảm bảo @ResponseBody & content-type JSON

---

## 📊 Before & After

| Aspect | Before | After |
|--------|--------|-------|
| Awards Display | Fixed (2024) | Dynamic (selected tournament) |
| Tournament Selection | Not available | Tabs selector |
| Page Reload | N/A | No reload on switch ✅ |
| API Call | No API | `/api/tournaments/{id}/awards` ✅ |
| User Experience | Static | Interactive & smooth ✅ |


