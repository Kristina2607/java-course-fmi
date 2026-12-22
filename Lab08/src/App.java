import java.io.FileReader;
import java.io.Reader;
import java.io.StringReader;
import java.util.List;

import bg.sofia.uni.fmi.mjt.boardgames.analyzer.BoardGameAnalyzer;
import bg.sofia.uni.fmi.mjt.boardgames.analyzer.BoardGameAnalyzerImpl;
import bg.sofia.uni.fmi.mjt.boardgames.io.BoardGameLoader;
import bg.sofia.uni.fmi.mjt.boardgames.model.BoardGame;

public class App {
    public static void main(String[] args) throws Exception {
        try (Reader reader = new FileReader("data/boardgames.csv")) {
            List<BoardGame> games = BoardGameLoader.load(reader);

            BoardGameAnalyzer analyzer = new BoardGameAnalyzerImpl(games);

            System.out.println(analyzer.allMechanics());
        }    
           
        Reader reader = new StringReader("some test data");

        List<BoardGame> games = BoardGameLoader.load(reader);
    }
}
