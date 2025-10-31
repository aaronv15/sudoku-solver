package sudoku;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {
   // VERSION
   static final String VERSION = "0.0.3";

   private static String getSudokuStr(String args[]) {
      String allZeroes = ".".repeat(81);
      if (args.length == 0) return allZeroes;

      String split[] = args[0].split("=");

      if (split[0].equals("--sudoku-str"))
         return split[1];
      else if (split[0].equals("--sudoku-num"))
         try {
            int strNum = Integer.parseInt(split[1]);
            return Files.readAllLines(Path.of("sudoku_strings.txt"))
                .get(strNum)
                .split(":")[1];
         } catch (IOException e) {
            e.printStackTrace();
         }

      return allZeroes;
   }

   public static void main(String[] args) {
      Board b = new Board();

      Board.fromSudokuString(b, getSudokuStr(args));
      // System.out.println(b.toSudokuString(".", "", false));
      // System.out.print(b);

      Result result = b.solve();

      System.out.print(b);
      System.out.println(result);
      // if (!result.succeeded) System.out.println(b.toSudokuString(".", " ", false));
   }
}
