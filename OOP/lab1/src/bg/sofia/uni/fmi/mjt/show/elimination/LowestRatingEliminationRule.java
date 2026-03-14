package bg.sofia.uni.fmi.mjt.show.elimination;

import bg.sofia.uni.fmi.mjt.show.ergenka.Ergenka;

public class LowestRatingEliminationRule implements EliminationRule{

    public LowestRatingEliminationRule(){

    }

    @Override
    public Ergenka[] eliminateErgenkas(Ergenka[] ergenkas) {
        // Find minimum score
        int min = Integer.MAX_VALUE;
        for (int i = 0; i < ergenkas.length; i++) {
            min = Math.min(ergenkas[i].getRating(), min);
        }

        int write = 0;
        for (int read = 0; read < ergenkas.length; read++) {
            Ergenka ergenka = ergenkas[read];
            if (ergenka.getRating() == min) continue;
            ergenkas[write++] = ergenkas[read];
        }

        for (int i = write; i < ergenkas.length; i++) ergenkas[i] = null;
        return ergenkas;
    }
}
