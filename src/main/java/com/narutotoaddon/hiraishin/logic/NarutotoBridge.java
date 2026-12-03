package com.narutotoaddon.hiraishin.logic;

import com.narutotoaddon.hiraishin.HiraishinMod;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Ponte por reflexao com o Narutoto 0.4.1 (mesma tecnica do addon de cla): nao exige o JAR do Narutoto para compilar.
 * Campos usados (verificados em NarutotoModVariables.PlayerVariables): chakra, chakra_maximum, ninja.
 * Se algo falhar, o addon continua funcionando SEM custo de chakra (e registra um aviso no log).
 */
public final class NarutotoBridge {
    private static boolean initDone;
    private static boolean available;
    private static Capability<Object> capability;
    private static Method syncMethod;
    private static final Map<String, Field> FIELDS = new HashMap<>();

    @SuppressWarnings("unchecked")
    private static synchronized void init() {
        if (initDone) {
            return;
        }
        initDone = true;
        if (!ModList.get().isLoaded("narutoto")) {
            HiraishinMod.LOGGER.warn("[Hiraishin] Narutoto nao encontrado: chakra desativado.");
            return;
        }
        try {
            Class<?> vars = Class.forName("net.mcreator.narutoto.network.NarutotoModVariables");
            capability = (Capability<Object>) vars.getField("PLAYER_VARIABLES_CAPABILITY").get(null);
            Class<?> pv = Class.forName("net.mcreator.narutoto.network.NarutotoModVariables$PlayerVariables");
            syncMethod = pv.getMethod("syncPlayerVariables", Entity.class);
            for (String name : new String[]{"chakra", "chakra_maximum", "ninja"}) {
                FIELDS.put(name, pv.getField(name));
            }
            available = true;
            HiraishinMod.LOGGER.info("[Hiraishin] Integracao com Narutoto ativa (chakra/ninja).");
        } catch (Throwable t) {
            HiraishinMod.LOGGER.error("[Hiraishin] Falha ao integrar com o Narutoto; habilidades funcionarao sem custo de chakra.", t);
        }
    }

    private static Object vars(Player p) {
        init();
        if (!available) {
            return null;
        }
        return p.getCapability(capability).resolve().orElse(null);
    }

    public static boolean isAvailable() {
        init();
        return available;
    }

    /** true se o jogador tem chakra suficiente (ou se a integracao esta indisponivel). */
    public static boolean hasChakra(Player p, double cost) {
        Object v = vars(p);
        if (v == null) {
            return true;
        }
        try {
            return FIELDS.get("chakra").getDouble(v) >= cost;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return true;
        }
    }

    public static boolean spendChakra(Player p, double cost) {
        Object v = vars(p);
        if (v == null) {
            return true;
        }
        try {
            Field f = FIELDS.get("chakra");
            double now = f.getDouble(v);
            if (now < cost) {
                return false;
            }
            f.setDouble(v, now - cost);
            syncMethod.invoke(v, p);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return true;
        }
    }

    public static void refillChakra(Player p) {
        Object v = vars(p);
        if (v == null) {
            return;
        }
        try {
            double max = FIELDS.get("chakra_maximum").getDouble(v);
            FIELDS.get("chakra").setDouble(v, max);
            syncMethod.invoke(v, p);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
    }

    /** O Narutoto exige ninja &gt; 0 para aprender jutsus; sem integracao, considera verdadeiro. */
    public static boolean isNinja(Player p) {
        Object v = vars(p);
        if (v == null) {
            return true;
        }
        try {
            return FIELDS.get("ninja").getDouble(v) > 0.0D;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return true;
        }
    }

    private NarutotoBridge() {
    }
}
