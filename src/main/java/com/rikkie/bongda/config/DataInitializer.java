package com.rikkie.bongda.config;

import com.rikkie.bongda.entity.*;
import com.rikkie.bongda.repository.*;
import com.rikkie.bongda.service.StandingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@ConditionalOnProperty(name = "app.data.seed", havingValue = "true", matchIfMissing = false)
public class DataInitializer implements CommandLineRunner {

    @Autowired private UserRepository userRepository;
    @Autowired private TournamentRepository tournamentRepository;
    @Autowired private TeamRepository teamRepository;
    @Autowired private PlayerRepository playerRepository;
    @Autowired private MatchRepository matchRepository;
    @Autowired private NewsRepository newsRepository;
    @Autowired private CommentRepository commentRepository;
    @Autowired private StandingService standingService;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // 1. Initialize Users
        if (userRepository.count() == 0) {
            User admin = User.builder()
                    .username("admin")
                    .email("admin@bongda.com")
                    .password(passwordEncoder.encode("admin123"))
                    .fullName("Quản trị viên")
                    .role(Role.ADMIN)
                    .avatarUrl("https://api.dicebear.com/7.x/adventurer/svg?seed=admin")
                    .build();

            User user1 = User.builder()
                    .username("user")
                    .email("user@bongda.com")
                    .password(passwordEncoder.encode("user123"))
                    .fullName("Nguyễn Văn A")
                    .role(Role.USER)
                    .avatarUrl("https://api.dicebear.com/7.x/adventurer/svg?seed=user")
                    .build();

            User user2 = User.builder()
                    .username("user2")
                    .email("user2@bongda.com")
                    .password(passwordEncoder.encode("user123"))
                    .fullName("Trần Thị B")
                    .role(Role.USER)
                    .avatarUrl("https://api.dicebear.com/7.x/adventurer/svg?seed=user2")
                    .build();

            userRepository.saveAll(List.of(admin, user1, user2));
        }

