package sudoku;

public class Main {
   // VERSION
   static final String VERSION = "0.0.1";

   public static void main(String[] args) {
      Board b = new Board();

      if (args.length > 0)
         Board.fromSudokuString(b, args[0]);
      else
         Board.fromSudokuString(b, "U81X");

      int loops = b.solve();

      System.out.print(b);
      System.out.println("Solved in " + loops + " loops");
      System.out.println(b.toSudokuString(" ", false));
   }
}
