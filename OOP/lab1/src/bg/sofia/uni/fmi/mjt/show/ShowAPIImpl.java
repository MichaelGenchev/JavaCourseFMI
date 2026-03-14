package bg.sofia.uni.fmi.mjt.show;

import bg.sofia.uni.fmi.mjt.show.date.DateEvent;
import bg.sofia.uni.fmi.mjt.show.elimination.EliminationRule;
import bg.sofia.uni.fmi.mjt.show.elimination.LowestRatingEliminationRule;
import bg.sofia.uni.fmi.mjt.show.ergenka.Ergenka;

public class ShowAPIImpl implements ShowAPI {
    private Ergenka[] ergenkas;

    public ShowAPIImpl(Ergenka[] ergenkas, EliminationRule[] defaultEliminationRules) {
        this.ergenkas = ergenkas;

    }


    public Ergenka[] getErgenkas() {
        return ergenkas;
    }

    public void playRound(DateEvent dateEvent) {
        for (Ergenka ergenka : ergenkas) {
            ergenka.reactToDate(dateEvent);
        }
    }

    public void eliminateErgenkas(EliminationRule[] eliminationRules) {
        if (eliminationRules.length == 0) {
            LowestRatingEliminationRule rule = new LowestRatingEliminationRule();
            ergenkas = rule.eliminateErgenkas(ergenkas);
        }

        for (EliminationRule er : eliminationRules) {
            ergenkas = er.eliminateErgenkas(ergenkas);
        }
    }

    public void organizeDate(Ergenka  ergenka, DateEvent dateEvent) {
        ergenka.reactToDate(dateEvent);
    }


}

