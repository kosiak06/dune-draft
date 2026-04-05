package com.danish.dunedraft.strategy;

import com.danish.dunedraft.model.DraftSession;
import com.danish.dunedraft.model.DraftStrategyType;
import com.danish.dunedraft.model.Faction;
import com.danish.dunedraft.model.Player;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Стратегія "випадковий драфт": кожному гравцю по черзі пропонуються 4 випадкові фракції з пулу.
// Фаза лише одна — PICK.
@Component
public class RandomDraftStrategy implements DraftStrategy {

    private static final int OPTIONS_COUNT = 4;

    @Override
    public DraftStrategyType getType() {
        return DraftStrategyType.RANDOM;
    }

    // Пул = всі фракції. Одразу показуємо перші варіанти першому гравцю.
    @Override
    public void initSession(DraftSession session, List<Faction> allFactions) {
        session.getPool().addAll(allFactions);
        session.setAvailableOptions(pickRandom(allFactions, OPTIONS_COUNT));
    }

    @Override
    public DraftTurn getCurrentTurn(DraftSession session) {
        Player activePlayer = getActivePlayer(session);
        return new DraftTurn(activePlayer, com.danish.dunedraft.model.DraftActionType.PICK, session.getAvailableOptions());
    }

    // Гравець виконує PICK: фракція переходить з пулу до його chosenFactions.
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
            session.setStatus(com.danish.dunedraft.model.DraftStatus.FINISHED);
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