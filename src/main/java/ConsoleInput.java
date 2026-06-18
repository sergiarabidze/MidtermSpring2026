import java.util.ArrayList;
import java.util.Scanner;

public class ConsoleInput {
    public static int askHuman(Scanner scanner, ArrayList<String> hand, String upCard, String calledColor) {
        while (true) {
            System.out.print("Choose card index/code or draw: ");
            String input = scanner.nextLine().trim().toUpperCase();
            if (input.equals("DRAW")) {
                return -1;
            }
            try {
                int index = Integer.parseInt(input);
                if (index >= 0 && index < hand.size()) {
                    return index;
                }
                GameLogger.invalidInput("card index out of range: " + input);
            } catch (Exception ignored) {
            }
            for (int i = 0; i < hand.size(); i++) {
                if (hand.get(i).equals(input)) {
                    if (Rules.isLegal(hand.get(i), upCard, calledColor)) {
                        return i;
                    }
                    System.out.println("That card is not legal.");
                    GameLogger.invalidInput("illegal card selected by code: " + input);
                }
            }
            System.out.println("Card not found.");
            GameLogger.invalidInput("card not found: " + input);
        }
    }

    public static boolean askYesNo(Scanner scanner, String prompt) {
        System.out.print(prompt);
        String answer = scanner.nextLine();
        return answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes");
    }

    public static String askColor(Scanner scanner) {
        while (true) {
            System.out.print("Call color R/Y/G/B: ");
            String input = scanner.nextLine().trim().toUpperCase();
            switch (input) {
                case "R":
                    return "R";
                case "Y":
                    return "Y";
                case "G":
                    return "G";
                case "B":
                    return "B";
                default:
                    System.out.println("Bad color.");
                    GameLogger.invalidInput("bad color call: " + input);
                    break;
            }
        }
    }
}