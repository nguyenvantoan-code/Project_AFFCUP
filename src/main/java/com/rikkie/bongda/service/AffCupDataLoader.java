package com.rikkie.bongda.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rikkie.bongda.dto.AffCupDataDto;
import com.rikkie.bongda.dto.PlayerDataDto;
import com.rikkie.bongda.entity.*;
import com.rikkie.bongda.entity.Player.Position;
import com.rikkie.bongda.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.time.LocalDateTime;
import com.fasterxml.jackson.core.type.TypeReference;

@Service
@Slf4j
public class AffCupDataLoader {

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private MatchRepository matchRepository;

    @Autowired
    private MatchEventRepository matchEventRepository;

    @Autowired
    private AwardRepository awardRepository;

    @Autowired
    private StandingRepository standingRepository;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * Load AFF Cup historical data from JSON file into the database.
     * Automatically clears existing data before loading new data.
     */
    @Transactional
    public void loadAffCupData() {
        log.info("========== AFF Cup Data Loading Started ==========");

        clearDatabase();

        try {
            log.info("Reading AFF Cup data from JSON file: data/aff_data.json");
            InputStream inputStream = new ClassPathResource("data/aff_data.json").getInputStream();

            JsonNode rootNode = objectMapper.readTree(inputStream);

            if (rootNode == null || !rootNode.isArray()) {
                log.warn("Invalid or empty JSON structure");
                return;
            }

            log.info("Found {} tournaments in JSON file", rootNode.size());

            int processedCount = 0;
            for (JsonNode tournamentNode : rootNode) {
                // Load teams for this tournament
                if (tournamentNode.has("teams") && tournamentNode.get("teams").isArray()) {
                    processTeams(tournamentNode.get("teams"));
                }

                // Process tournament data
                Tournament savedTournament = processTournamentData(tournamentNode);

                // Process matches if available
                if (savedTournament != null && tournamentNode.has("matches") && tournamentNode.get("matches").isArray()) {
                    processMatches(tournamentNode.get("matches"), savedTournament);
                }

                processedCount++;
            }

            log.info("Successfully loaded {} tournaments into database", processedCount);
            log.info("========== AFF Cup Data Loading Completed ==========");

        } catch (Exception e) {
            log.error("Error loading AFF Cup data from JSON", e);
            throw new RuntimeException("Failed to load AFF Cup data", e);
        }
    }

    /**
     * Process teams array from JSON: coach, stadium, foundedYear
     */
    private void processTeams(JsonNode teamsNode) {
        for (JsonNode teamNode : teamsNode) {
            try {
                String teamName = teamNode.has("name") ? teamNode.get("name").asText() : null;
                if (teamName == null || teamName.trim().isEmpty()) {
                    continue;
                }

                String coach = teamNode.has("coach") ? teamNode.get("coach").asText() : null;
                String stadium = teamNode.has("stadium") ? teamNode.get("stadium").asText() : null;
                Integer foundedYear = teamNode.has("foundedYear") ? teamNode.get("foundedYear").asInt() : null;

                Team team = teamRepository.findByName(teamName)
                        .orElseGet(() -> {
                            Team newTeam = Team.builder()
                                    .name(teamName)
                                    .stadium(stadium)
                                    .foundedYear(foundedYear)
                                    .build();
                            return teamRepository.save(newTeam);
                        });

                // Update if found
                if (stadium != null) team.setStadium(stadium);
                if (foundedYear != null) team.setFoundedYear(foundedYear);

                teamRepository.save(team);
                log.debug("Processed team: {} - coach: {}, stadium: {}, founded: {}",
                        teamName, coach, stadium, foundedYear);

            } catch (Exception e) {
                log.error("Error processing team", e);
            }
        }
    }

