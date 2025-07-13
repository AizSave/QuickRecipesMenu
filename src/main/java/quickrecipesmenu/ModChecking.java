package quickrecipesmenu;

import necesse.engine.modLoader.ModLoader;

import java.util.Objects;

public class ModChecking {
    public static String RPG_CLASSES_ID = "aizsave.rpgclasses";
    public static String RPG_MOD_ID = "aizsave.rpgmod";

    public static boolean checkMod(String modId) {
        return ModLoader.getEnabledMods().stream().anyMatch(mod -> Objects.equals(mod.id, modId));
    }

    public static boolean checkRPGClasses() {
        return checkMod(RPG_CLASSES_ID);
    }

    public static boolean checkRPGMod() {
        return checkMod(RPG_MOD_ID);
    }
}