        // 2. Initialize Tournaments
        if (tournamentRepository.count() == 0) {
            Tournament vleague = Tournament.builder()
                    .name("V.League 1")
                    .year(2024)
                    .season("2024/2025")
                    .logoUrl("https://upload.wikimedia.org/wikipedia/vi/8/87/V.League_1_logo_%282023%29.png")
                    .description("Giải bóng đá vô địch quốc gia Việt Nam")
                    .build();

            Tournament epl = Tournament.builder()
                    .name("English Premier League")
                    .year(2024)
                    .season("2024/2025")
                    .logoUrl("https://upload.wikimedia.org/wikipedia/en/f/f2/Premier_League_Logo.svg")
                    .description("Giải bóng đá Ngoại Hạng Anh sôi động nhất hành tinh")
                    .build();

            vleague = tournamentRepository.save(vleague);
            epl = tournamentRepository.save(epl);

            // 3. Initialize Teams
            // EPL Teams
            Team mnu = Team.builder()
                    .name("Manchester United")
                    .shortName("MUN")
                    .logoUrl("https://upload.wikimedia.org/wikipedia/en/7/7a/Manchester_United_FC_crest.svg")
                    .stadium("Old Trafford")
                    .foundedYear(1878)
                    .city("Manchester")
                    .tournament(epl)
                    .build();

            Team mci = Team.builder()
                    .name("Manchester City")
                    .shortName("MCI")
                    .logoUrl("https://upload.wikimedia.org/wikipedia/en/e/eb/Manchester_City_FC_badge.svg")
                    .stadium("Etihad Stadium")
                    .foundedYear(1880)
                    .city("Manchester")
                    .tournament(epl)
                    .build();

            Team ars = Team.builder()
                    .name("Arsenal")
                    .shortName("ARS")
                    .logoUrl("https://upload.wikimedia.org/wikipedia/en/5/53/Arsenal_FC.svg")
                    .stadium("Emirates Stadium")
                    .foundedYear(1886)
                    .city("London")
                    .tournament(epl)
                    .build();

            Team liv = Team.builder()
                    .name("Liverpool")
                    .shortName("LIV")
                    .logoUrl("https://upload.wikimedia.org/wikipedia/en/0/0c/Liverpool_FC.svg")
                    .stadium("Anfield")
                    .foundedYear(1892)
                    .city("Liverpool")
                    .tournament(epl)
                    .build();

            // V-League Teams
            Team hn = Team.builder()
                    .name("Hà Nội FC")
                    .shortName("HAN")
                    .logoUrl("https://upload.wikimedia.org/wikipedia/vi/2/23/Logo_Ha_Noi_FC.svg")
                    .stadium("Hàng Đẫy")
                    .foundedYear(2006)
                    .city("Hà Nội")
                    .tournament(vleague)
                    .build();

            Team hag = Team.builder()
                    .name("Hoàng Anh Gia Lai")
                    .shortName("HAGL")
                    .logoUrl("https://upload.wikimedia.org/wikipedia/vi/f/f6/Hoang_Anh_Gia_Lai_FC_logo.svg")
                    .stadium("Pleiku")
                    .foundedYear(2001)
                    .city("Gia Lai")
                    .tournament(vleague)
                    .build();

            teamRepository.saveAll(List.of(mnu, mci, ars, liv, hn, hag));

            // Reload teams with IDs
            mnu = teamRepository.findById(mnu.getId()).get();
            mci = teamRepository.findById(mci.getId()).get();
            ars = teamRepository.findById(ars.getId()).get();
            liv = teamRepository.findById(liv.getId()).get();
            hn = teamRepository.findById(hn.getId()).get();
            hag = teamRepository.findById(hag.getId()).get();

            // 4. Initialize Players
            Player p1 = Player.builder()
                    .name("Bruno Fernandes")
                    .position(Player.Position.MID)
                    .jerseyNumber(8)
                    .nationality("Portugal")
                    .dateOfBirth(LocalDate.of(1994, 9, 8))
                    .goals(12)
                    .assists(15)
                    .photoUrl("https://api.dicebear.com/7.x/bottts/svg?seed=Bruno")
                    .team(mnu)
                    .build();

            Player p2 = Player.builder()
                    .name("Marcus Rashford")
                    .position(Player.Position.FWD)
                    .jerseyNumber(10)
                    .nationality("England")
                    .dateOfBirth(LocalDate.of(1997, 10, 31))
                    .goals(8)
                    .assists(4)
                    .photoUrl("https://api.dicebear.com/7.x/bottts/svg?seed=Marcus")
                    .team(mnu)
                    .build();

            Player p3 = Player.builder()
                    .name("Erling Haaland")
                    .position(Player.Position.FWD)
                    .jerseyNumber(9)
                    .nationality("Norway")
                    .dateOfBirth(LocalDate.of(2000, 7, 21))
                    .goals(27)
                    .assists(5)
                    .photoUrl("https://api.dicebear.com/7.x/bottts/svg?seed=Erling")
                    .team(mci)
                    .build();

            Player p4 = Player.builder()
                    .name("Kevin De Bruyne")
                    .position(Player.Position.MID)
                    .jerseyNumber(17)
                    .nationality("Belgium")
                    .dateOfBirth(LocalDate.of(1991, 6, 28))
                    .goals(6)
                    .assists(18)
                    .photoUrl("https://api.dicebear.com/7.x/bottts/svg?seed=Kevin")
                    .team(mci)
                    .build();

            Player p5 = Player.builder()
                    .name("Mohamed Salah")
                    .position(Player.Position.FWD)
                    .jerseyNumber(11)
                    .nationality("Egypt")
                    .dateOfBirth(LocalDate.of(1992, 6, 15))
                    .goals(22)
                    .assists(10)
                    .photoUrl("https://api.dicebear.com/7.x/bottts/svg?seed=Salah")
                    .team(liv)
                    .build();

            Player p6 = Player.builder()
                    .name("Bukayo Saka")
                    .position(Player.Position.FWD)
                    .jerseyNumber(7)
                    .nationality("England")
                    .dateOfBirth(LocalDate.of(2001, 9, 5))
                    .goals(15)
                    .assists(12)
                    .photoUrl("https://api.dicebear.com/7.x/bottts/svg?seed=Saka")
                    .team(ars)
                    .build();

            Player p7 = Player.builder()
                    .name("Nguyễn Văn Quyết")
                    .position(Player.Position.FWD)
                    .jerseyNumber(10)
                    .nationality("Vietnam")
                    .dateOfBirth(LocalDate.of(1991, 7, 1))
                    .goals(9)
                    .assists(8)
                    .photoUrl("https://api.dicebear.com/7.x/bottts/svg?seed=Quyet")
                    .team(hn)
                    .build();

            Player p8 = Player.builder()
                    .name("Trần Minh Vương")
                    .position(Player.Position.MID)
                    .jerseyNumber(10)
                    .nationality("Vietnam")
                    .dateOfBirth(LocalDate.of(1995, 3, 28))
                    .goals(5)
                    .assists(4)
                    .photoUrl("https://api.dicebear.com/7.x/bottts/svg?seed=Vuong")
                    .team(hag)
                    .build();

            playerRepository.saveAll(List.of(p1, p2, p3, p4, p5, p6, p7, p8));

            // 5. Initialize Matches
            // Finished match
            Match m1 = Match.builder()
                    .homeTeam(mnu)
                    .awayTeam(mci)
                    .tournament(epl)
                    .matchDate(LocalDateTime.now().minusDays(3))
                    .homeScore(2)
                    .awayScore(1)
                    .status(Match.MatchStatus.FINISHED)
                    .stadium("Old Trafford")
                    .round("Vòng 10")
                    .build();

            Match m2 = Match.builder()
                    .homeTeam(liv)
                    .awayTeam(ars)
                    .tournament(epl)
                    .matchDate(LocalDateTime.now().minusDays(1))
                    .homeScore(2)
                    .awayScore(2)
                    .status(Match.MatchStatus.FINISHED)
                    .stadium("Anfield")
                    .round("Vòng 10")
                    .build();

            // Upcoming match
            Match m3 = Match.builder()
                    .homeTeam(mnu)
                    .awayTeam(liv)
                    .tournament(epl)
                    .matchDate(LocalDateTime.now().plusDays(2))
                    .homeScore(0)
                    .awayScore(0)
                    .status(Match.MatchStatus.UPCOMING)
                    .stadium("Old Trafford")
                    .round("Vòng 11")
                    .build();

            // VLeague Finished
            Match m4 = Match.builder()
                    .homeTeam(hn)
                    .awayTeam(hag)
                    .tournament(vleague)
                    .matchDate(LocalDateTime.now().minusDays(5))
                    .homeScore(3)
                    .awayScore(1)
                    .status(Match.MatchStatus.FINISHED)
                    .stadium("Hàng Đẫy")
                    .round("Vòng 5")
                    .build();

            matchRepository.saveAll(List.of(m1, m2, m3, m4));

            // 6. Recalculate Standings
            standingService.recalculateStandings(epl.getId());
            standingService.recalculateStandings(vleague.getId());
        }

