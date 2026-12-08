package jaredbgreat.dldungeons.config;

import jaredbgreat.dldungeons.themes.Degree;
import jaredbgreat.dldungeons.themes.Element;
import net.minecraft.util.RandomSource;

public enum StyleAmount {
    THEME,
    NONE,
    FEW,
    SOME,
    PLENTY,
    HEAPS,
    ALWAYS;

    public Degree select(Element element, RandomSource random) {
        Degree rolled = element.select(random);
        return this == THEME ? rolled : Degree.valueOf(name());
    }
}
