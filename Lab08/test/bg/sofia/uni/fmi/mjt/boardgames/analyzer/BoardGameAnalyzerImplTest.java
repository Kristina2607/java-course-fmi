package bg.sofia.uni.fmi.mjt.boardgames.analyzer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardGameAnalyzerImplTest {
    private static final double EQUAL_RATING = 8.11;
    private static final double EXAMPLE_RATING = 8.15;
    private static final int MAX_PLAY_TIME = 70;
    private static final int YOUNGEST_PLAYER = 13;
    private static final int EXAMPLE_YEAR = 2015;
    
    private static final int N = 3;
    private static final int EXCEEDING_N = 6;

    private static final BoardGame GAME_A = new BoardGame(
        173346, "7 Wonders Duel", 2015, 2, 2, 30, 10,
        60302, 8.11, 17, 2.23, 94343,
        Set.of("Card Drafting", "Drafting", "Set Collection",
            "Sudden Death Ending", "Tug of War"),
        Set.of("Strategy Games"));

    private static final BoardGame GAME_B = new BoardGame(
        161936, "Pandemic Legacy: Season 1", 2015, 2, 4, 60, 13,
        41643, 8.61, 2, 2.84, 65294,
        Set.of("Action Points", "Cooperative Game",
            "Trading", "Variable Player Powers"),
        Set.of("Strategy Games", "Thematic Games"));

    private static final BoardGame GAME_C = new BoardGame(
        266192, "Wingspan", 2019, 1, 5, 70, 10,
        43165, 8.11, 20, 2.42, 61775,
        Set.of("Card Drafting", "Dice Rolling", "Drafting",
        "Set Collection", "Solo / Solitaire Game"),
        Set.of("Family Games", "Strategy Games"));

    private static final BoardGame GAME_D = new BoardGame(
        28720, "Brass: Lancashire", 2007, 2, 4, 120, 14,
        19400, 8.17, 19, 3.86, 25429,
        Set.of("Hand Management", "Income", "Loans", "Network and Route Building"),
        Set.of("Strategy Games"));

    private static final BoardGame GAME_E = new BoardGame(
        100, "Test Game E", 2015, 2, 4, 60, 13,
        41643, 8.61, 2, 2.84, 61775,
        GAME_C.mechanics(),
        Set.of("Strategy Games"));

    private static final BoardGame GAME_F = new BoardGame(
        101, "Test Game F", 2015, 2, 4, 60, 13,
        41644, 8.61, 2, 2.84, 61775,
        GAME_C.mechanics(),
        Set.of("Strategy Games"));

    private static final List<BoardGame> GAMES =
        List.of(GAME_B, GAME_D, GAME_A, GAME_C);

    private static final double DELTA = 0.0001;
    
    private BoardGameAnalyzer analyzer;
    private BoardGameAnalyzer emptyAnalyzer;

    @BeforeEach
    void setUp() {
        analyzer = new BoardGameAnalyzerImpl(GAMES);
        emptyAnalyzer = new BoardGameAnalyzerImpl(List.of());
    }

    @Test
    void testConstructorMakesDefensiveCopy() {
        List<BoardGame> mutableGames = new ArrayList<>(GAMES);
        BoardGameAnalyzer anotherAnalyzer = new BoardGameAnalyzerImpl(mutableGames);

        mutableGames.clear();

        assertEquals(GAMES, anotherAnalyzer.allGames());
    }

    @Test
    void testAllGames() {
        assertEquals(GAMES, analyzer.allGames());
    }

    @Test
    void testAllGamesReturnsUnmodifiableList() {
        assertThrows(UnsupportedOperationException.class,
            () -> analyzer.allGames().clear());
    }

    @Test
    void testAllMechanics() {
        Set<String> expected = Set.of("Card Drafting",
            "Drafting",
            "Set Collection",
            "Sudden Death Ending",
            "Tug of War",
            "Action Points",
            "Cooperative Game",
            "Trading",
            "Variable Player Powers",
            "Dice Rolling",
            "Solo / Solitaire Game",
            "Hand Management",
            "Income",
            "Loans",
            "Network and Route Building");

        assertEquals(expected, analyzer.allMechanics());
    }

    @Test
    void testAllMechanicsReturnsUnmodifiableSet() {
        assertThrows(UnsupportedOperationException.class,
            () -> analyzer.allMechanics().add("New Mechanic"));
    }

    @Test
    void testAllMechanicsWithEmptyGames() {
        assertTrue(emptyAnalyzer.allMechanics().isEmpty());
    }

    @Test
    void testFindSuitableGames() {
        List<BoardGame> expected = List.of(GAME_B, GAME_A, GAME_C);

        assertEquals(expected, analyzer.findSuitableGames(2, MAX_PLAY_TIME, YOUNGEST_PLAYER));
    }

    @Test
    void testFindSuitableGamesWithInvalidPlayerCount() {
        assertThrows(IllegalArgumentException.class,
            () -> analyzer.findSuitableGames(0, MAX_PLAY_TIME, YOUNGEST_PLAYER));
    }

    @Test
    void testFindSuitableGamesWithInvalidPlayTime() {
        assertThrows(IllegalArgumentException.class,
            () -> analyzer.findSuitableGames(2, 0, YOUNGEST_PLAYER));
    }

    @Test
    void testFindSuitableGamesWithInvalidAge() {
        assertThrows(IllegalArgumentException.class,
            () -> analyzer.findSuitableGames(2, MAX_PLAY_TIME, -1));
    }

    @Test
    void testFindSuitableGamesWithNoMatches() {
        List<BoardGame> expected = List.of();

        assertEquals(expected, analyzer.findSuitableGames(6, 120, 18));
    }

    @Test
    void testFindSuitableGamesWithEqualRank() {
        BoardGameAnalyzer anotherAnalyzer = new BoardGameAnalyzerImpl(
            List.of(GAME_B, GAME_F, GAME_E));

        List<BoardGame> expected = List.of(GAME_E, GAME_F, GAME_B);

        assertEquals(expected, anotherAnalyzer.findSuitableGames(2, MAX_PLAY_TIME, YOUNGEST_PLAYER));
    }

    @Test 
    void testTopNMostOwnedGames() {
        List<BoardGame> expected = List.of(GAME_A, GAME_B, GAME_C);

        assertEquals(expected, analyzer.topNMostOwnedGames(N));
    }

    @Test 
    void testTopNMostOwnedGamesWithNegativeN() {
        assertThrows(IllegalArgumentException.class,
            () -> analyzer.topNMostOwnedGames(-1));
    }

    @Test 
    void testTopNMostOwnedGamesWithZeroN() {
        assertEquals(List.of(), analyzer.topNMostOwnedGames(0));
    }

    @Test
    void testTopNMostOwnedGamesWithExceedingN() {
        List<BoardGame> expected = List.of(GAME_A, GAME_B, GAME_C, GAME_D);

        assertEquals(expected, analyzer.topNMostOwnedGames(EXCEEDING_N));
    }

    @Test
    void testTopNMostOwnedGamesWithEqualOwnedUsers() {
        BoardGameAnalyzer anotherAnalyzer = new BoardGameAnalyzerImpl(
            List.of(GAME_C, GAME_F, GAME_E));

        List<BoardGame> expected = List.of(GAME_E, GAME_F, GAME_C);

        assertEquals(expected, anotherAnalyzer.topNMostOwnedGames(N));
    }

    @Test
    void testAverageRatingByDomain() {
        Map<String, Double> result = analyzer.averageRatingByDomain();

        assertEquals(3, result.size());
        assertEquals(8.25, result.get("Strategy Games"), DELTA);
        assertEquals(8.61, result.get("Thematic Games"), DELTA);
        assertEquals(8.11, result.get("Family Games"), DELTA);
    }

    @Test
    void testAverageRatingByDomainWithEmptyGames() {
        assertTrue(emptyAnalyzer.averageRatingByDomain().isEmpty());
    }

    @Test
    void testHighestRatedGameByYear() {
        Map<Integer, BoardGame> expected = Map.of(
            EXAMPLE_YEAR, GAME_B, 2019, GAME_C, 2007, GAME_D);

        assertEquals(expected, analyzer.highestRatedGameByYear());
    }

    @Test
    void testHighestRatedGameByYearWithEqualRating() {
        BoardGameAnalyzer anotherAnalyzer = new BoardGameAnalyzerImpl(List.of(GAME_E, GAME_F));

        assertEquals(Map.of(EXAMPLE_YEAR, GAME_F), anotherAnalyzer.highestRatedGameByYear());
    }

    @Test
    void testHighestRatedGameByYearWithEqualRatingAndUsersRated() {
        BoardGameAnalyzer anotherAnalyzer = new BoardGameAnalyzerImpl(List.of(GAME_B, GAME_E));

        assertEquals(Map.of(EXAMPLE_YEAR, GAME_E), anotherAnalyzer.highestRatedGameByYear());
    }

    @Test
    void testHighestRatedGameByYearWithEmptyGames() {
        assertTrue(emptyAnalyzer.highestRatedGameByYear().isEmpty());
    }

    @Test
    void testMechanicFrequencyByDomain() {
        Map<String, Long> strategyExpected = Map.ofEntries(Map.entry("Card Drafting", 2L),
            Map.entry("Drafting", 2L),
            Map.entry("Set Collection", 2L),
            Map.entry("Sudden Death Ending", 1L),
            Map.entry("Tug of War", 1L),
            Map.entry("Action Points", 1L),
            Map.entry("Cooperative Game", 1L),
            Map.entry("Trading", 1L),
            Map.entry("Variable Player Powers", 1L),
            Map.entry("Dice Rolling", 1L),
            Map.entry("Solo / Solitaire Game", 1L),
            Map.entry("Hand Management", 1L),
            Map.entry("Income", 1L),
            Map.entry("Loans", 1L),
            Map.entry("Network and Route Building", 1L));

        Map<String, Long> thematicExpected = Map.of(
            "Action Points", 1L, "Cooperative Game", 1L,
            "Trading", 1L, "Variable Player Powers", 1L);

        Map<String, Long> familyExpected = Map.of("Card Drafting", 1L, 
            "Dice Rolling", 1L, "Drafting", 1L,
            "Set Collection", 1L, "Solo / Solitaire Game", 1L);

        Map<String, Map<String, Long>> expected = Map.of("Strategy Games", strategyExpected, 
            "Thematic Games", thematicExpected, "Family Games", familyExpected);

        assertEquals(expected, analyzer.mechanicFrequencyByDomain());
    }

    @Test
    void testMechanicFrequencyByDomainWithEmptyGames() {
        assertTrue(emptyAnalyzer.mechanicFrequencyByDomain().isEmpty());
    }

    @Test
    void testFindGames() {
        assertEquals(List.of(GAME_B, GAME_D), analyzer.findGames(
            g -> g.ratingAverage() >= EXAMPLE_RATING,
            Comparator.comparingInt(BoardGame::bggRank)));
    }

    @Test
    void testFindGamesPreservesOrderOnTie() {
        assertEquals(List.of(GAME_A, GAME_C), analyzer.findGames(
            g -> g.ratingAverage() == EQUAL_RATING,
            Comparator.comparingDouble(BoardGame::ratingAverage)));
    }

    @Test
    void testFindGamesWithPredicateAlwaysFalse() {
        assertEquals(List.of(), analyzer.findGames(
            g -> false,
            Comparator.comparingInt(BoardGame::playTime)));
    }

    @Test
    void testFindGamesWithPredicateAlwaysTrue() {
        assertEquals(List.of(GAME_D, GAME_B, GAME_C, GAME_A), analyzer.findGames(
            g -> g.ratingAverage() >= EQUAL_RATING,
            Comparator.comparingInt(BoardGame::usersRated)));
    }

    @Test
    void testFindGamesWithNullPredicate() {
        assertThrows(IllegalArgumentException.class,
            () -> analyzer.findGames(null, 
            Comparator.comparingInt(BoardGame::id)));
    }

    @Test
    void testFindGamesWithNullComparator() {
        assertThrows(IllegalArgumentException.class,
            () -> analyzer.findGames(g -> true, null));
    }

    @Test
    void testRecommendSimilarGames() {
        BoardGameAnalyzer anotherAnalyzer = new BoardGameAnalyzerImpl(
            List.of(GAME_A, GAME_F, GAME_C, GAME_E));

        List<BoardGame> expected = List.of(GAME_E, GAME_F, GAME_A);

        assertEquals(expected,
            anotherAnalyzer.recommendSimilarGames(GAME_C.id(), N));
    }

    @Test
    void testRecommendSimilarGamesReverse() {
        assertEquals(List.of(GAME_A),
            analyzer.recommendSimilarGames(GAME_C.id(), N));
    }

    @Test
    void testRecommendSimilarGamesWithNoSuitable() {
        assertEquals(List.of(),
            analyzer.recommendSimilarGames(GAME_D.id(), N));
    }

    @Test
    void testRecommendSimilarGamesWithEqualSimilarity() {
        BoardGameAnalyzer anotherAnalyzer = new BoardGameAnalyzerImpl(
            List.of(GAME_C, GAME_F, GAME_A, GAME_E));

        assertEquals(List.of(GAME_E, GAME_F, GAME_C),
            anotherAnalyzer.recommendSimilarGames(GAME_A.id(), N));
    }

    @Test
    void testRecommendSimilarGamesWithUnknownId() {
        assertThrows(IllegalArgumentException.class,
            () -> analyzer.recommendSimilarGames(-1, 2));
    }

    @Test
    void testRecommendSimilarGamesWithZeroN() {
        assertEquals(List.of(),
            analyzer.recommendSimilarGames(GAME_A.id(), 0));
    }

    @Test
    void testRecommendSimilarGamesWithNegativeN() {
        assertThrows(IllegalArgumentException.class,
            () -> analyzer.recommendSimilarGames(GAME_A.id(), -1));
    }
}
