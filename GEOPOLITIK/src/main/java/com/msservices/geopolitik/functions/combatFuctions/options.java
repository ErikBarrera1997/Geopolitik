package com.msservices.geopolitik.functions.combatFuctions;

public interface options {

    public int attackInfraestruture (int id, double airDefenseStats, int objetiveQuantity);
    public int[] attackMilitaryObjetives (int stats, int ratio);
    public int attackCivilians (int weaponQuantity, int stats, int population);

}
