package bg.sofia.uni.fmi.mjt.show.elimination;

import bg.sofia.uni.fmi.mjt.show.ergenka.Ergenka;

import java.util.Objects;

public class PublicVoteEliminationRule implements EliminationRule {
    private final String[] votes;

    public PublicVoteEliminationRule(String[] votes) {
        this.votes = votes;

    }

    @Override
    public Ergenka[] eliminateErgenkas(Ergenka[] ergenkas) {

        // 1) Boyer-Moore majority vote to find candidate name
        String candidate = null;
        int count = 0;

        for (String v : votes) {
            if (count == 0) {
                candidate = v;
                count = 1;
            } else if (candidate.equals(v)) {
                count++;
            } else {
                count--;
            }
        }

        // Verify candidate is actually a strict majority

        int occurrences = 0;
        int total = 0;
        for (String v : votes) {
            total++;
            if (candidate.equals(v)) occurrences++;
        }

        if (occurrences * 2 <= total) {
            // No one has 50% + 1 -> nobody eliminated
            return ergenkas;
        }

        int survivors = 0;
        for (Ergenka e: ergenkas) {
            if (!Objects.equals(e.getName(), candidate)){
                survivors++;
            }
        }

        Ergenka[] result = new Ergenka[survivors];
        int w = 0;
        for (Ergenka e : ergenkas) {
            if (!Objects.equals(e.getName(), candidate)) {
                result[w++] = e;
            }
        }

        return result;
    }
}
