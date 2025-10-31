package sudoku;

import java.util.Arrays;
import java.util.HashSet;

public class Board {
   public static final short ONE = 1 << 4;
   public static final short TWO = 1 << 5;
   public static final short THREE = 1 << 6;
   public static final short FOUR = 1 << 7;
   public static final short FIVE = 1 << 8;
   public static final short SIX = 1 << 9;
   public static final short SEVEN = 1 << 10;
   public static final short EIGHT = 1 << 11;
   public static final short NINE = 1 << 12;

   public static final short ANY =
       ONE | TWO | THREE | FOUR | FIVE | SIX | SEVEN | EIGHT | NINE;

   public static final short MASK = 1 | (1 << 1) | (1 << 2) | (1 << 3);

   public static final byte size = 9;

   public short board[];

   public Board() {
      this.board = new short[Board.size * Board.size];
   }

   /* Converts option to value. I.e. 1 -> ONE, 2 -> TWO, ... */
   private static short valueToOption(short value) {
      return switch (value) {
         case 1 -> ONE;
         case 2 -> TWO;
         case 3 -> THREE;
         case 4 -> FOUR;
         case 5 -> FIVE;
         case 6 -> SIX;
         case 7 -> SEVEN;
         case 8 -> EIGHT;
         case 9 -> NINE;
         default -> throw new RuntimeException("Should be unreachable " + value);
      };
   }

   /* Gets value of option. I.e. ONE -> 1, TWO -> 2, ... */
   private static short optionToValue(short option) {
      return switch (option) {
         case ONE -> 1;
         case TWO -> 2;
         case THREE -> 3;
         case FOUR -> 4;
         case FIVE -> 5;
         case SIX -> 6;
         case SEVEN -> 7;
         case EIGHT -> 8;
         case NINE -> 9;
         default ->
            throw new RuntimeException("Should be unreachable. Received " + option);
      };
   }

   /* Set board[size * row + col] = valueOf(option), and remove option from all cells in
    * row/col/greater cell */
   private void setBoardToOption(int row, int col, short option) {
      this.board[Board.size * row + col] = optionToValue(option);
      removeOptionFromRow(row, option);
      removeOptionFromCol(col, option);
      removeOptionFromCell(row, col, option);
   }

   /* * Takes a row and column of a cell and returns all masks that don't have
    * corresponding values in that row */
   private short notInRow(int row, int col) {
      short options = Board.ANY;
      short cell;

      for (int i = 0; i < Board.size; i++) {
         if (i == col) continue;

         cell = (short) (this.board[Board.size * row + i] & Board.MASK);
         if (cell != 0) options &= ~valueToOption(cell);
      }
      return options;
   }

   /* * Takes a row and column of a cell and returns all masks that don't have
    * corresponding values in that column */
   private short notInCol(int row, int col) {
      short options = Board.ANY;
      short cell;

      for (int i = 0; i < Board.size; i++) {
         if (i == row) continue;

         cell = (short) (this.board[Board.size * i + col] & Board.MASK);
         if (cell != 0) options &= ~valueToOption(cell);
      }

      return options;
   }

