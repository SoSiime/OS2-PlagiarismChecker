public class MatMul {
    static int[][] mul(int[][] left, int[][] right) {
        int r = left.length;
        int c = right[0].length;
        int mid = right.length;
        int[][] out = new int[r][c];
        // loop

        for (int i = 0; i < r; i++) {
            for (int j = 0; j < c; j++) {
                for (int k = 0; k < mid; k++) {
                    out[i][j] += left[i][k] * right[k][j];
                }
            }
        }
        return out;
    }

    static void show(int[][] m) {
        // loop

        for (int[] row : m) {
            for (int cell : row) {
                System.out.print(cell + " ");
            }
            System.out.println();
        }
    }

    public static void main(String[] args) {
        int[][] m1 = {{1, 2}, {3, 4}};
        int[][] m2 = {{5, 6}, {7, 8}};
        show(mul(m1, m2));
    }
}
