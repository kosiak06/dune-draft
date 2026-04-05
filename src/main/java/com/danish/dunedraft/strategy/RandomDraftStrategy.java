package com.danish.dunedraft.strategy;

import com.danish.dunedraft.model.DraftActionType;
import com.danish.dunedraft.model.DraftSession;
import com.danish.dunedraft.model.DraftStatus;
import com.danish.dunedraft.model.DraftStrategyType;
import com.danish.dunedraft.model.Faction;
import com.danish.dunedraft.model.Player;
import org.springframework.stereotype.Component;

// Стратегія "випадковий драфт": кожному гравцю по черзі пропонуються 4 фракції.
// Використовує "fresh first" — спочатку фракції яких ще ніхто не бачив.
@Component
public class RandomDraftStrategy extends AbstractDraftStrategy {

    private static final int OPTIONS_COUNT = 4;

    @Override
    public DraftStrategyType getType() {
        return DraftStrategyType.RANDOM;
    }

    @Override
    public void initSession(DraftSession session, java.util.List<Faction> allFactions) {
        session.getPool().addAll(allFactions);
        // На першому кроці offeredFactions ще порожній, тому pickFresh = pickRandom
        session.setAvailableOptions(pickFresh(allFactions, session, OPTIONS_COUNT));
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
            session.setAvailableOptions(pickFresh(session.getPool(), session, OPTIONS_COUNT));
        }
    }

    private Player getActivePlayer(DraftSession session) {
        int order = ((session.getCurrentStep() - 1) % session.getNumberOfPlayers()) + 1;
        return session.getPlayers().stream()
                .filter(p -> p.getPlayerOrder() == order)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Гравця з порядком " + order + " не знайдено"));
    }
}