    /**
     * Clear all relevant tables in correct order to avoid Foreign Key Constraints.
     */
    private void clearDatabase() {
        try {
            log.info("Starting database cleanup...");

            log.debug("Clearing MatchEvents...");
            matchEventRepository.deleteAllInBatch();

            log.debug("Clearing Matches...");
            matchRepository.deleteAllInBatch();

            log.debug("Clearing Standings...");
            standingRepository.deleteAllInBatch();

            log.debug("Clearing Awards...");
            awardRepository.deleteAllInBatch();

            log.debug("Clearing Players...");
            playerRepository.deleteAllInBatch();

            log.debug("Clearing Teams...");
            teamRepository.deleteAllInBatch();

            log.debug("Clearing Tournaments...");
            tournamentRepository.deleteAllInBatch();

            log.info("Database cleanup completed successfully");

        } catch (Exception e) {
            log.error("Error during database cleanup", e);
            throw new RuntimeException("Failed to clear database", e);
        }
    }

    /**
     * Process a single tournament: create teams, players, and save tournament.
     */
    private Tournament processTournamentData(JsonNode tournamentNode) {
        try {
            AffCupDataDto tournamentDto = objectMapper.treeToValue(tournamentNode, AffCupDataDto.class);

            log.info("Processing tournament: year={}, host={}", tournamentDto.getYear(), tournamentDto.getHost());

            Team championTeam = findOrCreateTeam(tournamentDto.getChampion());
            Team runnerUpTeam = findOrCreateTeam(tournamentDto.getRunnerUp());

            Tournament tournament = Tournament.builder()
                    .year(tournamentDto.getYear())
                    .season(String.valueOf(tournamentDto.getYear()))
                    .hostCountry(tournamentDto.getHost())
                    .championTeam(championTeam)
                    .runnerUpTeam(runnerUpTeam)
                    .name("AFF Championship " + tournamentDto.getYear())
                    .build();

            Tournament savedTournament = tournamentRepository.save(tournament);

            if (tournamentDto.getTopScorers() != null && !tournamentDto.getTopScorers().isEmpty()) {
                for (PlayerDataDto playerDto : tournamentDto.getTopScorers()) {
                    processTopPlayer(playerDto, savedTournament);
                }
            }

            return savedTournament;

        } catch (Exception e) {
            log.error("Error processing tournament data", e);
            return null;
        }
    }

    private void processMatches(JsonNode matchesNode, Tournament savedTournament) {
        log.info("Loading matches for tournament {}", savedTournament.getYear());
        int matchCount = 0;

        for (JsonNode matchNode : matchesNode) {
            try {
                String homeTeamName = matchNode.has("homeTeam") ? matchNode.get("homeTeam").asText() : "Unknown";
                String awayTeamName = matchNode.has("awayTeam") ? matchNode.get("awayTeam").asText() : "Unknown";

                Team homeTeam = findOrCreateTeam(homeTeamName);
                Team awayTeam = findOrCreateTeam(awayTeamName);

                Match match = new Match();
                match.setTournament(savedTournament);
                match.setHomeTeam(homeTeam);
                match.setAwayTeam(awayTeam);

                if (matchNode.hasNonNull("homeScore")) {
                    match.setHomeScore(matchNode.get("homeScore").asInt());
                }
                if (matchNode.hasNonNull("awayScore")) {
                    match.setAwayScore(matchNode.get("awayScore").asInt());
                }

                if (matchNode.hasNonNull("matchDate")) {
                    try {
                        match.setMatchDate(LocalDateTime.parse(matchNode.get("matchDate").asText()));
                    } catch (Exception timeEx) {
                        match.setMatchDate(LocalDateTime.now());
                    }
                }

                if (matchNode.hasNonNull("status")) {
                    try {
                        String statusStr = matchNode.get("status").asText().toUpperCase();
                        match.setStatus(Match.MatchStatus.valueOf(statusStr));
                    } catch (IllegalArgumentException e) {
                        match.setStatus(Match.MatchStatus.FINISHED);
                    }
                } else {
                    match.setStatus(Match.MatchStatus.FINISHED);
                }

                if (matchNode.hasNonNull("stadium")) {
                    match.setStadium(matchNode.get("stadium").asText());
                }
                if(matchNode.hasNonNull("highlightUrl")){
                    match.setHighlightUrl(matchNode.get("highlightUrl").asText());
                }

                Match savedMatch = matchRepository.save(match);
                matchCount++;

                if (matchNode.has("events") && matchNode.get("events").isArray()) {
                    for (JsonNode eventNode : matchNode.get("events")) {
                        try {
                            MatchEvent event = new MatchEvent();
                            event.setMatch(savedMatch);

                            if (eventNode.hasNonNull("minute")) {
                                event.setMinute(eventNode.get("minute").asInt());
                            }

                            if (eventNode.hasNonNull("eventType")) {
                                event.setEventType(MatchEvent.EventType.valueOf(eventNode.get("eventType").asText().toUpperCase()));
                            }

                            String eventTeamName = eventNode.hasNonNull("team") ? eventNode.get("team").asText() : "";
                            Team eventTeam = findOrCreateTeam(eventTeamName);
                            event.setTeam(eventTeam);

                            if (eventNode.hasNonNull("playerName")) {
                                String playerName = eventNode.get("playerName").asText();
                                Player player = playerRepository.findByNameAndTeamId(playerName, eventTeam.getId())
                                        .orElseGet(() -> {
                                            Player newPlayer = Player.builder()
                                                    .name(playerName)
                                                    .team(eventTeam)
                                                    .position(Position.FWD)
                                                    .goals(0)
                                                    .build();
                                            return playerRepository.save(newPlayer);
                                        });
                                event.setPlayer(player);
                            }

                            if (eventNode.hasNonNull("description")) {
                                event.setDescription(eventNode.get("description").asText());
                            }

                            matchEventRepository.save(event);
                        } catch (Exception evEx) {
                            log.error("Lỗi khi nạp diễn biến trận đấu", evEx);
                        }
                    }
                }

            } catch (Exception e) {
                log.error("Failed to process a match row", e);
            }
        }
        log.info("Successfully loaded {} matches for tournament {}", matchCount, savedTournament.getYear());
    }

