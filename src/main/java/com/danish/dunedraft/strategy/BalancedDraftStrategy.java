package com.danish.dunedraft.strategy;

import com.danish.dunedraft.model.DraftActionType;
import com.danish.dunedraft.model.DraftSession;
import com.danish.dunedraft.model.DraftStatus;
import com.danish.dunedraft.model.DraftStrategyType;
import com.danish.dunedraft.model.Faction;
import com.danish.dunedraft.model.Player;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// TODO: замінити на справжній збалансований алгоритм.
// Ідея: ділити фракції на тиєри за силою/популярністю і гарантувати,
// що кожному гравцю пропонується хоча б одна сильна і одна слабша фракція.
@Component
public class BalancedDraftStrategy implements DraftStrategy {

    private static final int OPTIONS_COUNT = 4;

    @Override
    public DraftStrategyType getType() {
        return DraftStrategyType.BALANCED;
    }

    @Override
    public void initSession(DraftSession session, List<Faction> allFactions) {
        session.getPool().addAll(allFactions);
        session.setAvailableOptions(pickRandom(allFactions, OPTIONS_COUNT));
    }

    @Override
    public DraftTurn getCurrentTurn(DraftSession session) {
        Player activePlayer = getActivePlayer(session);
        return new DraftTurn(activePlayer, DraftActionType.PICK, session.getAvailableOptions());
    }

    @Override
    public void processAction(DraftSession session, Long factionId) {
        Faction chosen = session.getAvailableOptions().stream()
                .filter(f -> f.getId().equals(factionId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Фракція не входить до поточних варіантів"));

        session.getChosenFactions().add(chosen);
        session.getPool().remove(chosen);
        session.getAvailableOptions().clear();

        if (session.getChosenFactions().size() == session.getNumberOfPlayers()) {
            session.setStatus(DraftStatus.FINISHED);
        } else {
            session.setCurrentStep(session.getCurrentStep() + 1);
            session.setAvailableOptions(pickRandom(session.getPool(), OPTIONS_COUNT));
        }
    }

    private Player getActivePlayer(DraftSession session) {
        int order = ((session.getCurrentStep() - 1) % session.getNumberOfPlayers()) + 1;
        return session.getPlayers().stream()
                .filter(p -> p.getPlayerOrder() == order)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Гравця з порядком " + order + " не знайдено"));
    }

    private List<Faction> pickRandom(List<Faction> factions, int count) {
        List<Faction> shuffled = new ArrayList<>(factions);
        Collections.shuffle(shuffled);
        return shuffled.subList(0, Math.min(count, shuffled.size()));
    }
}