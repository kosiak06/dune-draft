package com.danish.dunedraft.strategy;

import com.danish.dunedraft.model.DraftSession;
import com.danish.dunedraft.model.Faction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public abstract class AbstractDraftStrategy implements DraftStrategy {

    // "Свіжі перші": спочатку вибирає фракції яких ще не бачив жоден гравець,
    // якщо їх не вистачає — доповнює вже показаними.
    // Працює для будь-якої стратегії через session.getOfferedFactions().
    protected List<Faction> pickFresh(List<Faction> candidates, DraftSession session, int count) {
        Set<Long> offeredIds = session.getOfferedFactions().stream()
                .map(Faction::getId)
                .collect(Collectors.toSet());

        List<Faction> fresh = new ArrayList<>();
        List<Faction> stale = new ArrayList<>();
        for (Faction f : candidates) {
            if (offeredIds.contains(f.getId())) {
                stale.add(f);
            } else {
                fresh.add(f);
            }
        }

        Collections.shuffle(fresh);
        Collections.shuffle(stale);

        List<Faction> result = new ArrayList<>(fresh.subList(0, Math.min(count, fresh.size())));
        if (result.size() < count) {
            int needed = count - result.size();
            result.addAll(stale.subList(0, Math.min(needed, stale.size())));
        }
        return result;
    }
}
