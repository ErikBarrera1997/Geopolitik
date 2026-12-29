package com.msservices.geopolitik.init.entity;

import com.msservices.geopolitik.functions.combatFuctions.aerialActions;
import com.msservices.geopolitik.functions.combatFuctions.artilleryAttack;
import com.msservices.geopolitik.functions.combatFuctions.missileActions;
import com.msservices.geopolitik.functions.combatFuctions.specialForcesActions;
import com.msservices.geopolitik.init.loadCombatActions;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Military action from the combatView list with an assigned id and the own weapon
 * (Weapons.id_weapon) matching the military action type.
 */
public class combatAction {

    // Action id (combatOption.value) -> id_weapon from the Weapons table.
    private static final Map<Integer, Integer> WEAPON_BY_ACTION_ID = Map.ofEntries(
            Map.entry(1, 20),  // Artillery attack -> Artillería (Weapons.name in DB)
            Map.entry(2, 21),  // Self-propelled artillery attack -> Artillería propulsada (Weapons.name in DB)
            Map.entry(3, 6),   // Aerial attack -> Caza (Weapons.name in DB)
            Map.entry(4, 7),   // Strategic bombing -> Bombardero (Weapons.name in DB)
            Map.entry(5, 11),  // Missile attack (Navy) -> Destructor (Weapons.name in DB)
            Map.entry(6, 12),  // Missile attack (Submarine) -> Submarino (Weapons.name in DB)
            Map.entry(7, 10),  // Launch ballistic missiles -> Misil balístico (Weapons.name in DB)
            Map.entry(8, 9),   // Launch cruise missiles -> Misil de crucero (Weapons.name in DB)
            Map.entry(9, 3),   // Air assault -> Helicóptero de ataque (Weapons.name in DB)
            Map.entry(10, 4),  // Drone strike -> Dron de ataque (Weapons.name in DB)
            Map.entry(11, 2),  // Combined assault -> Tanque (Weapons.name in DB)
            Map.entry(12, 16), // Ground incursion -> Infantería (Weapons.name in DB)
            Map.entry(13, 17), // Sabotage -> Fuerzas especiales (Weapons.name in DB)
            Map.entry(14, 17), // Special operations -> Fuerzas especiales (Weapons.name in DB)
            Map.entry(15, 10), // Nuclear strike -> Misil balístico (Weapons.name in DB)
            Map.entry(16, 9),  // Chemical weapons attack -> Misil de crucero (Weapons.name in DB)
            Map.entry(17, 7)   // Biological weapons attack -> Bombardero (Weapons.name in DB)
    );

    // functions.combatFuctions class indicated by each action in the list (if assigned).
    private static final Map<Integer, Class<?>> ACTION_CLASS_BY_ID = Map.ofEntries(
            Map.entry(1, artilleryAttack.class),
            Map.entry(2, artilleryAttack.class),
            Map.entry(3, aerialActions.class),
            Map.entry(4, aerialActions.class),
            Map.entry(5, missileActions.class),
            Map.entry(6, missileActions.class),
            Map.entry(7, missileActions.class),
            Map.entry(8, missileActions.class),
            Map.entry(9, aerialActions.class),
            Map.entry(10, aerialActions.class),
            Map.entry(13, specialForcesActions.class),
            Map.entry(14, specialForcesActions.class)
    );

    private static final int DEFAULT_WEAPON_ID = 16;

    private final int id;
    private final String name;
    private final String description;
    private final int idWeapon;
    private final Class<?> actionClass;

    public combatAction(int id, String name, String description, int idWeapon) {
        this(id, name, description, idWeapon, actionClassFor(id));
    }

    public combatAction(int id, String name, String description, int idWeapon, Class<?> actionClass) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.idWeapon = idWeapon;
        this.actionClass = actionClass;
    }

    public static combatAction fromOption(combatOption option) {
        int id = option.value() > 0 ? option.value() : 1;
        return new combatAction(id, option.name(), descriptionFor(option.name()), weaponIdFor(id), actionClassFor(id));
    }

    public static combatAction fromOption(combatOption option, int id) {
        return new combatAction(id, option.name(), descriptionFor(option.name()), weaponIdFor(id), actionClassFor(id));
    }

    /** Assigns an id to each option, keeping combatOption.value as id when present. */
    public static List<combatAction> fromOptions(List<combatOption> options) {
        List<combatAction> actions = new ArrayList<>();
        if (options == null) {
            return actions;
        }
        int nextId = 1;
        for (combatOption option : options) {
            int id = option.value() > 0 ? option.value() : nextId;
            actions.add(fromOption(option, id));
            nextId = id + 1;
        }
        return actions;
    }

    public static int weaponIdFor(int actionId) {
        return WEAPON_BY_ACTION_ID.getOrDefault(actionId, DEFAULT_WEAPON_ID);
    }

    public static Class<?> actionClassFor(int actionId) {
        return ACTION_CLASS_BY_ID.get(actionId);
    }

    private static String descriptionFor(String name) {
        return loadCombatActions.getCombatDescriptionsList().stream()
                .filter(description -> description.name() != null && description.name().equals(name))
                .map(combatDescription::desc)
                .findFirst()
                .orElse(name);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getIdWeapon() {
        return idWeapon;
    }

    /** combatFunctions class this action tells the controller to use. */
    public Class<?> getActionClass() {
        return actionClass;
    }
}
