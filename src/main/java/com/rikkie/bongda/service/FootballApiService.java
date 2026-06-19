package com.rikkie.bongda.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rikkie.bongda.dto.FixtureDto;
import com.rikkie.bongda.dto.FixtureResponseDto;
import com.rikkie.bongda.entity.Match;
import com.rikkie.bongda.entity.Team;
import com.rikkie.bongda.entity.Tournament;
import com.rikkie.bongda.repository.MatchRepository;
import com.rikkie.bongda.repository.TeamRepository;
import com.rikkie.bongda.repository.TournamentRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import com.rikkie.bongda.exception.ExternalApiException;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.springframework.dao.DataAccessException;

@Service
@Slf4j
public class FootballApiService {

    private final RestTemplate restTemplate;
    private final String apiKey;
    private final MatchRepository matchRepository;
    private final TeamRepository teamRepository;
    private final TournamentRepository tournamentRepository;
    private final ObjectMapper objectMapper;

    public FootballApiService(
            RestTemplate restTemplate,
            @Value("${api.football.key:}") String apiKey,
            MatchRepository matchRepository,
            TeamRepository teamRepository,
            TournamentRepository tournamentRepository,
            ObjectMapper objectMapper
    ) {
        this.restTemplate = restTemplate;
        this.apiKey = apiKey;
        this.matchRepository = matchRepository;
        this.teamRepository = teamRepository;
        this.tournamentRepository = tournamentRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Fetches upcoming matches from external API, parses JSON response,
     * and persists the data with find-or-create logic for teams and tournaments.
     * Each fixture is checked for duplicates before saving.
     */
    @Transactional
    public void fetchUpcomingMatches() {
        if (!StringUtils.hasText(apiKey)) {
            log.warn("api.football.key is not configured. Skipping fetchUpcomingMatches(). Add api.football.key in application.properties or set environment variable.");
            return;
        }

        String url = "https://v3.football.api-sports.io/fixtures?league=AFF_CUP_ID";

        HttpHeaders headers = new HttpHeaders();
        headers.set("x-apisports-key", apiKey);

        HttpEntity<String> entity = new HttpEntity<>(headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
            if (response.getStatusCode().is2xxSuccessful()) {
                String body = response.getBody();
                if (body != null) {
                    log.info("Successfully fetched response from API. Parsing fixtures...");
                    FixtureResponseDto fixtureResponse = objectMapper.readValue(body, FixtureResponseDto.class);

                    if (fixtureResponse.getResponse() != null && !fixtureResponse.getResponse().isEmpty()) {
                        log.info("Found {} fixtures to process", fixtureResponse.getResponse().size());
                        processFixtures(fixtureResponse.getResponse());
                    } else {
                        log.warn("No fixtures found in API response");
                    }
                } else {
                    log.warn("API response body is null");
                }
            } else {
                log.warn("Failed to fetch upcoming matches. Status: {}", response.getStatusCode());
            }
        } catch (HttpClientErrorException httpEx) {
            String respBody = httpEx.getResponseBodyAsString();
            log.error("HTTP error while fetching upcoming matches. status={}, body={}", httpEx.getStatusCode(), respBody);
            // Propagate as custom exception so controller can return proper HTTP code
            throw new ExternalApiException(httpEx.getStatusCode(), respBody);
        } catch (RestClientException rcEx) {
            log.error("Rest client error while fetching upcoming matches", rcEx);
            throw rcEx;
        } catch (Exception ex) {
            log.error("Error while fetching upcoming matches", ex);
            throw new RuntimeException(ex);
        }
    }

    /**
     * Processes a list of fixture DTOs: finds or creates teams/tournaments,
     * maps DTO to Match entity, and saves to database.
     */
    private void processFixtures(List<FixtureDto> fixtures) {
        for (FixtureDto fixtureDto : fixtures) {
            try {
                processAndSaveFixture(fixtureDto);
            } catch (Exception ex) {
                log.error("Error processing fixture: {}", fixtureDto.getFixture().getId(), ex);
            }
        }
    }

    /**
     * Maps a single FixtureDto to Match entity using find-or-create logic.
     */
    @Transactional
    private void processAndSaveFixture(FixtureDto fixtureDto) {
        // Check if match already exists to avoid duplicates
        Long fixtureId = fixtureDto.getFixture().getId();
        if (matchRepository.findByFixtureId(fixtureId).isPresent()) {
            log.debug("Fixture {} already exists in database, skipping", fixtureId);
            return;
        }

        // Find or create Tournament
        Tournament tournament = findOrCreateTournament(fixtureDto);

        // Find or create Home Team
        Team homeTeam = findOrCreateTeam(fixtureDto.getTeams().getHome());

        // Find or create Away Team
        Team awayTeam = findOrCreateTeam(fixtureDto.getTeams().getAway());

        // Map fixture to Match entity
        Match match = mapFixtureToMatch(fixtureDto, homeTeam, awayTeam, tournament);

        // Save to database (with debug logs around save to catch FK/constraint issues)
        log.info("Saving match: fixtureId={}, home={}, away={}, date={}", fixtureId,
                homeTeam != null ? homeTeam.getName() : "<null>",
                awayTeam != null ? awayTeam.getName() : "<null>",
                match.getMatchDate());

        try {
            Match savedMatch = matchRepository.save(match);
            log.info("Match saved successfully: id={}, fixtureId={}", savedMatch.getId(), savedMatch.getFixtureId());
        } catch (DataAccessException dae) {
            log.error("Database error while saving match fixtureId={}. Likely constraint violation.", fixtureId, dae);
            // rethrow to let controller return error and to rollback transaction
            throw dae;
        }
    }

    /**
     * Finds or creates a Tournament based on API data.
     */
    private Tournament findOrCreateTournament(FixtureDto fixtureDto) {
        Long apiLeagueId = fixtureDto.getLeague().getId();

        // Try to find existing tournament by API ID
        return tournamentRepository.findByApiId(apiLeagueId)
                .orElseGet(() -> {
                    Tournament newTournament = Tournament.builder()
                            .apiId(apiLeagueId)
                            .name(fixtureDto.getLeague().getName())
                            .season(fixtureDto.getLeague().getSeason() != null
                                    ? fixtureDto.getLeague().getSeason().toString()
                                    : null)
                            .year(fixtureDto.getLeague().getSeason() != null
                                    ? fixtureDto.getLeague().getSeason()
                                    : 2024)
                            .hostCountry(fixtureDto.getLeague().getCountry())
                            .logoUrl(fixtureDto.getLeague().getLogo())
                            .build();

                    log.info("Creating new tournament: apiId={}, name={}", apiLeagueId, newTournament.getName());
                    Tournament saved = tournamentRepository.save(newTournament);
                    log.info("Created new tournament: {} (API ID: {})", saved.getName(), apiLeagueId);
                    return saved;
                });
    }

    /**
     * Finds or creates a Team based on API data.
     */
    private Team findOrCreateTeam(com.rikkie.bongda.dto.ApiTeamDto apiTeamDto) {
        Long apiTeamId = apiTeamDto.getId();

        // Try to find existing team by API ID
        return teamRepository.findByApiId(apiTeamId)
                .orElseGet(() -> {
                    Team newTeam = Team.builder()
                            .apiId(apiTeamId)
                            .name(apiTeamDto.getName())
                            .logoUrl(apiTeamDto.getLogo())
                            .build();

                    log.info("Creating new team: apiId={}, name={}", apiTeamId, newTeam.getName());
                    try {
                        Team saved = teamRepository.save(newTeam);
                        log.info("Created new team: {} (API ID: {})", saved.getName(), apiTeamId);
                        return saved;
                    } catch (DataAccessException dae) {
                        log.error("Database error while creating team apiId={}", apiTeamId, dae);
                        throw dae;
                    }
                });
    }

    /**
     * Maps FixtureDto to Match entity.
     */
    private Match mapFixtureToMatch(FixtureDto fixtureDto, Team homeTeam, Team awayTeam, Tournament tournament) {
        LocalDateTime matchDateTime = convertTimestampToLocalDateTime(fixtureDto.getFixture().getTimestamp());

        // Determine match status based on API response
        Match.MatchStatus status = mapStatusFromApi(fixtureDto.getFixture().getStatus().getShortStatus());

        // Get scores from goals or fulltime score
        Integer homeScore = fixtureDto.getGoals().getHome() != null ? fixtureDto.getGoals().getHome() : 0;
        Integer awayScore = fixtureDto.getGoals().getAway() != null ? fixtureDto.getGoals().getAway() : 0;

        // Get venue/stadium name
        String stadium = fixtureDto.getFixture().getVenue() != null 
                ? fixtureDto.getFixture().getVenue().getName() 
                : null;

        return Match.builder()
                .fixtureId(fixtureDto.getFixture().getId())
                .homeTeam(homeTeam)
                .awayTeam(awayTeam)
                .tournament(tournament)
                .matchDate(matchDateTime)
                .homeScore(homeScore)
                .awayScore(awayScore)
                .status(status)
                .stadium(stadium)
                .round(fixtureDto.getLeague().getRound())
                .build();
    }

    /**
     * Converts API timestamp (Unix timestamp) to LocalDateTime in system timezone.
     */
    private LocalDateTime convertTimestampToLocalDateTime(Long timestamp) {
        if (timestamp == null) {
            return LocalDateTime.now();
        }
        return LocalDateTime.ofInstant(
                Instant.ofEpochSecond(timestamp),
                ZoneId.systemDefault()
        );
    }

    /**
     * Maps API status string to Match.MatchStatus enum.
     * API returns statuses like: "TBD", "LIVE", "FT", "AET", "PEN", etc.
     */
    private Match.MatchStatus mapStatusFromApi(String apiStatus) {
        if (apiStatus == null) {
            return Match.MatchStatus.UPCOMING;
        }

        return switch (apiStatus) {
            case "LIVE" -> Match.MatchStatus.LIVE;
            case "FT", "AET", "PEN" -> Match.MatchStatus.FINISHED;
            default -> Match.MatchStatus.UPCOMING;
        };
    }
}

