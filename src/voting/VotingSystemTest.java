package voting;

/**
 * Simple unit-style tests (no JUnit dependency) to verify core logic.
 * Run this class to validate the system before submission.
 */
public class VotingSystemTest {
    private static int passed = 0, failed = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("Running Voting System Tests...\n");

        testAddCandidate();
        testDuplicateCandidateId();
        testCastVote();
        testDuplicateVote();
        testInvalidCandidateVote();
        testWinnerDetection();
        testTieDetection();
        testClosedElectionVoting();
        testSaveToFile();

        System.out.printf("%n── Results: %d passed, %d failed ──%n", passed, failed);
    }

    static void testAddCandidate() throws Exception {
        VotingSystem vs = new VotingSystem("test_results.txt");
        vs.addCandidate("C001", "Alice Johnson", "Party A");
        assert_(vs.getCandidateCount() == 1, "Add candidate");
    }

    static void testDuplicateCandidateId() {
        VotingSystem vs = new VotingSystem("test_results.txt");
        try {
            vs.addCandidate("C001", "Alice", "Party A");
            vs.addCandidate("C001", "Bob", "Party B");
            assert_(false, "Duplicate candidate ID should throw");
        } catch (VotingException e) {
            assert_(true, "Duplicate candidate ID throws exception");
        }
    }

    static void testCastVote() throws Exception {
        VotingSystem vs = new VotingSystem("test_results.txt");
        vs.addCandidate("C001", "Alice", "Party A");
        vs.castVote("V001", "C001");
        assert_(vs.getTotalVotes() == 1, "Vote is counted");
    }

    static void testDuplicateVote() throws Exception {
        VotingSystem vs = new VotingSystem("test_results.txt");
        vs.addCandidate("C001", "Alice", "Party A");
        vs.castVote("V001", "C001");
        try {
            vs.castVote("V001", "C001");
            assert_(false, "Duplicate vote should throw");
        } catch (VotingException e) {
            assert_(true, "Duplicate vote prevented");
        }
    }

    static void testInvalidCandidateVote() throws Exception {
        VotingSystem vs = new VotingSystem("test_results.txt");
        vs.addCandidate("C001", "Alice", "Party A");
        try {
            vs.castVote("V001", "C999");
            assert_(false, "Invalid candidate should throw");
        } catch (VotingException e) {
            assert_(true, "Invalid candidate vote rejected");
        }
    }

    static void testWinnerDetection() throws Exception {
        VotingSystem vs = new VotingSystem("test_results.txt");
        vs.addCandidate("C001", "Alice", "Party A");
        vs.addCandidate("C002", "Bob", "Party B");
        vs.castVote("V001", "C001");
        vs.castVote("V002", "C001");
        vs.castVote("V003", "C002");
        assert_(vs.getWinner().isPresent() &&
                vs.getWinner().get().getName().equals("Alice"), "Winner detected correctly");
    }

    static void testTieDetection() throws Exception {
        VotingSystem vs = new VotingSystem("test_results.txt");
        vs.addCandidate("C001", "Alice", "Party A");
        vs.addCandidate("C002", "Bob", "Party B");
        vs.castVote("V001", "C001");
        vs.castVote("V002", "C002");
        assert_(vs.isTie(), "Tie detected correctly");
    }

    static void testClosedElectionVoting() throws Exception {
        VotingSystem vs = new VotingSystem("test_results.txt");
        vs.addCandidate("C001", "Alice", "Party A");
        vs.closeElection();
        try {
            vs.castVote("V001", "C001");
            assert_(false, "Voting after close should throw");
        } catch (VotingException e) {
            assert_(true, "Closed election rejects votes");
        }
    }

    static void testSaveToFile() throws Exception {
        VotingSystem vs = new VotingSystem("test_output.txt");
        vs.addCandidate("C001", "Alice", "Party A");
        vs.castVote("V001", "C001");
        vs.saveResultsToFile();
        java.io.File f = new java.io.File("test_output.txt");
        assert_(f.exists() && f.length() > 0, "Results saved to file");
        f.delete();
    }

    static void assert_(boolean condition, String testName) {
        if (condition) {
            System.out.println("  ✔ PASS — " + testName);
            passed++;
        } else {
            System.out.println("  ✘ FAIL — " + testName);
            failed++;
        }
    }
}
