package com.msservices.geopolitik.functions.combatFuctions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Result of an attack: inflicted casualties, weaponry and quantity used, and attack type.
 * Implemented by functions.combatFuctions classes that record the result of their operations.
 */
public interface combatResults {

    /** Type of attack or recorded result. */
    enum AttackType {
        MILITARY_OBJECTIVES,
        CIVILIANS,
        CIVIL_INFRASTRUCTURE,
        MILITARY_INFRASTRUCTURE
    }

    /** Casualties recorded by weapon array index (0..20) or by objective. */
    int[] getCasualties();

    /** Weaponry used in the attack (id_weapon from Weapons). */
    int getWeaponId();

    /** Name of the weaponry used. */
    String getWeaponName();

    /** Number of weaponry units used. */
    int getWeaponQuantity();

    /** Type of attack performed. */
    AttackType getAttackType();

    /** Immutable record of a specific result, used by operationData. */
    record Resultado(
            int[] casualties,
            int weaponId,
            String weaponName,
            int weaponQuantity,
            AttackType attackType
    ) implements combatResults {

        public Resultado {
            casualties = casualties == null ? new int[0] : casualties.clone();
            weaponName = weaponName == null ? "" : weaponName;
        }

        @Override
        public int[] getCasualties() {
            return casualties.clone();
        }

        @Override
        public int getWeaponId() {
            return weaponId;
        }

        @Override
        public String getWeaponName() {
            return weaponName;
        }

        @Override
        public int getWeaponQuantity() {
            return weaponQuantity;
        }

        @Override
        public AttackType getAttackType() {
            return attackType;
        }

        /** Total casualties summing all positions of the array. */
        public int getTotalCasualties() {
            int total = 0;
            for (int n : casualties) {
                total += n;
            }
            return total;
        }
    }

    /** Container for the results recorded during a session or operation. */
    final class Registro {
        private final List<Resultado> resultados = new ArrayList<>();

        public void add(combatResults result) {
            if (result == null) {
                return;
            }
            int[] copia = result.getCasualties() == null ? new int[0] : result.getCasualties();
            resultados.add(new Resultado(copia, result.getWeaponId(), result.getWeaponName(),
                    result.getWeaponQuantity(), result.getAttackType()));
        }

        public List<Resultado> getResultados() {
            return Collections.unmodifiableList(resultados);
        }

        public int getTotalCasualties() {
            int total = 0;
            for (Resultado r : resultados) {
                total += r.getTotalCasualties();
            }
            return total;
        }

        public void clear() {
            resultados.clear();
        }
    }
}
