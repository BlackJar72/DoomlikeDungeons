package jaredbgreat.dldungeons.config;

public enum EntranceStyle {

    RANDOM(-1),
    LADDER(2),
    STAIRS(0),
    BUILDING(1),
    RUIN(1),
    NONE(-1);

    public final int type;

    EntranceStyle(int type) {
        this.type = type;
    }
}
