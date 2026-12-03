package com.narutotoaddon.hiraishin;

import net.minecraftforge.common.ForgeConfigSpec;

/** Valores de balanceamento (arquivo config/narutoto_hiraishin-common.toml). Custos em unidades de chakra do Narutoto (maximo padrao: 2000). */
public final class HiraishinConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.IntValue MAX_MARKS;
    public static final ForgeConfigSpec.IntValue MARK_RANGE;
    public static final ForgeConfigSpec.IntValue MARK_COST;
    public static final ForgeConfigSpec.IntValue KUNAI_LIFETIME_SECONDS;
    public static final ForgeConfigSpec.BooleanValue MARK_PLAYERS;

    public static final ForgeConfigSpec.IntValue L1_COST;
    public static final ForgeConfigSpec.IntValue L1_COOLDOWN;
    public static final ForgeConfigSpec.IntValue L1_RANGE;
    public static final ForgeConfigSpec.IntValue L2_COST;
    public static final ForgeConfigSpec.IntValue L2_COOLDOWN;
    public static final ForgeConfigSpec.IntValue L2_RANGE;
    public static final ForgeConfigSpec.DoubleValue STRIKE_DAMAGE;
    public static final ForgeConfigSpec.BooleanValue CROSS_DIMENSION;

    public static final ForgeConfigSpec.IntValue L2_TELEPORTS;
    public static final ForgeConfigSpec.IntValue DORAI_TELEPORTS;
    public static final ForgeConfigSpec.BooleanValue NINJA_REQUIRED;

    public static final ForgeConfigSpec.IntValue DORAI_COST;
    public static final ForgeConfigSpec.IntValue DORAI_COOLDOWN;
    public static final ForgeConfigSpec.IntValue DORAI_DURATION;
    public static final ForgeConfigSpec.IntValue DORAI_RADIUS;

    public static final ForgeConfigSpec.BooleanValue MANUAL_NEEDS_PERMISSION;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("Marcacao Hiraishin").push("marks");
        MAX_MARKS = b.comment("Maximo de marcas simultaneas por jogador (a mais antiga e substituida)")
                .defineInRange("maxMarks", 8, 1, 16);
        MARK_RANGE = b.comment("Alcance (blocos) para marcar bloco/entidade olhando para ele")
                .defineInRange("markRange", 40, 5, 128);
        MARK_COST = b.comment("Chakra gasto ao marcar um bloco ou inimigo")
                .defineInRange("markCost", 20, 0, 1000);
        KUNAI_LIFETIME_SECONDS = b.comment("Tempo (s) que uma Kunai de Hiraishin fincada permanece no mundo como marca")
                .defineInRange("kunaiLifetimeSeconds", 900, 30, 86400);
        MARK_PLAYERS = b.comment("Permite marcar outros jogadores (desligado por padrao: evita teleporte nao consentido para a base de alguem)")
                .define("allowMarkPlayers", false);
        b.pop();

        b.comment("Teletransporte").push("teleport");
        L1_COST = b.comment("Chakra por teleporte (Nivel 1)").defineInRange("level1Cost", 100, 0, 5000);
        L1_COOLDOWN = b.comment("Recarga em ticks (Nivel 1). 20 ticks = 1 s").defineInRange("level1CooldownTicks", 60, 0, 12000);
        L1_RANGE = b.comment("Alcance maximo em blocos (Nivel 1)").defineInRange("level1Range", 64, 8, 2048);
        L2_COST = b.comment("Chakra por teleporte (Nivel 2)").defineInRange("level2Cost", 60, 0, 5000);
        L2_COOLDOWN = b.comment("Recarga em ticks (Nivel 2)").defineInRange("level2CooldownTicks", 10, 0, 12000);
        L2_RANGE = b.comment("Alcance maximo em blocos (Nivel 2)").defineInRange("level2Range", 160, 8, 4096);
        STRIKE_DAMAGE = b.comment("Dano do golpe de kunai ao chegar atras de um inimigo marcado (Nivel 2)")
                .defineInRange("level2StrikeDamage", 6.0D, 0.0D, 100.0D);
        CROSS_DIMENSION = b.comment("Permite teleportar para marcas em outra dimensao")
                .define("allowCrossDimension", false);
        b.pop();

        b.comment("Progressao").push("progression");
        L2_TELEPORTS = b.comment("Teleportes de Nivel 1 necessarios para dominar o Nivel 2")
                .defineInRange("teleportsForLevel2", 30, 1, 100000);
        DORAI_TELEPORTS = b.comment("Teleportes totais necessarios (ja no Nivel 2) para aprender o Dorai")
                .defineInRange("teleportsForDorai", 80, 1, 100000);
        NINJA_REQUIRED = b.comment("Exige ser ninja no Narutoto (variavel 'ninja' > 0) para aprender pelo pergaminho. Nao existe restricao de cla.")
                .define("ninjaRequiredToLearn", true);
        b.pop();

        b.comment("Hiraishin: Dorai (barreira espaco-temporal)").push("dorai");
        DORAI_COST = b.comment("Chakra ao invocar a barreira").defineInRange("cost", 500, 0, 10000);
        DORAI_COOLDOWN = b.comment("Recarga em ticks").defineInRange("cooldownTicks", 600, 0, 72000);
        DORAI_DURATION = b.comment("Duracao em ticks").defineInRange("durationTicks", 160, 20, 2400);
        DORAI_RADIUS = b.comment("Raio da barreira em blocos").defineInRange("radius", 5, 2, 16);
        b.pop();

        b.comment("Manual de Testes").push("manual");
        MANUAL_NEEDS_PERMISSION = b.comment("Se verdadeiro, so jogadores em Criativo ou com permissao de operador (nivel 2) conseguem usar os botoes do Manual")
                .define("manualNeedsCreativeOrOp", true);
        b.pop();

        SPEC = b.build();
    }

    private HiraishinConfig() {
    }
}
