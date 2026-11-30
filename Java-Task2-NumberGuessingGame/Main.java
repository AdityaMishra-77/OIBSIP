
import java.util.Random;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Random random = new Random();
        int round = 1;

        System.out.println("=== NUMBER GUESSING GAME ===");

        while (true) {
            System.out.println("\nChoose Difficulty:");
            System.out.println("1. Easy (1-50, 10 attempts)");
            System.out.println("2. Medium (1-100, 7 attempts)");
            System.out.println("3. Hard (1-200, 5 attempts)");
            System.out.print("Enter choice: ");

            int choice = sc.nextInt();
            int maxNumber, maxAttempts;

            switch (choice) {
                case 1:
                    maxNumber = 50;
                    maxAttempts = 10;
                    break;
                case 2:
                    maxNumber = 100;
                    maxAttempts = 7;
                    break;
                case 3:
                    maxNumber = 200;
                    maxAttempts = 5;
                    break;
                default:
                    System.out.println("Invalid choice! Medium selected.");
                    maxNumber = 100;
                    maxAttempts = 7;
            }

            int secret = random.nextInt(maxNumber) + 1;
            int attempts = 0;
            boolean won = false;

            System.out.println("\nRound " + round);
            System.out.println("Guess a number between 1 and " + maxNumber);

            while (attempts < maxAttempts) {
                System.out.print("Enter your guess: ");
                int guess = sc.nextInt();
                attempts++;

                if (guess == secret) {
                    System.out.println("Correct! You guessed it!");
                    won = true;
                    break;
                } else if (guess > secret) {
                    System.out.println("Too High!");
                } else {
                    System.out.println("Too Low!");
                }

                System.out.println("Attempts remaining: "
                        + (maxAttempts - attempts));
            }

            if (!won) {
                System.out.println("You Lost!");
                System.out.println("The number was: " + secret);
            }

            System.out.println("Round " + round + " - Guessed in "
                    + attempts + " attempts.");

            System.out.print("\nPlay Again? (yes/no): ");
            String again = sc.next();

            if (!again.equalsIgnoreCase("yes")) {
                System.out.println("\nThanks for playing!");
                break;
            }

            round++;
        }

        sc.close();
    }
}
