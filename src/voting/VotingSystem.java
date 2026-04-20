package voting;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core voting system using HashMap for candidate storage
 * and HashSet for duplicate-vote prevention.
 */
public class VotingSystem {

    private final HashMap<String, Candidate> candidates;   // candidateId -> Candidate
    private final HashSet<String> votedVoters;             // tracks voter IDs
    private final String resultsFilePath;
    private boolean electionClosed;

    public VotingSystem(String resultsFilePath) {
        this.candidates     = new HashMap<>();
        this.votedVoters    = new HashSet<>();
        this.resultsFilePath = resultsFilePath;
        this.electionClosed  = false;
    }

    // ─── Candidate Management ──────────────────────────────────────────────────

    public void addCandidate(String id, String name, String party) throws VotingException {
        if (electionClosed) throw new VotingException("Election is closed. Cannot add candidates.");
        String key = id.toUpperCase();
        if (candidates.containsKey(key))
            throw new VotingException("Candidate with ID '" + key + "' already exists.");
        candidates.put(key, new Candidate(key, name, party));
        System.out.println("✔  Candidate added: " + name + " [" + key + "]");
    }

    public void removeCandidate(String id) throws VotingException {
        if (electionClosed) throw new VotingException("Election is closed. Cannot remove candidates.");
        String key = id.toUpperCase();
        if (!candidates.containsKey(key))
            throw new VotingException("No candidate found with ID '" + key + "'.");
        Candidate removed = candidates.remove(key);
        System.out.println("✔  Candidate removed: " + removed.getName());
    }

    // ─── Voting ────────────────────────────────────────────────────────────────

    public void castVote(String voterId, String candidateId) throws VotingException {
        if (electionClosed)  throw new VotingException("Election is closed. Voting is no longer allowed.");
        if (candidates.isEmpty()) throw new VotingException("No candidates registered yet.");

        if (voterId == null || voterId.isBlank())
            throw new VotingException("Voter ID cannot be empty.");

        String normalizedVoterId = voterId.trim().toUpperCase();
        String normalizedCandId  = candidateId.trim().toUpperCase();

        if (votedVoters.contains(normalizedVoterId))
            throw new VotingException("Voter '" + normalizedVoterId + "' has already cast a vote.");

        Candidate candidate = candidates.get(normalizedCandId);
        if (candidate == null)
            throw new VotingException("No candidate found with ID '" + normalizedCandId + "'.");

        candidate.incrementVote();
        votedVoters.add(normalizedVoterId);

        System.out.println("✔  Vote cast by [" + normalizedVoterId + "] for " + candidate.getName());
    }

    // ─── Results ───────────────────────────────────────────────────────────────

    public List<Candidate> getResults() {
        return candidates.values()
                .stream()
                .sorted()
                .collect(Collectors.toList());
    }

    public Optional<Candidate> getWinner() {
        return candidates.values()
                .stream()
                .max(Comparator.comparingInt(Candidate::getVoteCount));
    }

    public boolean isTie() {
        if (candidates.size() < 2) return false;
        List<Integer> votes = candidates.values().stream()
                .map(Candidate::getVoteCount)
                .sorted(Comparator.reverseOrder())
                .collect(Collectors.toList());
        return votes.get(0).equals(votes.get(1));
    }

    public int getTotalVotes() {
        return votedVoters.size();
    }

    public int getCandidateCount() {
        return candidates.size();
    }

    // ─── Election Control ──────────────────────────────────────────────────────

    public void closeElection() {
        this.electionClosed = true;
        System.out.println("🔒 Election has been officially closed.");
    }

    public boolean isElectionClosed() {
        return electionClosed;
    }

    // ─── File I/O ──────────────────────────────────────────────────────────────

    public void saveResultsToFile() throws VotingException {
        File file = new File(resultsFilePath);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            String timestamp = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

            writer.write("╔══════════════════════════════════════════════════╗");
            writer.newLine();
            writer.write("║          ELECTION RESULTS — " + timestamp + "          ║");
            writer.newLine();
            writer.write("╚══════════════════════════════════════════════════╝");
            writer.newLine();
            writer.write(String.format("Total Votes Cast : %d%n", getTotalVotes()));
            writer.write(String.format("Total Candidates : %d%n", getCandidateCount()));
            writer.newLine();
            writer.write(String.format("%-6s | %-20s | %-18s | %s%n",
                    "ID", "Name", "Party", "Votes"));
            writer.write("-".repeat(60));
            writer.newLine();

            List<Candidate> results = getResults();
            for (Candidate c : results) {
                writer.write(c.toString());
                writer.newLine();
            }

            writer.newLine();
            if (candidates.isEmpty()) {
                writer.write("No candidates registered.");
            } else if (isTie()) {
                writer.write("⚖  Result: TIE — No single winner.");
            } else {
                getWinner().ifPresent(w -> {
                    try {
                        writer.write("🏆 WINNER: " + w.getName() +
                                " (" + w.getParty() + ") with " + w.getVoteCount() + " vote(s).");
                    } catch (IOException ignored) {}
                });
            }
            writer.newLine();

            System.out.println("✔  Results saved to: " + file.getAbsolutePath());
        } catch (IOException e) {
            throw new VotingException("Failed to save results: " + e.getMessage());
        }
    }

    public void displayResults() {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║                  ELECTION RESULTS                ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
        System.out.printf("  Total Votes Cast : %d%n", getTotalVotes());
        System.out.printf("  Total Candidates : %d%n%n", getCandidateCount());
        System.out.printf("  %-6s | %-20s | %-18s | %s%n", "ID", "Candidate Name", "Party", "Votes");
        System.out.println("  " + "─".repeat(60));

        if (candidates.isEmpty()) {
            System.out.println("  No candidates registered.");
        } else {
            List<Candidate> sorted = getResults();
            int rank = 1;
            for (Candidate c : sorted) {
                System.out.printf("  #%-2d  %s%n", rank++, c);
            }
            System.out.println();
            if (isTie()) {
                System.out.println("  ⚖  Result: TIE — No single winner declared.");
            } else {
                getWinner().ifPresent(w ->
                    System.out.println("  🏆 WINNER: " + w.getName() +
                            " (" + w.getParty() + ") with " + w.getVoteCount() + " vote(s).")
                );
            }
        }
        System.out.println();
    }
}
