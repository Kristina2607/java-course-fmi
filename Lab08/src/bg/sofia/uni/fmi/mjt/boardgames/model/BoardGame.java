package bg.sofia.uni.fmi.mjt.boardgames.model;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public record BoardGame(
    int id,
    String name,
    int yearPublished,
    int minPlayers,
    int maxPlayers,
    int playTime,
    int minAge,
    int usersRated,
    double ratingAverage,
    int bggRank,
    double complexityAverage,
    int ownedUsers,
    Set<String> mechanics,
    Set<String> domains
) {
    private static final int FIELD_COUNT = 14;
    private static final double MAX_RATING = 10.0;
    private static final double MAX_COMPLEXITY = 5.0;

    private static final int ID_INDEX = 0;
    private static final int NAME_INDEX = 1;
    private static final int YEAR_PUBLISHED_INDEX = 2;
    private static final int MIN_PLAYERS_INDEX = 3;
    private static final int MAX_PLAYERS_INDEX = 4;
    private static final int PLAY_TIME_INDEX = 5;
    private static final int MIN_AGE_INDEX = 6;
    private static final int USERS_RATED_INDEX = 7;
    private static final int RATING_AVERAGE_INDEX = 8;
    private static final int BGG_RANK_INDEX = 9;
    private static final int COMPLEXITY_AVERAGE_INDEX = 10;
    private static final int OWNED_USERS_INDEX = 11;
    private static final int MECHANICS_INDEX = 12;
    private static final int DOMAINS_INDEX = 13;

    public BoardGame {
        if (name.isBlank()) {
            throw new IllegalArgumentException("Invalid name");
        }

        if (id <= 0 || bggRank <= 0 || minPlayers < 0 || maxPlayers < 0 
                || playTime < 0 || minAge < 0 || usersRated < 0 || ownedUsers < 0) {
            throw new IllegalArgumentException("Invalid value in numeric field");
        }

        if (!(ratingAverage >= 0 && ratingAverage <= MAX_RATING) 
                || !(complexityAverage >= 0 && complexityAverage <= MAX_COMPLEXITY)) {
            throw new IllegalArgumentException("Invalid rating or complexity");
        }
    }

    public static BoardGame of(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("Invalid line");
        }

        String[] tokens = Arrays.stream(line.split(";", -1))
            .map(String::trim)
            .toArray(String[]::new);

        validateNumberOfFields(tokens);

        int id = Integer.parseInt(tokens[ID_INDEX]);
        String name = tokens[NAME_INDEX];
        int yearPublished = Integer.parseInt(tokens[YEAR_PUBLISHED_INDEX]);
        int minPlayers = Integer.parseInt(tokens[MIN_PLAYERS_INDEX]);
        int maxPlayers = Integer.parseInt(tokens[MAX_PLAYERS_INDEX]);
        int playTime = Integer.parseInt(tokens[PLAY_TIME_INDEX]);
        int minAge = Integer.parseInt(tokens[MIN_AGE_INDEX]);
        int usersRated = Integer.parseInt(tokens[USERS_RATED_INDEX]);
        double ratingAverage = parseDouble(tokens[RATING_AVERAGE_INDEX]);
        int bggRank = Integer.parseInt(tokens[BGG_RANK_INDEX]);
        double complexityAverage = parseDouble(tokens[COMPLEXITY_AVERAGE_INDEX]);
        int ownedUsers = Integer.parseInt(tokens[OWNED_USERS_INDEX]);
        Set<String> mechanics = parseSet(tokens[MECHANICS_INDEX]);
        Set<String> domains = parseSet(tokens[DOMAINS_INDEX]);

        return new BoardGame(id, name, yearPublished, minPlayers, maxPlayers, 
            playTime, minAge, usersRated, ratingAverage, bggRank, 
            complexityAverage, ownedUsers, mechanics, domains);
    }

    private static Set<String> parseSet(String value) {
        return Arrays.stream(value.split(","))
            .map(String::trim)
            .filter(element -> !element.isEmpty())
            .collect(Collectors.toSet());
    }

    private static double parseDouble(String value) {
        return Double.parseDouble(value.replace(',', '.'));
    }

    private static void validateNumberOfFields(String[] tokens) {
        if (tokens.length != FIELD_COUNT) {
            throw new IllegalArgumentException("Invalid number of fields");
        }
    }
}
