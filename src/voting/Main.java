package voting;

import java.util.Scanner;

/**
 * Console-driven entry point for the Voting System.
 * Demonstrates: HashMap, HashSet, OOP, Exception Handling, File I/O.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static VotingSystem vs = new VotingSystem("election_results.txt");

    public static void main(String[] args) {
        printBanner();
        boolean running = true;
        while (running) {
            printMenu();
            String choice = prompt("Enter choice").trim();
            switch (choice) {
                case "1" -> addCandidate();
                case "2" -> removeCandidate();
                case "3" -> castVote();
                case "4" -> vs.displayResults();
                case "5" -> announceWinner();
                case "6" -> saveResults();
                case "7" -> closeElection();
                case "8" -> { running = false; System.out.println("\nGoodbye! 👋\n"); }
                default  -> System.out.println("  ⚠  Invalid option. Please try again.\n");
            }
        }
        scanner.close();
    }

    private static void printBanner() {
        System.out.println();
        System.out.println("  ██╗   ██╗ ██████╗ ████████╗███████╗");
        System.out.println("  ██║   ██║██╔═══██╗╚══██╔══╝██╔════╝");
        System.out.println("  ██║   ██║██║   ██║   ██║   █████╗  ");
        System.out.println("  ╚██╗ ██╔╝██║   ██║   ██║   ██╔══╝  ");
        System.out.println("   ╚████╔╝ ╚██████╔╝   ██║   ███████╗");
        System.out.println("    ╚═══╝   ╚═════╝    ╚═╝   ╚══════╝");
        System.out.println("         VOTING SYSTEM  v1.0");
        System.out.println("  ─────────────────────────────────────");
        System.out.println();
    }

    private static void printMenu() {
        System.out.println("  ┌──────────────────────────────────┐");
        System.out.println("  │           MAIN MENU              │");
        System.out.println("  ├──────────────────────────────────┤");
        System.out.println("  │  1. Add Candidate                │");
        System.out.println("  │  2. Remove Candidate             │");
        System.out.println("  │  3. Cast Vote                    │");
        System.out.println("  │  4. Display Results              │");
        System.out.println("  │  5. Announce Winner              │");
        System.out.println("  │  6. Save Results to File         │");
        System.out.println("  │  7. Close Election               │");
        System.out.println("  │  8. Exit                         │");
        System.out.println("  └──────────────────────────────────┘");
    }

    private static void addCandidate() {
        System.out.println("\n  ── Add Candidate ──");
        try {
            String id    = prompt("  Candidate ID (e.g. C001)");
            String name  = prompt("  Candidate Name");
            String party = prompt("  Party Name");
            vs.addCandidate(id, name, party);
        } catch (VotingException e) {
            System.out.println("  ✘ Error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("  ✘ Invalid input: " + e.getMessage());
        }
        System.out.println();
    }

    private static void removeCandidate() {
        System.out.println("\n  ── Remove Candidate ──");
        try {
            String id = prompt("  Candidate ID to remove");
            vs.removeCandidate(id);
        } catch (VotingException e) {
            System.out.println("  ✘ Error: " + e.getMessage());
        }
        System.out.println();
    }

    private static void castVote() {
        System.out.println("\n  ── Cast Vote ──");
        try {
            String voterId = prompt("  Your Voter ID");
            String candId  = prompt("  Candidate ID to vote for");
            vs.castVote(voterId, candId);
        } catch (VotingException e) {
            System.out.println("  ✘ Error: " + e.getMessage());
        }
        System.out.println();
    }

    private static void announceWinner() {
        System.out.println("\n  ── Winner Announcement ──");
        if (vs.getCandidateCount() == 0) {
            System.out.println("  No candidates registered.");
        } else if (vs.getTotalVotes() == 0) {
            System.out.println("  No votes have been cast yet.");
        } else if (vs.isTie()) {
            System.out.println("  ⚖  It's a TIE! No winner can be declared.");
        } else {
            vs.getWinner().ifPresent(w ->
                System.out.printf("  🏆 The winner is %s (%s) with %d vote(s)!%n",
                        w.getName(), w.getParty(), w.getVoteCount())
            );
        }
        System.out.println();
    }

    private static void saveResults() {
        try {
            vs.saveResultsToFile();
        } catch (VotingException e) {
            System.out.println("  ✘ Error: " + e.getMessage());
        }
        System.out.println();
    }

    private static void closeElection() {
        System.out.print("\n  Are you sure you want to close the election? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (confirm.equals("yes")) {
            vs.closeElection();
            vs.displayResults();
        } else {
            System.out.println("  Election close cancelled.");
        }
        System.out.println();
    }

    private static String prompt(String message) {
        System.out.print(message + ": ");
        return scanner.nextLine();
    }
}
