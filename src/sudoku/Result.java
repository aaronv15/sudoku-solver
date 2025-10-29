package sudoku;

class Result {
   public boolean succeeded;
   public int resolve;
   public int onlyOptions;
   public int cellOptsBlock;

   public Result() {
      this.succeeded = false;
      this.resolve = 0;
      this.onlyOptions = 0;
      this.cellOptsBlock = 0;
   }

   @Override
   public String toString() {
      StringBuilder sb = new StringBuilder();

      if (this.succeeded)
         sb.append("Succeeded in ");
      else
         sb.append("Failed in ");

      sb.append(String.format("{resolve: %d; onlyOptions: %d; cellOptsBlock: %d}",
          this.resolve, this.onlyOptions, this.cellOptsBlock));

      return sb.toString();
   }
}
