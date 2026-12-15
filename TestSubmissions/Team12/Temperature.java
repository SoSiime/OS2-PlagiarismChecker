import java.util.Scanner;

public class Temperature {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        System.out.print("Enter temperature: ");
        double value = in.nextDouble();
        System.out.print("Convert to (C/F/K): ");
        char target = in.next().toUpperCase().charAt(0);
        double celsius = value;
        switch (target) {
            case 'F':
                System.out.println(celsius * 9 / 5 + 32);
                break;
            case 'K':
                System.out.println(celsius + 273.15);
                break;
            default:
                System.out.println(celsius);
        }
        in.close();
    }
}
