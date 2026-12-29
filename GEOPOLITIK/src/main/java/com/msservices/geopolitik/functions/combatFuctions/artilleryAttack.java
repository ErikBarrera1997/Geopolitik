package com.msservices.geopolitik.functions.combatFuctions;

import java.util.Random;

public class artilleryAttack implements options {


    @Override
    public int attackInfraestruture(int id, double airDefenseStats, int objetiveQuantity) {
        return 0;
    }

    @Override
    public int[] attackMilitaryObjetives(int stats, int ratio) {
        return new int[0];
    }

    @Override
    public int attackCivilians(int weaponQuantity, int stats, int population) {
        return 0;
    }
}
