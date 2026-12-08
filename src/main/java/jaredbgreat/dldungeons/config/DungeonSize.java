package jaredbgreat.dldungeons.config;

import jaredbgreat.dldungeons.themes.SizeElement;
import jaredbgreat.dldungeons.themes.Sizes;
import net.minecraft.util.RandomSource;

public enum DungeonSize {
    MIXED,
    TINY,
    SMALL,
    MEDIUM,
    LARGE,
    HUGE;

    public Sizes select(SizeElement sizes, RandomSource random) {
        return this == MIXED ? sizes.select(random) : Sizes.valueOf(name());
    }
}
