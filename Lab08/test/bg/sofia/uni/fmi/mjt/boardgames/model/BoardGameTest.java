package bg.sofia.uni.fmi.mjt.boardgames.model;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class BoardGameTest {

    private static final String VALID_LINE =
        "174430;Gloomhaven;2017;1;4;120;14;42055;"
        + "8,79;1;3,86;68323;Dice Rolling, Cooperative Game;"
        + "Strategy Games, Thematic Games";

    private static final double DELTA = 0.0001;

    @Test
    void testOfWithValidParameters() {
        BoardGame game = BoardGame.of(VALID_LINE);

        assertEquals(174430, game.id());
        assertEquals("Gloomhaven", game.name());
        assertEquals(2017, game.yearPublished());
        assertEquals(1, game.minPlayers());
        assertEquals(4, game.maxPlayers());
        assertEquals(120, game.playTime());
        assertEquals(14, game.minAge());
        assertEquals(42055, game.usersRated());
        assertEquals(8.79, game.ratingAverage(), DELTA);
        assertEquals(1, game.bggRank());
        assertEquals(3.86, game.complexityAverage(), DELTA);
        assertEquals(68323, game.ownedUsers());

        assertEquals(Set.of("Dice Rolling", "Cooperative Game"),
            game.mechanics());
        assertEquals(Set.of("Strategy Games", "Thematic Games"),
            game.domains());
    }

    @Test
    void testOfWithNullLine() {
        assertThrows(IllegalArgumentException.class,
            () -> BoardGame.of(null));
    }

    @Test
    void testOfWithEmptyLine() {
        assertThrows(IllegalArgumentException.class,
            () -> BoardGame.of(""));
    }

    @Test
    void testOfWithBlankLine() {
        assertThrows(IllegalArgumentException.class,
            () -> BoardGame.of("   "));
    }

    @Test
    void testOfWithInvalidFieldCount() {
        assertThrows(IllegalArgumentException.class,
            () -> BoardGame.of("174430;Gloomhaven;2017;1;4;"));
    }

    @Test
    void testOfWithBlankName() {
        assertThrows(IllegalArgumentException.class,
            () -> BoardGame.of("174430;;2017;1;4;120;14;42055;"
            + "8,79;1;3,86;68323;Dice Rolling, Cooperative Game;"
            + "Strategy Games, Thematic Games"));
    }

    @Test
    void testOfWithNeagtiveNumericValue() {
        assertThrows(IllegalArgumentException.class,
            () -> BoardGame.of("174430;Gloomhaven;2017;-1;4;120;14;42055;"
            + "8,79;1;3,86;68323;Dice Rolling, Cooperative Game;"
            + "Strategy Games, Thematic Games"));
    }

    @Test
    void testOfWithZeroRank() {
        assertThrows(IllegalArgumentException.class,
            () -> BoardGame.of("174430;Gloomhaven;2017;1;4;120;14;42055;"
            + "8,79;0;3,86;68323;Dice Rolling, Cooperative Game;"
            + "Strategy Games, Thematic Games"));
    }

    @Test
    void testOfWithNeagtiveYear() {
        BoardGame game = assertDoesNotThrow(() -> BoardGame.of(
            "174430;Gloomhaven;-2017;1;4;120;14;42055;"
            + "8,79;1;3,86;68323;Dice Rolling, Cooperative Game;"
            + "Strategy Games, Thematic Games"));

        assertEquals(-2017, game.yearPublished());
    }

    @Test
    void testWithInvalidComplexity() {
        assertThrows(IllegalArgumentException.class,
            () -> BoardGame.of("174430;Gloomhaven;2017;1;4;120;14;42055;"
            + "8,79;1;5,86;68323;Dice Rolling, Cooperative Game;"
            + "Strategy Games, Thematic Games"));
    }

    @Test
    void testWithInvalidRating() {
        assertThrows(IllegalArgumentException.class,
            () -> BoardGame.of("174430;Gloomhaven;2017;1;4;120;14;42055;"
            + "11,79;1;3,86;68323;Dice Rolling, Cooperative Game;"
            + "Strategy Games, Thematic Games"));
    }

    @Test
    void testOfWithEmptyMechanicsAndDomains() {
        BoardGame game = BoardGame.of(
            "174430;Gloomhaven;2017;1;4;120;14;42055;"
            + "8,79;1;3,86;68323;;");

        assertEquals(Set.of(), game.mechanics());
        assertEquals(Set.of(), game.domains());
    }

    @Test
    void testOfWithDuplicateMechanics() {
        BoardGame game = BoardGame.of("174430;Gloomhaven;2017;1;4;120;14;42055;"
            + "8,79;1;3,86;68323;Dice Rolling, Cooperative Game, Dice Rolling;"
            + "Strategy Games, Thematic Games");

        assertEquals(Set.of("Dice Rolling", "Cooperative Game"),
            game.mechanics());
    }

    @Test
    void testOfWitWhiteSpaces() {
        BoardGame game = BoardGame.of("174430;   Gloomhaven;2017;1;4;120;14;42055;"
            + "8,79;1;3,86;68323; Dice Rolling,    Cooperative Game  ;"
            + "Strategy Games, Thematic Games");

        assertEquals("Gloomhaven", game.name());
        assertEquals(Set.of("Dice Rolling", "Cooperative Game"),
            game.mechanics());
    }
}

