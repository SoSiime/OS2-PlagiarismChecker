import java.util.ArrayList;
import java.util.List;

public class PrimeFinder {
    public static List<Integer> sieve(int limit) {
        boolean[] composite = new boolean[limit + 1];
        List<Integer> primes = new ArrayList<>();
        for (int i = 2; i <= limit; i++) {
            if (!composite[i]) {
                primes.add(i);
                for (int j = i * i; j <= limit; j += i) {
                    composite[j] = true;
                }
            }
        }
        return primes;
    }

    public static boolean isPrime(int n) {
        if (n < 2) return false;
        for (int d = 2; d * d <= n; d++) {
            if (n % d == 0) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        List<Integer> result = sieve(100);
        System.out.println("Primes up to 100: " + result);
        System.out.println("Is 97 prime? " + isPrime(97));
        System.out.println("Count: " + result.size());
    }
}
