package com.msservices.geopolitik.functions.combatFuctions;

import com.msservices.geopolitik.functions.combatFuctions.combatResults.AttackType;
import com.msservices.geopolitik.functions.combatFuctions.combatResults.Resultado;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Parameters of attacks launched from attackView: target, quantities,
 * weaponry used and casualty results (combatResults).
 * Stats and ratios of the options methods are kept at 0 until those values exist.
 */
public class operationData implements combatResults {

    private static final List<operationData> HISTORIAL = new ArrayList<>();

    private final int idCountryOrigin;
    private final int idCountryDestiny;
    private final String countryOriginName;
    private final String countryDestinyName;
    private final String actionName;
    private final Class<?> actionClass;
    private final AttackType attackType;
    /** One fixed infrastructure target: province, infrastructure id/name, quantity chosen and destroyed. */
    public record InfraestructuraFijada(int idProvince, String provinceName, int idInfra,
                                       String infraName, int quantity, int destruidas) {
        public InfraestructuraFijada {
            provinceName = provinceName == null ? "" : provinceName;
            infraName = infraName == null ? "" : infraName;
        }

        public InfraestructuraFijada withDestruidas(int destruidas) {
            return new InfraestructuraFijada(idProvince, provinceName, idInfra, infraName, quantity, destruidas);
        }
    }

    private final String objectiveKey;
    private final int infId;
    private final int objetiveQuantity;
    private final List<InfraestructuraFijada> infraestructurasFijadas;
    private final int weaponId;
    private final String weaponName;
    private final int weaponQuantity;
    private final int stats;
    private final int ratio;
    private final int[] casualties;
    private final List<Resultado> resultados = new ArrayList<>();

    /** Constructor with explicit parameters (stats and ratio default to 0). */
    public operationData(int idCountryOrigin, int idCountryDestiny, String actionName,
                         Class<?> actionClass, AttackType attackType, int infId,
                         int objetiveQuantity, int weaponId, String weaponName, int weaponQuantity) {
        this(idCountryOrigin, idCountryDestiny, null, null, actionName, actionClass, attackType,
                null, infId, objetiveQuantity, weaponId, weaponName, weaponQuantity, 0, 0, new int[0], List.of());
    }

    public operationData(int idCountryOrigin, int idCountryDestiny, String countryOriginName,
                         String countryDestinyName, String actionName, Class<?> actionClass,
                         AttackType attackType, String objectiveKey, int infId, int objetiveQuantity,
                         int weaponId, String weaponName, int weaponQuantity, int stats, int ratio,
                         int[] casualties) {
        this(idCountryOrigin, idCountryDestiny, countryOriginName, countryDestinyName, actionName,
                actionClass, attackType, objectiveKey, infId, objetiveQuantity, weaponId, weaponName,
                weaponQuantity, stats, ratio, casualties, List.of());
    }

    public operationData(int idCountryOrigin, int idCountryDestiny, String countryOriginName,
                         String countryDestinyName, String actionName, Class<?> actionClass,
                         AttackType attackType, String objectiveKey, int infId, int objetiveQuantity,
                         int weaponId, String weaponName, int weaponQuantity, int stats, int ratio,
                         int[] casualties, List<InfraestructuraFijada> infraestructurasFijadas) {
        this.idCountryOrigin = idCountryOrigin;
        this.idCountryDestiny = idCountryDestiny;
        this.countryOriginName = countryOriginName;
        this.countryDestinyName = countryDestinyName;
        this.actionName = actionName;
        this.actionClass = actionClass;
        this.attackType = attackType;
        this.objectiveKey = objectiveKey;
        this.infraestructurasFijadas = infraestructurasFijadas == null
                ? new ArrayList<>() : new ArrayList<>(infraestructurasFijadas);
        this.infId = infId != 0 || this.infraestructurasFijadas.isEmpty()
                ? infId : this.infraestructurasFijadas.get(0).idInfra();
        this.objetiveQuantity = objetiveQuantity != 0 || this.infraestructurasFijadas.isEmpty()
                ? objetiveQuantity : this.infraestructurasFijadas.stream()
                        .mapToInt(InfraestructuraFijada::quantity).sum();
        this.weaponId = weaponId;
        this.weaponName = weaponName == null ? "" : weaponName;
        this.weaponQuantity = weaponQuantity;
        this.stats = stats;
        this.ratio = ratio;
        this.casualties = casualties == null ? new int[0] : casualties.clone();
    }

    public int getIdCountryOrigin() {
        return idCountryOrigin;
    }

    public int getIdCountryDestiny() {
        return idCountryDestiny;
    }

    public String getCountryOriginName() {
        return countryOriginName;
    }

    public String getCountryDestinyName() {
        return countryDestinyName;
    }

    public String getActionName() {
        return actionName;
    }

    public Class<?> getActionClass() {
        return actionClass;
    }

    public AttackType getAttackType() {
        return attackType;
    }

    public String getObjectiveKey() {
        return objectiveKey;
    }

    /** Infrastructure target id (id_infraestructure), 0 if not applicable. */
    public int getInfId() {
        return infId;
    }

    /** Number of infrastructures / civilians / objectives selected. */
    public int getObjetiveQuantity() {
        return objetiveQuantity;
    }

    /** Fixed infrastructure targets with their province, id, name, quantity and destroyed count. */
    public List<InfraestructuraFijada> getInfraestructurasFijadas() {
        return Collections.unmodifiableList(infraestructurasFijadas);
    }

    /** Total number of infrastructures destroyed across all fixed infrastructure targets. */
    public int getInfraestructurasDestruidas() {
        return infraestructurasFijadas.stream().mapToInt(InfraestructuraFijada::destruidas).sum();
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

    public int getStats() {
        return stats;
    }

    public int getRatio() {
        return ratio;
    }

    @Override
    public int[] getCasualties() {
        return casualties.clone();
    }

    public int getTotalCasualties() {
        int total = 0;
        for (int n : casualties) {
            total += n;
        }
        return total;
    }

    /** Casualties by weapon array index (0..20). */
    public int getCasualtiesAt(int index) {
        if (index < 0 || index >= casualties.length) {
            return 0;
        }
        return casualties[index];
    }

    /** Records an additional result (casualties, weaponry, quantity and type). */
    public void addResult(combatResults result) {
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

    /** Stores an operation so it can be queried later. */
    public static void registrar(operationData operation) {
        if (operation != null) {
            HISTORIAL.add(operation);
        }
    }

    public static List<operationData> getHistorial() {
        return Collections.unmodifiableList(HISTORIAL);
    }

    public static operationData getUltimaOperacion() {
        return HISTORIAL.isEmpty() ? null : HISTORIAL.get(HISTORIAL.size() - 1);
    }

    public static void clearHistorial() {
        HISTORIAL.clear();
    }

    @Override
    public String toString() {
        return "operationData{" +
                "action='" + actionName + '\'' +
                ", attackType=" + attackType +
                ", weapon='" + weaponName + "' (" + weaponId + ") x" + weaponQuantity +
                ", objetivo=" + objetiveQuantity +
                ", infraFijada=" + infraestructurasFijadas +
                ", stats=" + stats + ", ratio=" + ratio +
                ", bajas=" + getTotalCasualties() +
                '}';
    }
}
