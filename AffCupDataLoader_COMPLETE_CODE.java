package com.rikkie.bongda.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rikkie.bongda.dto.AffCupDataDto;
import com.rikkie.bongda.dto.PlayerDataDto;
import com.rikkie.bongda.entity.Player;
import com.rikkie.bongda.entity.Player.Position;
import com.rikkie.bongda.entity.Team;
import com.rikkie.bongda.entity.Tournament;
import com.rikkie.bongda.entity.Award;
import com.rikkie.bongda.repository.PlayerRepository;
import com.rikkie.bongda.repository.TeamRepository;
import com.rikkie.bongda.repository.TournamentRepository;
import com.rikkie.bongda.repository.MatchRepository;
import com.rikkie.bongda.repository.MatchEventRepository;
import com.rikkie.bongda.repository.AwardRepository;
import com.rikkie.bongda.repository.StandingRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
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

        // Clear existing data before loading - removes Foreign Key constraints issues
        clearDatabase();

        try {
            // Read JSON file
            log.info("Reading AFF Cup data from JSON file: data/aff_data.json");
            InputStream inputStream = new ClassPathResource("data/aff_data.json").getInputStream();

            // Đọc trực tiếp thành một List mượt mà vì file JSON đã bỏ bọc ngoài
            java.util.List<AffCupDataDto> tournaments = objectMapper.readValue(
                    inputStream,
                    new TypeReference<java.util.List<AffCupDataDto>>() {}
            );

            if (tournaments == null || tournaments.isEmpty()) {
                log.warn("No tournaments found in JSON file");
                return;
            }

            log.info("Found {} tournaments in JSON file", tournaments.size());

            int processedCount = 0;
            for (AffCupDataDto tournamentDto : tournaments) {
                processTournamentData(tournamentDto);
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
     * Clear all relevant tables in correct order to avoid Foreign Key Constraints.
     * Order: MatchEvent -> Match -> Standing -> Award -> Player -> Team -> Tournament
     */
    private void clearDatabase() {
        try {
            log.info("Starting database cleanup...");

            // 1. Delete MatchEvents first (no dependencies)
            log.debug("Clearing MatchEvents...");
            matchEventRepository.deleteAllInBatch();

            // 2. Delete Matches (depends on Tournament)
            log.debug("Clearing Matches...");
            matchRepository.deleteAllInBatch();

            // 3. Delete Standings (depends on Tournament)
            log.debug("Clearing Standings...");
            standingRepository.deleteAllInBatch();

            // 4. Delete Awards (depends on Tournament and Player)
            log.debug("Clearing Awards...");
            awardRepository.deleteAllInBatch();

            // 5. Delete Players (depends on Team)
            log.debug("Clearing Players...");
            playerRepository.deleteAllInBatch();

            // 6. Delete Teams (depends on Tournament)
            log.debug("Clearing Teams...");
            teamRepository.deleteAllInBatch();

            // 7. Delete Tournaments (root entity, no dependencies)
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
    private void processTournamentData(AffCupDataDto tournamentDto) {
        log.info("Processing tournament: year={}, host={}", tournamentDto.getYear(), tournamentDto.getHost());

        try {
            // Create or find champion team
            Team championTeam = findOrCreateTeam(tournamentDto.getChampion());
            log.debug("Champion team ready: {} (ID: {})", championTeam.getName(), championTeam.getId());

            // Create or find runner-up team
            Team runnerUpTeam = findOrCreateTeam(tournamentDto.getRunnerUp());
            log.debug("Runner-up team ready: {} (ID: {})", runnerUpTeam.getName(), runnerUpTeam.getId());

            // Create tournament entity - FIX: Set season from year instead of null
            Tournament tournament = Tournament.builder()
                    .year(tournamentDto.getYear())
                    .season(String.valueOf(tournamentDto.getYear()))  // Fixed: No longer null
                    .hostCountry(tournamentDto.getHost())
                    .championTeam(championTeam)
                    .runnerUpTeam(runnerUpTeam)
                    .name("AFF Championship " + tournamentDto.getYear())
                    .build();

            Tournament savedTournament = tournamentRepository.save(tournament);
            log.info("Tournament saved: {} (ID: {}), Year: {}, Champion: {}, Runner-up: {}",
                    savedTournament.getName(), savedTournament.getId(),
                    savedTournament.getYear(), championTeam.getName(), runnerUpTeam.getName());

            // Process top scorers - Map Top Scorers vào giải đấu thông qua bảng Awards
            if (tournamentDto.getTopScorers() != null && !tournamentDto.getTopScorers().isEmpty()) {
                log.debug("Processing {} top scorers for tournament year {}",
                        tournamentDto.getTopScorers().size(), tournamentDto.getYear());

                for (PlayerDataDto playerDto : tournamentDto.getTopScorers()) {
                    processTopPlayer(playerDto, savedTournament);
                }
            }

        } catch (Exception e) {
            log.error("Error processing tournament year {}", tournamentDto.getYear(), e);
            throw new RuntimeException("Failed to process tournament", e);
        }
    }

    /**
     * Find or create a team by name.
     */
    private Team findOrCreateTeam(String teamName) {
        // Guard against null/empty team names in JSON
        String safeName = (teamName == null || teamName.trim().isEmpty()) ? "Unknown" : teamName.trim();

        return teamRepository.findByName(safeName)
                .orElseGet(() -> {
                    log.debug("Creating new team: {}", safeName);
                    Team newTeam = Team.builder()
                            .name(safeName)
                            .build();
                    Team savedTeam = teamRepository.save(newTeam);
                    log.debug("Team created: {} (ID: {})", savedTeam.getName(), savedTeam.getId());
                    return savedTeam;
                });
    }

    /**
     * Process a top player: create or update player with tournament context.
     * Links top scorer information to tournament via Award entity.
     */
    private void processTopPlayer(PlayerDataDto playerDto, Tournament tournament) {
        try {
            // Find or create team for the player
            Team playerTeam = findOrCreateTeam(playerDto.getTeam());

            // Find or create player
            Player player = playerRepository.findByNameAndTeamId(playerDto.getName(), playerTeam.getId())
                    .orElseGet(() -> {
                        log.debug("Creating new player: {} from team {}", playerDto.getName(), playerTeam.getName());
                        Player newPlayer = Player.builder()
                                .name(playerDto.getName())
                                .position(mapPositionFromString(playerDto.getPosition()))
                                .team(playerTeam)
                                .goals(playerDto.getGoals() != null ? playerDto.getGoals() : 0)
                                .build();
                        return playerRepository.save(newPlayer);
                    });

            log.debug("Top player registered: {} from {}, Goals: {} in tournament year {}",
                    player.getName(), playerTeam.getName(), playerDto.getGoals(), tournament.getYear());

            // FIX: Map Top Scorer to Tournament via Award entity
            // This ensures when frontend calls tournament detail by ID, it gets the top scorers
            try {
                Award topScorerAward = Award.builder()
                        .awardType(Award.AwardType.GOLDEN_BOOT)
                        .description("Top Scorer - " + playerDto.getGoals() + " goals")
                        .player(player)
                        .tournament(tournament)
                        .value(playerDto.getGoals() != null ? playerDto.getGoals() : 0)
                        .build();

                awardRepository.save(topScorerAward);
                log.info("Top scorer award saved for {} with {} goals in tournament {}",
                        player.getName(), playerDto.getGoals(), tournament.getYear());

            } catch (Exception e) {
                log.warn("Could not save award record for player {}: {}", playerDto.getName(), e.getMessage());
                // Don't rethrow - continue with next player
            }

        } catch (Exception e) {
            log.error("Error processing top player {} from team {}", playerDto.getName(), playerDto.getTeam(), e);
            // Don't throw - continue with other players
        }
    }

    /**
     * Helper method to convert position string to Position enum.
     */
    private Position mapPositionFromString(String positionStr) {
        if (positionStr == null) {
            return Position.FWD; // Default to Forward
        }

        return switch (positionStr.toUpperCase()) {
            case "GOALKEEPER" -> Position.GK;
            case "DEFENDER" -> Position.DEF;
            case "MIDFIELDER" -> Position.MID;
            case "FORWARD" -> Position.FWD;
            default -> Position.FWD;
        };
    }
}