        // 7. Initialize News & Comments
        if (newsRepository.count() == 0) {
            User adminUser = userRepository.findByUsername("admin").get();
            User regularUser = userRepository.findByUsername("user").get();

            News n1 = News.builder()
                    .title("Manchester United chiến thắng nghẹt thở trận Derby Manchester")
                    .content("Trận đấu kịch tính giữa Manchester United và Manchester City tại Old Trafford đã kết thúc với chiến thắng 2-1 nghiêng về Quỷ Đỏ. Bruno Fernandes tỏa sáng với đường kiến tạo quyết định giúp Rashford ghi bàn thắng vàng phút 82.")
                    .thumbnailUrl("https://images.unsplash.com/photo-1508098682722-e99c43a406b2?q=80&w=600&auto=format&fit=crop")
                    .author(adminUser)
                    .category("Premier League")
                    .viewCount(120)
                    .build();

            News n2 = News.builder()
                    .title("V.League trở lại sôi động: Hà Nội FC đánh bại HAGL tại Hàng Đẫy")
                    .content("Hà Nội FC khẳng định sức mạnh với chiến thắng thuyết phục 3-1 trước Hoàng Anh Gia Lai. Văn Quyết tiếp tục chứng minh tầm quan trọng với một cú đúp kiến tạo tuyệt vời.")
                    .thumbnailUrl("https://images.unsplash.com/photo-1540747737956-37872ba689fc?q=80&w=600&auto=format&fit=crop")
                    .author(adminUser)
                    .category("V-League")
                    .viewCount(95)
                    .build();

            n1 = newsRepository.save(n1);
            n2 = newsRepository.save(n2);

            Comment c1 = Comment.builder()
                    .content("Chiến thắng quá tuyệt vời! GGMU!")
                    .user(regularUser)
                    .news(n1)
                    .build();

            Comment c2 = Comment.builder()
                    .content("Amorim thực sự mang lại làn gió mới cho Quỷ Đỏ.")
                    .user(adminUser)
                    .news(n1)
                    .build();

            commentRepository.saveAll(List.of(c1, c2));
        }
    }
}
