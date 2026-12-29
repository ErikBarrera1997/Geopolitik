package com.msservices.geopolitik.functions.combatFuctions;

import java.util.Random;

public class missileActions implements options{

    @Override
    public int attackInfraestruture(int infId, double airDefensesStats, int objetiveQuantity) {
        Random rand = new Random();
        int destruidas = 0;

        // Each infrastructure rolls its own R: destroyed only when R > airDefensesStats.
        for (int i = 0; i < objetiveQuantity; i++) {
            double r = rand.nextDouble(100);
            if (r > airDefensesStats) {
                destruidas++;
            }
        }

        return destruidas;
    }

    @Override
    public int[] attackMilitaryObjetives(int stats, int ratio) {
        Random rand = new Random();
        int[] cells = new int[21];

        int impactIndex = rand.nextInt(cells.length);
        double c = 0.1 + rand.nextDouble() * 1.9;
        int casualties = (int) (stats * c);
        int spread = Math.max(0, ratio);

        for (int offset = -spread; offset <= spread; offset++) {
            int index = impactIndex + offset;
            if (index >= 0 && index < cells.length) {
                cells[index] = casualties;
            }
        }

        return cells;
    }

    @Override
    public int attackCivilians(int weaponQuantity, int stats, int population) {
        return population - (weaponQuantity * stats);
    }
}
