// Assignment 3 - prime numbers
import java.util.ArrayList;
import java.util.List;

public class Primes {
    // helper method
    public static List<Integer> eratosthenes(int maxN) {
        boolean[] notPrime = new boolean[maxN + 1];
        List<Integer> found = new ArrayList<>();
        for (int i = 2; i <= maxN; i++) {
            if (!notPrime[i]) {
                found.add(i);
                for (int j = i * i; j <= maxN; j += i) {
                    notPrime[j] = true;
                }
            }
        }
        return found;
    }

    // helper method
    public static boolean checkPrime(int n) {
        if (n < 2) return false;
        for (int div = 2; div * div <= n; div++) {
            if (n % div == 0) return false;
        }
        return true;
    }

    // helper method
    public static void main(String[] args) {
        List<Integer> answer = eratosthenes(100);
        System.out.println("Primes up to 100: " + answer);
        System.out.println("Is 97 prime? " + checkPrime(97));
        System.out.println("Count: " + answer.size());
    }
}
