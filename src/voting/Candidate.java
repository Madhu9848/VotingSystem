package voting;

import java.io.Serializable;

/**
 * Represents a candidate in the election.
 */
public class Candidate implements Serializable, Comparable<Candidate> {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final String name;
    private final String party;
    private int voteCount;

    public Candidate(String id, String name, String party) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Candidate ID cannot be empty.");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Candidate name cannot be empty.");
        if (party == null || party.isBlank()) throw new IllegalArgumentException("Party name cannot be empty.");
        this.id = id.toUpperCase();
        this.name = name.trim();
        this.party = party.trim();
        this.voteCount = 0;
    }

    public String getId()     { return id; }
    public String getName()   { return name; }
    public String getParty()  { return party; }
    public int getVoteCount() { return voteCount; }

    public void incrementVote() { voteCount++; }

    @Override
    public int compareTo(Candidate other) {
        return Integer.compare(other.voteCount, this.voteCount); // descending
    }

    @Override
    public String toString() {
        return String.format("%-6s | %-20s | %-18s | %d vote(s)", id, name, party, voteCount);
    }
}
