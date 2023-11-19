package net.islandearth.rpgregions.managers.data.fauna;

import net.islandearth.rpgregions.fauna.FaunaInstance;

import java.util.List;

public interface IFaunaCache {

    List<FaunaInstance<?>> getFauna();

    void addFauna(FaunaInstance<?> instance);
}
