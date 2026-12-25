package jaredbgreat.dldungeons.config;

import jaredbgreat.dldungeons.themes.SizeElement;
import jaredbgreat.dldungeons.themes.Sizes;
import java.util.Random;

public enum DungeonSize {
    MIXED,
    TINY,
    SMALL,
    MEDIUM,
    LARGE,
    HUGE;

    public Sizes select(SizeElement sizes, Random random) {
        return this == MIXED ? sizes.select(random) : Sizes.valueOf(name());
    }
}