    private Team findOrCreateTeam(String teamName) {
        String safeName = (teamName == null || teamName.trim().isEmpty()) ? "Unknown" : teamName.trim();
        return teamRepository.findByName(safeName)
                .orElseGet(() -> {
                    Team newTeam = Team.builder().name(safeName).build();
                    return teamRepository.save(newTeam);
                });
    }

    private void processTopPlayer(PlayerDataDto playerDto, Tournament tournament) {
        try {
            Team playerTeam = findOrCreateTeam(playerDto.getTeam());
            int currentGoals = playerDto.getGoals() != null ? playerDto.getGoals() : 0;

            java.util.Optional<Player> existingPlayerOpt = playerRepository.findByNameAndTeamId(playerDto.getName(), playerTeam.getId());

            Player player;
            if (existingPlayerOpt.isPresent()) {
                player = existingPlayerOpt.get();
                player.setGoals(player.getGoals() + currentGoals);
                player = playerRepository.save(player);
                log.debug("Updated existing player: {}, added {} goals. Total history goals: {}",
                        player.getName(), currentGoals, player.getGoals());
            } else {
                log.debug("Creating new player: {} from team {}", playerDto.getName(), playerTeam.getName());
                Player newPlayer = Player.builder()
                        .name(playerDto.getName())
                        .position(mapPositionFromString(playerDto.getPosition()))
                        .team(playerTeam)
                        .goals(currentGoals)
                        .build();
                player = playerRepository.save(newPlayer);
            }

            try {
                Award topScorerAward = Award.builder()
                        .awardType(Award.AwardType.GOLDEN_BOOT)
                        .description("Top Scorer - " + currentGoals + " goals")
                        .player(player)
                        .tournament(tournament)
                        .value(currentGoals)
                        .build();

                awardRepository.save(topScorerAward);

            } catch (Exception e) {
                log.warn("Could not save award record for player {}: {}", playerDto.getName(), e.getMessage());
            }

        } catch (Exception e) {
            log.error("Error processing top player {} from team {}", playerDto.getName(), playerDto.getTeam(), e);
        }
    }

    private Position mapPositionFromString(String positionStr) {
        if (positionStr == null) return Position.FWD;
        return switch (positionStr.toUpperCase()) {
            case "GOALKEEPER" -> Position.GK;
            case "DEFENDER" -> Position.DEF;
            case "MIDFIELDER" -> Position.MID;
            default -> Position.FWD;
        };
    }
}