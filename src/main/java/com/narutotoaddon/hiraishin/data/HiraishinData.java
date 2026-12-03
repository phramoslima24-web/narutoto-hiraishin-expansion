package com.narutotoaddon.hiraishin.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Progressao e marcas Hiraishin de um jogador (salvo no NBT do jogador, copiado ao morrer). */
public class HiraishinData {

    public enum MarkType { BLOCK, KUNAI, ENTITY }

    public static class Mark {
        public final MarkType type;
        public final String dim;
        public double x, y, z;
        @Nullable
        public final UUID entity;
        public final String label;

        public Mark(MarkType type, String dim, double x, double y, double z, @Nullable UUID entity, String label) {
            this.type = type;
            this.dim = dim;
            this.x = x;
            this.y = y;
            this.z = z;
            this.entity = entity;
            this.label = label;
        }

        public CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putString("type", type.name());
            t.putString("dim", dim);
            t.putDouble("x", x);
            t.putDouble("y", y);
            t.putDouble("z", z);
            if (entity != null) {
                t.putUUID("entity", entity);
            }
            t.putString("label", label);
            return t;
        }

        @Nullable
        public static Mark load(CompoundTag t) {
            MarkType type;
            try {
                type = MarkType.valueOf(t.getString("type"));
            } catch (IllegalArgumentException e) {
                return null;
            }
            UUID id = t.hasUUID("entity") ? t.getUUID("entity") : null;
            if (type != MarkType.BLOCK && id == null) {
                return null;
            }
            return new Mark(type, t.getString("dim"), t.getDouble("x"), t.getDouble("y"), t.getDouble("z"), id, t.getString("label"));
        }

        public boolean sameTarget(Mark o) {
            if (type != o.type) {
                return false;
            }
            if (entity != null) {
                return entity.equals(o.entity);
            }
            return dim.equals(o.dim) && Math.floor(x) == Math.floor(o.x) && Math.floor(y) == Math.floor(o.y) && Math.floor(z) == Math.floor(o.z);
        }
    }

    /** 0 = nao aprendeu, 1 = Hiraishin Nivel 1, 2 = Nivel 2. */
    public int level;
    public boolean dorai;
    /** Teleportes bem-sucedidos (progressao natural para Nivel 2 e Dorai). */
    public int teleports;
    /** Ja verificou/importou o advancement original do Narutoto (learn_hiraishin). */
    public boolean importedLegacy;
    public int selected;
    public long cooldownUntil;
    public long doraiCooldownUntil;
    public final List<Mark> marks = new ArrayList<>();

    @Nullable
    public static HiraishinData of(Player p) {
        return p.getCapability(HiraishinCaps.CAP).resolve().orElse(null);
    }

    public void clampSelected() {
        if (marks.isEmpty()) {
            selected = 0;
        } else if (selected < 0 || selected >= marks.size()) {
            selected = Math.max(0, Math.min(selected, marks.size() - 1));
        }
    }

    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putInt("level", level);
        t.putBoolean("dorai", dorai);
        t.putInt("teleports", teleports);
        t.putBoolean("importedLegacy", importedLegacy);
        t.putInt("selected", selected);
        t.putLong("cooldownUntil", cooldownUntil);
        t.putLong("doraiCooldownUntil", doraiCooldownUntil);
        ListTag list = new ListTag();
        for (Mark m : marks) {
            list.add(m.save());
        }
        t.put("marks", list);
        return t;
    }

    public void load(CompoundTag t) {
        level = Math.max(0, Math.min(2, t.getInt("level")));
        dorai = t.getBoolean("dorai");
        teleports = Math.max(0, t.getInt("teleports"));
        importedLegacy = t.getBoolean("importedLegacy");
        selected = t.getInt("selected");
        cooldownUntil = t.getLong("cooldownUntil");
        doraiCooldownUntil = t.getLong("doraiCooldownUntil");
        marks.clear();
        ListTag list = t.getList("marks", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            Mark m = Mark.load(list.getCompound(i));
            if (m != null) {
                marks.add(m);
            }
        }
        clampSelected();
    }

    public void copyFrom(HiraishinData o) {
        load(o.save());
    }

    public void reset() {
        level = 0;
        dorai = false;
        teleports = 0;
        selected = 0;
        cooldownUntil = 0L;
        doraiCooldownUntil = 0L;
        marks.clear();
        // reset respeita a escolha: nao reimporta o advancement original depois de resetar
        importedLegacy = true;
    }
}
