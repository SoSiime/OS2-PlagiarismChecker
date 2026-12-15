public class StudentGrades {
    static double average(int[] marks) {
        int sum = 0;
        for (int i = 0; i < marks.length; i++) {
            sum += marks[i];
        }
        return (double) sum / marks.length;
    }

    static int highest(int[] marks) {
        int best = marks[0];
        for (int m : marks) {
            if (m > best) {
                best = m;
            }
        }
        return best;
    }

    static char grade(double avg) {
        if (avg >= 90) return 'A';
        else if (avg >= 80) return 'B';
        else if (avg >= 70) return 'C';
        else if (avg >= 60) return 'D';
        return 'F';
    }

    public static void main(String[] args) {
        int[] marks = {88, 92, 79, 65, 94, 71};
        double avg = average(marks);
        System.out.println("Average: " + avg);
        System.out.println("Highest: " + highest(marks));
        System.out.println("Grade: " + grade(avg));
    }
}
