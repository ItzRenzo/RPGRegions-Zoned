package net.islandearth.rpgregions.fauna;

import net.islandearth.rpgregions.fauna.trigger.FaunaTrigger;

import java.util.List;

public abstract class FaunaInstance<M> {

    private final String identifier;
    private final String name;
    private final M type;
    private final List<FaunaTrigger> triggers;

    public FaunaInstance(String identifier, String name, M type, List<FaunaTrigger> triggers) {
        this.identifier = identifier;
        this.name = name;
        this.type = type;
        this.triggers = triggers;
    }

    public String getIdentifier() {
        return identifier;
    }

    public String getName() {
        return name;
    }

    public M getType() {
        return type;
    }

    public List<FaunaTrigger> getTriggers() {
        return triggers;
    }
}
