public class Marks {
    // letter grade
    static char letter(double mean) {
        if (mean >= 90) return 'A';
        else if (mean >= 80) return 'B';
        else if (mean >= 70) return 'C';
        else if (mean >= 60) return 'D';
        return 'F';
    }

    // find max
    static int max(int[] scores) {
        int top = scores[0];
        for (int s : scores) {
            if (s > top) {
                top = s;
            }
        }
        return top;
    }

    // mean of the array
    static double mean(int[] scores) {
        int total = 0;
        for (int k = 0; k < scores.length; k++) {
            total += scores[k];
        }
        return (double) total / scores.length;
    }

    public static void main(String[] args) {
        int[] scores = {88, 92, 79, 65, 94, 71};
        double m = mean(scores);
        System.out.println("Average: " + m);
        System.out.println("Highest: " + max(scores));
        System.out.println("Grade: " + letter(m));
    }
}