   /* * Takes a row and column of a cell and returns all masks that don't have
    * corresponding values in that greater cell */
   private short notInCell(int row, int col) {
      short options = Board.ANY;
      short cell;

      int greaterCellRow = row / 3;
      int greaterCellCol = col / 3;
      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 3; j++) {
            if (greaterCellRow * 3 + i == row && greaterCellCol * 3 + j == col)
               continue;

            cell = (short) (this.board[Board.size * (greaterCellRow * 3 + i)
                                + greaterCellCol * 3 + j]
                & Board.MASK);
            if (cell != 0) options &= ~valueToOption(cell);
         }
      }

      return options;
   }

   /* * Returns the number of cells that are able to have 'needs' in them in this row */
   private int countContainsOptionsInRow(int row, short needs) {
      short cell;
      int countNeeds = 0;
      for (int i = 0; i < Board.size; i++) {
         cell = this.board[Board.size * row + i];
         if ((cell & Board.MASK) != 0) continue;

         if ((cell & needs) != 0) countNeeds += 1;
      }
      return countNeeds;
   }

   /* * Returns the number of cells that are able to have 'needs' in them in this col */
   private int countContainsOptionsInCol(int col, short needs) {
      short cell;
      int countNeeds = 0;
      for (int i = 0; i < Board.size; i++) {
         cell = this.board[Board.size * i + col];
         if ((cell & Board.MASK) != 0) continue;

         if ((cell & needs) != 0) countNeeds += 1;
      }
      return countNeeds;
   }

   /* * Returns the number of cells that are able to have 'needs' in them in this cell
    */
   private int countContainsOptionsInCell(int row, int col, short needs) {
      short cell;
      int countNeeds = 0;

      int greaterCellRow = row / 3;
      int greaterCellCol = col / 3;
      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 3; j++) {
            cell = this.board[Board.size * (greaterCellRow * 3 + i) + greaterCellCol * 3
                + j];
            if ((cell & Board.MASK) != 0) continue;

            if ((cell & needs) != 0) countNeeds += 1;
         }
      }

      return countNeeds;
   }

   /* Remove an option from every cell in this row */
   private void removeOptionFromRow(int row, short option) {
      for (int i = 0; i < Board.size; i++) this.board[Board.size * row + i] &= ~option;
   }

   /* Remove an option from every cell in this col */
   private void removeOptionFromCol(int col, short option) {
      for (int i = 0; i < Board.size; i++) this.board[Board.size * i + col] &= ~option;
   }

   /* Remove an option from every cell in this greater cell */
   private void removeOptionFromCell(int row, int col, short option) {
      int greaterCellRow = row / 3;
      int greaterCellCol = col / 3;
      for (int i = 0; i < 3; i++)
         for (int j = 0; j < 3; j++)
            this.board[Board.size * (greaterCellRow * 3 + i) + greaterCellCol * 3
                + j] &= ~option;
   }

   private boolean solveCellOptionsBlockCol(int row, int col) {
      int greaterCellRow = row / 3;
      int greaterCellCol = col / 3;

      short summedCols[] = {0, 0, 0};
      for (int i = 0; i < 3; i++)
         for (int j = 0; j < 3; j++)
            summedCols[j] |= this.board[Board.size * (greaterCellRow * 3 + i)
                + greaterCellCol * 3 + j];

      // 0    | 1   | 2
      // 1234 | 245 | 457
      // 0 ^ 1 | 0 ^ 2
      // 135   | 12357
      // (0^1) & (0^2)
      // 137
      // 0 & (0^1) & (0^2)
      // 13
      int pointingPairs = (~Board.MASK)
          & summedCols[col % 3] // This is to make sure we get only
                                // results for the col we're interested in
          & (summedCols[col % 3] ^ summedCols[(col + 1) % 3])
          & (summedCols[col % 3] ^ summedCols[(col + 2) % 3]);

      if (pointingPairs != 0) {
         int didAnything = 0;
         for (int i = 0; i < Board.size; i++) {
            // Check that we are not removing things from our cell
            if (i / 3 != greaterCellRow) {
               didAnything |= this.board[Board.size * i + col];
               this.board[Board.size * i + col] &= ~pointingPairs;
            }
         }
         return (didAnything & pointingPairs) > 0;
      } else
         return false;
   }

   private boolean solveCellOptionsBlockRow(int row, int col) {
      int greaterCellRow = row / 3;
      int greaterCellCol = col / 3;

      short summedRows[] = {0, 0, 0};
      for (int i = 0; i < 3; i++)
         for (int j = 0; j < 3; j++)
            summedRows[i] |= this.board[Board.size * (greaterCellRow * 3 + i)
                + greaterCellCol * 3 + j];

      // 0    | 1   | 2
      // 1234 | 245 | 457
      // 0 ^ 1 | 0 ^ 2
      // 135   | 12357
      // (0^1) & (0^2)
      // 137
      // 0 & (0^1) & (0^2)
      // 13
      int pointingPairs = (~Board.MASK)
          & summedRows[row % 3] // This is to make sure we get only
                                // results for the row we're interested in
          & (summedRows[row % 3] ^ summedRows[(row + 1) % 3])
          & (summedRows[row % 3] ^ summedRows[(row + 2) % 3]);

      if (pointingPairs != 0) {
         int didAnything = 0;
         for (int i = 0; i < Board.size; i++) {
            // Check that we are not removing things from our cell
            if (i / 3 != greaterCellCol) {
               didAnything |= this.board[Board.size * row + i];
               this.board[Board.size * row + i] &= ~pointingPairs;
            }
         }
         return (didAnything & pointingPairs) > 0;
      } else
         return false;
   }

   private boolean solveCellOptionsBlock(int row, int col) {
      short cell = this.board[Board.size * row + col];
      if ((cell & Board.MASK) != 0) return false;

      boolean rowResult = solveCellOptionsBlockRow(row, col);
      boolean colResult = solveCellOptionsBlockCol(row, col);
      return rowResult || colResult;
   }

   /* Solve and return true if board[size * row + col] is the only available cell for a
    * specific option in their row/col/greater cell. Else return false */
   private boolean solveOnlyOptions(int row, int col) {
      short option;
      short cell = this.board[Board.size * row + col];

      if ((cell & Board.MASK) != 0) return false;

      if ((cell & Board.ONE) != 0) {
         option = Board.ONE;
         if (countContainsOptionsInRow(row, option) == 1
             || countContainsOptionsInCol(col, option) == 1
             || countContainsOptionsInCell(row, col, option) == 1) {
            setBoardToOption(row, col, option);
            return true;
         }
      }
      if ((cell & Board.TWO) != 0) {
         option = Board.TWO;
         if (countContainsOptionsInRow(row, option) == 1
             || countContainsOptionsInCol(col, option) == 1
             || countContainsOptionsInCell(row, col, option) == 1) {
            setBoardToOption(row, col, option);
            return true;
         }
      }
      if ((cell & Board.THREE) != 0) {
         option = Board.THREE;
         if (countContainsOptionsInRow(row, option) == 1
             || countContainsOptionsInCol(col, option) == 1
             || countContainsOptionsInCell(row, col, option) == 1) {
            setBoardToOption(row, col, option);
            return true;
         }
      }
      if ((cell & Board.FOUR) != 0) {
         option = Board.FOUR;
         if (countContainsOptionsInRow(row, option) == 1
             || countContainsOptionsInCol(col, option) == 1
             || countContainsOptionsInCell(row, col, option) == 1) {
            setBoardToOption(row, col, option);
            return true;
         }
      }
      if ((cell & Board.FIVE) != 0) {
         option = Board.FIVE;
         if (countContainsOptionsInRow(row, option) == 1
             || countContainsOptionsInCol(col, option) == 1
             || countContainsOptionsInCell(row, col, option) == 1) {
            setBoardToOption(row, col, option);
            return true;
         }
      }
      if ((cell & Board.SIX) != 0) {
         option = Board.SIX;
         if (countContainsOptionsInRow(row, option) == 1
             || countContainsOptionsInCol(col, option) == 1
             || countContainsOptionsInCell(row, col, option) == 1) {
            setBoardToOption(row, col, option);
            return true;
         }
      }
      if ((cell & Board.SEVEN) != 0) {
         option = Board.SEVEN;
         if (countContainsOptionsInRow(row, option) == 1
             || countContainsOptionsInCol(col, option) == 1
             || countContainsOptionsInCell(row, col, option) == 1) {
            setBoardToOption(row, col, option);
            return true;
         }
      }
      if ((cell & Board.EIGHT) != 0) {
         option = Board.EIGHT;
         if (countContainsOptionsInRow(row, option) == 1
             || countContainsOptionsInCol(col, option) == 1
             || countContainsOptionsInCell(row, col, option) == 1) {
            setBoardToOption(row, col, option);
            return true;
         }
      }
      if ((cell & Board.NINE) != 0) {
         option = Board.NINE;
         if (countContainsOptionsInRow(row, option) == 1
             || countContainsOptionsInCol(col, option) == 1
             || countContainsOptionsInCell(row, col, option) == 1) {
            setBoardToOption(row, col, option);
            return true;
         }
      }
      return false;
   }

   /* If a board[size * row + col] has only one option, set that cell to that option,
    * remove that option from all other cells in it's row/col/greate cell, and return
    * true. Else return false */
   private boolean resolve(int row, int col) {
      short cell = this.board[Board.size * row + col];

      if ((cell & Board.MASK) != 0) return false;
      if (Integer.bitCount(cell) != 1) return false;

      setBoardToOption(row, col, cell);
      return true;
   }

   /* Initialise all options on the board */
   public void init() {
      for (int i = 0; i < Board.size; i++) {
         for (int j = 0; j < Board.size; j++) {
            if ((this.board[Board.size * i + j] & Board.MASK) != 0) continue;
            this.board[Board.size * i + j] =
                (short) (notInRow(i, j) & notInCol(i, j) & notInCell(i, j));
         }
      }
   }

   public Result solve() {
      init();

      Result result = new Result();
      boolean didSomething = false;
      do {
         didSomething = false;

         result.resolve += 1;
         for (int i = 0; i < Board.size; i++)
            for (int j = 0; j < Board.size; j++)
               didSomething = resolve(i, j) || didSomething;
         if (didSomething) continue;

         result.onlyOptions += 1;
         for (int i = 0; i < Board.size; i++)
            for (int j = 0; j < Board.size; j++)
               didSomething = solveOnlyOptions(i, j) || didSomething;
         if (didSomething) continue;

         result.cellOptsBlock += 1;
         for (int i = 0; i < Board.size; i++)
            for (int j = 0; j < Board.size; j++)
               didSomething = solveCellOptionsBlock(i, j) || didSomething;

      } while (didSomething);

      result.succeeded = isSolved();

      return result;
   }

   public boolean isSolved() {
      for (int i = 0; i < Board.size * Board.size; i++)
         if ((this.board[i] & Board.MASK) == 0) return false;
      return true;
   }

   public boolean check() {
      HashSet<Integer> set = new HashSet<>();
      int cell;

      // Check rows
      for (int i = 0; i < Board.size; i++) {
         for (int j = 0; j < Board.size; j++) {
            cell = this.board[Board.size * i + j] & Board.MASK;
            if (cell == 0 || set.contains(cell)) return false;
            set.add(cell);
         }
         set.clear();
      }

      // Check columns
      for (int i = 0; i < Board.size; i++) {
         for (int j = 0; j < Board.size; j++) {
            cell = this.board[Board.size * j + i] & Board.MASK;
            if (cell == 0 || set.contains(cell)) return false;
            set.add(cell);
         }
         set.clear();
      }

      // Check each cell
      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 3; j++) {
            for (int k = 0; k < 3; k++) {
               for (int l = 0; l < 3; l++) {
                  cell = this.board[Board.size * (i * 3 + k) + j * 3 + l];
                  if (cell == 0 || set.contains(cell)) return false;
                  set.add(cell);
               }
            }
            set.clear();
         }
      }

      return true;
   }

   public void printCellOpts(int row, int col) {
      StringBuilder sb = new StringBuilder();
      short cell = this.board[Board.size * row + col];

      sb.append("Cell(").append(row).append(",").append(col).append("): ");
      if ((cell & Board.MASK) != 0)
         sb.append("None ");
      else {
         if ((cell & Board.ONE) != 0) sb.append("1 ");
         if ((cell & Board.TWO) != 0) sb.append("2 ");
         if ((cell & Board.THREE) != 0) sb.append("3 ");
         if ((cell & Board.FOUR) != 0) sb.append("4 ");
         if ((cell & Board.FIVE) != 0) sb.append("5 ");
         if ((cell & Board.SIX) != 0) sb.append("6 ");
         if ((cell & Board.SEVEN) != 0) sb.append("7 ");
         if ((cell & Board.EIGHT) != 0) sb.append("8 ");
         if ((cell & Board.NINE) != 0) sb.append("9 ");
      }
      sb.delete(sb.length() - 1, sb.length());
      System.out.println(sb.toString());
   }

   private void addEmpty(
       StringBuilder sb, int count, String empty, String sep, boolean compress) {
      if (count >= 3 && compress)
         sb.append(sep).append("U").append(count).append("X");
      else
         sb.append((sep + empty).repeat(count));
   }

   public String toSudokuString(String empty, String sep, boolean compress) {
      StringBuilder sb = new StringBuilder();

      int num;
      int zeroes = 0;
      for (short c : this.board) {
         num = c & Board.MASK;
         if (num > 0) {
            if (zeroes > 0) {
               addEmpty(sb, zeroes, empty, sep, compress);
               zeroes = 0;
            }
            sb.append(sep).append(num);
         } else {
            zeroes += 1;
         }
      }
      if (zeroes > 0) addEmpty(sb, zeroes, empty, sep, compress);

      sb.delete(0, sep.length());
      return sb.toString();
   }

   public String toSudokuString() {
      return toSudokuString("0", "", true);
   }

   private static void fromSudokuStringCompressed(Board b, char str[]) {
      int numEmpty, boardPos = 0;
      char c, empty = str[1];

      boolean readingNumEmpty = false;
      StringBuilder sb = new StringBuilder();

      for (int i = 2; i < str.length; i++) {
         c = str[i];
         if (!readingNumEmpty && c >= '1' && c <= '9') {
            b.board[boardPos++] = (short) (c - '0');
         } else if (!readingNumEmpty && c == empty) {
            b.board[boardPos++] = 0;
         } else if (readingNumEmpty && c >= '0' && c <= '9') {
            sb.append(c);
         } else if (c == 'U' || c == 'u') {
            readingNumEmpty = true;
         } else if (c == 'X' || c == 'x') {
            numEmpty = Integer.parseInt(sb.toString());
            readingNumEmpty = false;
            sb.setLength(0);

            Arrays.fill(b.board, boardPos, boardPos + numEmpty, (short) 0);
            boardPos += numEmpty;
         }
      }
   }

   private static void fromSudokuStringFull(Board b, char str[], char ignore) {
      int boardPos = 0;
      char c, empty = str[0];

      for (int i = 1; i < str.length; i++) {
         c = str[i];
         if (c == ignore)
            ;
         else if (c >= '1' && c <= '9') {
            b.board[boardPos++] = (short) (c - '0');
         } else if (c == empty)
            b.board[boardPos++] = 0;
      }
   }

   public static void fromSudokuString(Board b, String str, char ignore) {
      char arr[] = str.toCharArray();

      if (arr[0] == 'u' || arr[0] == 'U')
         fromSudokuStringCompressed(b, arr);
      else
         fromSudokuStringFull(b, arr, ignore);
   }

   public static void fromSudokuString(Board b, String str) {
      fromSudokuString(b, str, '\0');
   }

   private static void buildAcross(StringBuilder sb, String leftEdge, String rightEdge,
       String fill, String AfillSep, String BfillSep) {
      sb.append(leftEdge);
      for (int i = 0; i < 8; i++) {
         sb.append(fill.repeat(3));
         if ((i + 1) % 3 == 0)
            sb.append(BfillSep);
         else
            sb.append(AfillSep);
      }
      sb.append(fill.repeat(3)).append(rightEdge);
      sb.append("\n");
   }

   private static void getPrintableChar(StringBuilder sb, short cell) {
      int num = cell & Board.MASK;
      sb.append(" ").append(num > 0 ? num : " ").append(" ");
   }

   @Override
   public String toString() {
      String Ahorizontal;
      String Bhorizontal;
      String Avertical;
      String Bvertical;
      String AverticalAright;
      String AverticalAleft;
      String AhorizontalAdown;
      String AhorizontalAup;
      String AverticalAhorizontal;
      String AverticalBright;
      String AverticalBleft;
      String AhorizontalBdown;
      String AhorizontalBup;
      String BverticalBhorizontal;
      String BverticalAhorizontal;
      String AverticalBhorizontal;
      String NE;
      String SW;
      String NW;
      String SE;

      char set = 'b';
      switch (set) {
         case 'a':
         default: {
            Ahorizontal = "─";
            Bhorizontal = "━";
            Avertical = "│";
            Bvertical = "┃";

            AverticalAright = "├";
            AverticalBright = "┝";
            AverticalAleft = "┤";
            AverticalBleft = "┥";

            AhorizontalAdown = "┬";
            AhorizontalBdown = "┰";
            AhorizontalAup = "┴";
            AhorizontalBup = "┸";

            AverticalAhorizontal = "┼";
            BverticalBhorizontal = "╋";
            BverticalAhorizontal = "╂";
            AverticalBhorizontal = "┿";

            NE = "╮";
            SW = "╰";
            NW = "╭";
            SE = "╯";
         } break;
         case 'b': {
            // AverticalAright = "╞";
            // AverticalAleft = "╡";
            // AhorizontalBdown = "╥";
            // AhorizontalBup = "╨";

            Ahorizontal = "─";
            Bhorizontal = "═";
            Avertical = "│";
            Bvertical = "║";

            AverticalAright = "├";
            AverticalBright = "╞";
            AverticalAleft = "┤";
            AverticalBleft = "╡";

            AhorizontalAdown = "┬";
            AhorizontalBdown = "╥";
            AhorizontalAup = "┴";
            AhorizontalBup = "╨";

            AverticalAhorizontal = "┼";
            AverticalBhorizontal = "╪";
            BverticalAhorizontal = "╫";
            BverticalBhorizontal = "╬";

            NE = "╮";
            SW = "╰";
            NW = "╭";
            SE = "╯";
         } break;
      };

      StringBuilder sb = new StringBuilder();
      for (int i = 0; i < Board.size; i++) {
         if (i == 0)
            Board.buildAcross(
                sb, NW, NE, Ahorizontal, AhorizontalAdown, AhorizontalBdown);

         sb.append(Avertical);
         for (int j = 0; j < Board.size; j++) {
            Board.getPrintableChar(sb, this.board[Board.size * i + j]);
            if ((j + 1) % 3 == 0 && j + 1 != Board.size)
               sb.append(Bvertical);
            else
               sb.append(Avertical);
         }
         sb.append("\n");

         if (i < Board.size - 1)
            if ((i + 1) % 3 == 0)
               Board.buildAcross(sb, AverticalBright, AverticalBleft, Bhorizontal,
                   AverticalBhorizontal, BverticalBhorizontal);
            else
               Board.buildAcross(sb, AverticalAright, AverticalAleft, Ahorizontal,
                   AverticalAhorizontal, BverticalAhorizontal);
         else
            Board.buildAcross(sb, SW, SE, Ahorizontal, AhorizontalAup, AhorizontalBup);
      }

      return sb.toString();
   }
}
