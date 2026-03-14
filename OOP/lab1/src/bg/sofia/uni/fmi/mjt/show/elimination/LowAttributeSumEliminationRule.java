package bg.sofia.uni.fmi.mjt.show.elimination;

import bg.sofia.uni.fmi.mjt.show.ergenka.Ergenka;

public class LowAttributeSumEliminationRule implements EliminationRule{
    private int threshold;

    public LowAttributeSumEliminationRule(int threshold) {
        this.threshold = threshold;
    }


    @Override
    public Ergenka[] eliminateErgenkas(Ergenka[] ergenkas) {

        int write = 0;
        for (int read = 0; read < ergenkas.length; read++) {
            Ergenka ergenka = ergenkas[read];
            int attributeSum = ergenka.getRomanceLevel() + ergenka.getHumorLevel();
            if (attributeSum < threshold) continue;
            ergenkas[write++] = ergenkas[read];
        }

        for (int i = write; i < ergenkas.length; i++) ergenkas[i] = null;
        return ergenkas;
    }
}
