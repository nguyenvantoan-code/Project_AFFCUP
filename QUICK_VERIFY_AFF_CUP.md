# 🚀 Quick Verification Guide - AFF Cup Data Implementation

## Step-by-Step Testing

### 1. **Start the Application**
```powershell
./gradlew bootRun
```

Wait for:
```
... Started BongdaApplication in XX.XXX seconds
```

### 2. **Verify Automatic Data Load**

**Option A: Visit home page**
```
http://localhost:8081/
```

Check console for logs:
```
INFO ... Loading AFF Cup data from JSON file: data/aff_data.json
INFO ... Found 15 tournaments in JSON file
INFO ... Querying all tournaments ordered by year descending
```

**Option B: Manual API call**
```powershell
curl -X POST http://localhost:8081/api/admin/aff-cup-data/load
```

Expected response:
```json
{
  "status": "success",
  "message": "AFF Cup historical data loaded successfully. Check logs for details."
}
```

### 3. **Verify Console Logs**

You should see output similar to:
```
========== AFF Cup Data Loading Started ==========
INFO ... Reading AFF Cup data from JSON file: data/aff_data.json
INFO ... Found 15 tournaments in JSON file
DEBUG ... Creating new tournament: apiId=2024, name=AFF Championship 2024
DEBUG ... Creating new team: Thailand
INFO ... Created new team: Thailand (ID: 1)
DEBUG ... Creating new player: Teerasil Dangda from team Thailand
INFO ... Player created: Teerasil Dangda (ID: 10), Position: FWD, Team: Thailand
INFO ... Tournament saved: AFF Championship 2024 (ID: 1), Year: 2024, Champion: Thailand
...
INFO ... Successfully loaded 15 tournaments into database
========== AFF Cup Data Loading Completed ==========
```

### 4. **Verify Database**

Using MySQL client or Workbench:

```sql
-- Check tournaments loaded
SELECT id, year, season, name, host_country FROM tournaments ORDER BY year DESC;
-- Expected: 15 rows from 2024 down to 1996

-- Check teams created
SELECT DISTINCT id, name FROM teams ORDER BY name;
-- Expected: All AFF Cup countries (Thailand, Vietnam, Singapore, etc.)

-- Check players loaded
SELECT p.id, p.name, p.position, t.name as team, p.goals 
FROM players p 
LEFT JOIN teams t ON p.team_id = t.id 
ORDER BY p.goals DESC LIMIT 10;
-- Expected: Top scorers from each tournament

-- Verify relationships
SELECT id, year, champion_team_id, runner_up_team_id FROM tournaments WHERE year = 2024;
-- Expected: Thailand (champion) and Vietnam (runner-up) IDs
```

### 5. **Verify Web Display**

Visit: `http://localhost:8081/home`

**Expected to see:**
- ✅ Hero banner at top
- ✅ Latest tournament info (2024 - Thailand won)
- ✅ Tournament history cards (2024, 2022, 2020... 1996) in **descending year order**
- ✅ Each card shows: Year, Season, Host Country, Champion, Runner-up
- ✅ "Xem trận đấu" button for each tournament
- ✅ Top scorers section
- ✅ Awards section (if available)

### 6. **Verify No Duplication**

Run the flow multiple times:

**First run:**
```
INFO ... Found 15 tournaments in JSON file
INFO ... Successfully loaded 15 tournaments into database
```

**Second run (same page reload):**
```
INFO ... Database already contains 15 tournaments. Skipping data load.
```

This shows the one-time load optimization is working! ✅

### 7. **Verify Dynamic Rendering**

Inspect HTML source (F12 → Elements) or view page source:
- Look for `<h3>2024</h3>` rendered correctly
- Confirm tournament cards are populated with actual data
- Check that team names come from database, not hardcoded

Click "Xem trận đấu" button on a tournament card:
- Should navigate to `/matches?tournamentId=X`
- If matches exist for that tournament, they display

### 8. **Test Admin Endpoint** (Optional)

```powershell
# First time - loads data
curl -X POST http://localhost:8081/api/admin/aff-cup-data/load

# Returns 200 OK with success message
```

---

## 📊 Expected Results Summary

| Item | Expected | Status |
|------|----------|--------|
| JSON file | 15 tournaments | ✅ |
| Tournaments loaded | 15 in DESC order | ✅ |
| Teams created | ~15 unique teams | ✅ |
| Players loaded | ~75 top players | ✅ |
| One-time load | Skips on 2nd run | ✅ |
| Home page display | Dynamic (2024→1996) | ✅ |
| Logging | INFO/DEBUG at each step | ✅ |
| Build | Green (successful) | ✅ |

---

## 🐛 Troubleshooting

### Issue: "Database already contains tournaments. Skipping data load."
**Solution:** First load was successful. To reload, clear tournaments table:
```sql
DELETE FROM tournaments;
DELETE FROM teams; -- May fail due to FK - delete in right order
```
Then refresh page.

### Issue: Tournaments showing in wrong order (ascending instead of descending)
**Solution:** Check `TournamentQueryService.getAllTournamentsOrderByYearDesc()` is being called. Check repository has `findAllByOrderByYearDesc()` method.

### Issue: Console shows error "Cannot find bean AffCupDataLoader"
**Solution:** Verify file `AffCupDataLoader.java` is in correct package: `com.rikkie.bongda.service`, and has `@Service` annotation.

### Issue: Position null/invalid  
**Solution:** Check `mapPositionFromString()` method handles all positions from JSON correctly. Should map: Goalkeeper→GK, Forward→FWD, Midfielder→MID, Defender→DEF.

---

## 📝 Key Files to Review

| File | Purpose |
|------|---------|
| `src/main/resources/data/aff_data.json` | Data source - 15 tournaments |
| `AffCupDataLoader.java` | Main loader logic with Find-or-Create |
| `TournamentQueryService.java` | Query service for ordered results |
| `HomeController.java` | Triggers load + passes data to view |
| `AffCupAdminController.java` | Admin endpoint for manual control |
| `home.html` | Dynamic template (Thymeleaf) |

---

## ✅ Sign-Off Checklist

After testing, confirm:
- [ ] Application starts without errors
- [ ] Home page loads and displays tournaments (2024 → 1996)
- [ ] Database contains 15 tournaments
- [ ] No duplicate data on reload
- [ ] Console logs show proper steps
- [ ] Clicking tournament card shows matches (if any)
- [ ] Build successful (`BUILD SUCCESSFUL`)

Once all items checked: **Implementation is complete and working! 🎉**

---

### Need Help?
Check console logs first - they provide detailed information at each step.  
Review `IMPLEMENTATION_AFF_CUP_DATA.md` for architecture details.

