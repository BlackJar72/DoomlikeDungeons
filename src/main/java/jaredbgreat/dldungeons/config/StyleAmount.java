package jaredbgreat.dldungeons.config;

import jaredbgreat.dldungeons.themes.Degree;
import jaredbgreat.dldungeons.themes.Element;
import java.util.Random;

public enum StyleAmount {
    THEME,
    NONE,
    FEW,
    SOME,
    PLENTY,
    HEAPS,
    ALWAYS;

    public Degree select(Element element, Random random) {
        Degree rolled = element.select(random);
        return this == THEME ? rolled : Degree.valueOf(name());
    }
}
