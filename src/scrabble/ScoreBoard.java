package scrabble;

import java.io.File;
import java.util.Objects;

/**
 * @author Bivek Sharma Panthi
 * */
public class ScoreBoard {
    public static void main(String[] args) {
        String s = "";
        if(args.length > 0) {
            s = args[0];
        }
        File file = new File("scrabble/"+s);
        for (File f : Objects.requireNonNull(file.listFiles())) {
            System.out.println(f);
        }
    }

}
