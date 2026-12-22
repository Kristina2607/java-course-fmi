package bg.sofia.uni.fmi.mjt.boardgames.io;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.List;

import org.junit.jupiter.api.Test;

import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;

public class BoardGameLoaderTest {
    private static final String HEADER =
        "ID;Name;Year Published;Min Players;Max Players;Play Time;"
        + "Min Age;Users Rated;Rating Average;BGG Rank;"
        + "Complexity Average;Owned Users;Mechanics;Domains";

    private static final String GAME_LINE =
        "174430;Gloomhaven;2017;1;4;120;14;42055;"
        + "8,79;1;3,86;68323;Dice Rolling;Strategy Games";

    private static final String GAME_LINE_2 = 
        "161936;Pandemic Legacy: Season 1;2015;2;4;60;13;41643;"
        + "8,61;2;2,84;65294;Action Points, Cooperative Game,"
        + "Hand Management, Legacy Game, Point to Point Movement, Set Collection, Trading,"
        + "Variable Player Powers;Strategy Games, Thematic Games";

    @Test
    void testLoadWithValidGame() throws IOException {
        Reader reader = new StringReader(HEADER + "\n" + GAME_LINE);

        List<BoardGame> result = BoardGameLoader.load(reader);
        assertEquals(List.of(BoardGame.of(GAME_LINE)), result);
    }

    @Test 
    void testLoadWithNullReader() {
        assertThrows(IllegalArgumentException.class,
            () -> BoardGameLoader.load(null));
    }

    @Test
    void testLoadWithEmptyReader() throws IOException {
        Reader reader = new StringReader("");

        List<BoardGame> result = BoardGameLoader.load(reader);
        assertEquals(List.of(), result);
    }

    @Test
    void testLoadWithHeaderOnly() throws IOException {
        Reader reader = new StringReader(HEADER);

        List<BoardGame> result = BoardGameLoader.load(reader);
        assertEquals(List.of(), result);
    }

    @Test
    void testLoadPreservesOrder() throws IOException {
        Reader reader = new StringReader(HEADER + "\n" + GAME_LINE + "\n" + GAME_LINE_2);

        List<BoardGame> result = BoardGameLoader.load(reader);
        assertEquals(List.of(BoardGame.of(GAME_LINE), 
            BoardGame.of(GAME_LINE_2)), result);
    }

    @Test
    void testLoadSkipsBlankLines() throws IOException {
        Reader reader = new StringReader(HEADER + "\n" + GAME_LINE + "\n\n   \n" + GAME_LINE_2);

        List<BoardGame> result = BoardGameLoader.load(reader);

        assertEquals(List.of(BoardGame.of(GAME_LINE),
            BoardGame.of(GAME_LINE_2)), result);
    }

    @Test
    void testLoadSkipsInvalidLines() throws IOException {
        Reader reader = new StringReader(HEADER + "\n" + GAME_LINE + "\nInvalid line\n" + GAME_LINE_2);

        List<BoardGame> result = BoardGameLoader.load(reader);

        assertEquals(List.of(BoardGame.of(GAME_LINE),
            BoardGame.of(GAME_LINE_2)), result);
    }

    @Test
    void testLoadWithIOException() throws IOException {
        Reader reader = mock(Reader.class);

        when(reader.read(any(char[].class), anyInt(), anyInt()))
            .thenThrow(new IOException("Reading failed"));

        assertThrows(IOException.class,
            () -> BoardGameLoader.load(reader));
    }

    @Test
    void testLoadDoesNotCloseReader() throws IOException {
        Reader reader = mock(Reader.class);
        when(reader.read(any(char[].class), anyInt(), anyInt()))
            .thenReturn(-1);

        BoardGameLoader.load(reader);

        verify(reader, never()).close();
    }
}
