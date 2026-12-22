package bg.sofia.uni.fmi.mjt.boardgames.analyzer;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

public class BoardGameAnalyzerImpl implements BoardGameAnalyzer {
    
    private final List<BoardGame> games;
    private record ScoredGame(BoardGame game, double similarity) {
    }

    public BoardGameAnalyzerImpl(List<BoardGame> games) {
        this.games = List.copyOf(games);
    }

    @Override
    public List<BoardGame> allGames() {
        return this.games;
    }

    @Override
    public Set<String> allMechanics() {
        return games.stream()
            .flatMap(game -> game.mechanics().stream())
            .collect(Collectors.toUnmodifiableSet());
    }

    private Set<String> allDomains() {
        return games.stream()
            .flatMap(g -> g.domains().stream())
            .collect(Collectors.toSet());
    }

    @Override
    public List<BoardGame> findSuitableGames(int playerCount, int maxPlayTime, int youngestPlayerAge) {
        if (playerCount <= 0 || maxPlayTime <= 0 || youngestPlayerAge < 0) {
            throw new IllegalArgumentException("Invalid argument");
        }

        return games.stream()
            .filter(g -> g.minPlayers() <= playerCount
                    && g.maxPlayers() >= playerCount)
            .filter(g -> g.playTime() <= maxPlayTime)
            .filter(g -> g.minAge() <= youngestPlayerAge)
            .sorted(Comparator.comparingInt(BoardGame::bggRank)
                .thenComparingInt(BoardGame::id))
            .toList();
    }

    @Override
    public List<BoardGame> topNMostOwnedGames(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("N cannot be negative");
        }

        return games.stream()
            .sorted(Comparator.comparingInt(BoardGame::ownedUsers)
            .reversed()
                .thenComparingInt(BoardGame::bggRank)
                .thenComparingInt(BoardGame::id))
            .limit(n)
            .toList();
    }

    @Override
    public Map<String, Double> averageRatingByDomain() {
        return allDomains().stream()
            .collect(Collectors.toMap(domain -> domain,
                domain -> avgRatingForDomain(domain)));
    }

    private double avgRatingForDomain(String domain) {
        return games.stream()
            .filter(g -> g.domains().contains(domain))
            .mapToDouble(BoardGame::ratingAverage)
            .average()
            .orElse(0.0);
    }

    @Override
    public Map<Integer, BoardGame> highestRatedGameByYear() {
        Comparator<BoardGame> comparator = Comparator.comparingDouble(BoardGame::ratingAverage)
            .thenComparingInt(BoardGame::usersRated)
            .thenComparing(Comparator.comparingInt(BoardGame::id).reversed());

        return games.stream()
            .collect(Collectors.toMap(BoardGame::yearPublished,
                Function.identity(),
                BinaryOperator.maxBy(comparator)));
    }

    @Override
    public Map<String, Map<String, Long>> mechanicFrequencyByDomain() {
        return allDomains().stream()
            .collect(Collectors.toMap(domain -> domain, 
                domain -> countMechanicsByDomain(domain)));
    }

    private Map<String, Long> countMechanicsByDomain(String domain) {
        return games.stream()
            .filter(g -> g.domains().contains(domain))
            .flatMap(g -> g.mechanics().stream())
            .collect(Collectors.groupingBy(mechanic -> mechanic,
                Collectors.counting()));
    }

    @Override
    public List<BoardGame> findGames(Predicate<BoardGame> filter, 
        Comparator<BoardGame> comparator) {
        if (filter == null || comparator == null) {
            throw new IllegalArgumentException("Invalid argument");
        }

        return games.stream()
            .filter(filter)
            .sorted(comparator)
            .toList();
    }

    @Override
    public List<BoardGame> recommendSimilarGames(int gameId, int n) {
        if (n < 0) {
            throw new IllegalArgumentException("N cannot be negative");
        }

        BoardGame searchedGame = games.stream()
            .filter(g -> g.id() == gameId)
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Game with this Id does not exist"));

        return games.stream()
            .filter(g -> g.id() != gameId)
            .map(g -> new ScoredGame(g, calculateSimilarity(searchedGame, g)))
            .filter(g -> g.similarity() > 0)
            .sorted(Comparator.comparingDouble(ScoredGame::similarity).reversed()
                .thenComparingInt(g -> g.game().bggRank())
                .thenComparingInt(g -> g.game().id()))
            .limit(n)
            .map(ScoredGame::game)
            .toList();
    }

    private static double calculateSimilarity(BoardGame first, BoardGame second) {
        Set<String> firstMechanics = first.mechanics();
        Set<String> secondMechanics = second.mechanics();

        long intersection = firstMechanics.stream()
            .filter(mechanic -> secondMechanics.contains(mechanic))
            .count();

        long union = firstMechanics.size() + secondMechanics.size() - intersection;
        if (union == 0) {
            return 0.0;
        }

        return (double) intersection / union;
    }
}
