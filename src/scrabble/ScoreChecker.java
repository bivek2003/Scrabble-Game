package scrabble;

import java.io.IOException;
import java.util.Scanner;
/**
 * @author Bivek Sharma Panthi
 **/
public class ScoreChecker {
    public static void main(String[] args) {
//        if(args.length!=1){
//            System.err.println("Usage: No dictionary file loaded");
//        }
//        String word = args[0];
        String word = "sowpods.txt";

        try {
            DictionaryManager dictionaryManager = new DictionaryManager("./dictionaries_and_examples/"+word);
            Scanner sc = new Scanner(System.in);
            int size = sc.nextInt();
            sc.nextLine();
            // Parse the original board (which should show the bonus markers)
            Board original = Board.parse(sc, size, true);
            size = sc.nextInt();
            sc.nextLine();
            // Parse the result board (which will show played letters where a move was made)
            Board result = Board.parse(sc, size, false);
            System.out.println("original board:");
            traverseTile(size, original);
            System.out.println("result board:");
            traverseTile(size, result);
            ValidMove validMove = new ValidMove();
            validMove.move(original, result);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void traverseTile(int size, Board result) {
        for (int i=0; i<size;i++){
            for (int j=0; j<size;j++){
                if(result.grid[i][j].hasTile()){
                    System.out.print(result.grid[i][j].getTile()+" ");
                }
                else{
                    System.out.print(result.grid[i][j].getPremium()+" ");
                }
            }
            System.out.println();
        }
    }
}
