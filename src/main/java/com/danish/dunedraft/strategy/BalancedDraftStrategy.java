package com.danish.dunedraft.strategy;

import com.danish.dunedraft.model.DraftActionType;
import com.danish.dunedraft.model.DraftSession;
import com.danish.dunedraft.model.DraftStatus;
import com.danish.dunedraft.model.DraftStrategyType;
import com.danish.dunedraft.model.Faction;
import com.danish.dunedraft.model.FactionCategory;
import com.danish.dunedraft.model.Player;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

// Збалансований драфт для 5–6 гравців.
// Перші два ходи — мілітарна зона (+ Richese/Moritani як "бойові гібриди"),
// середні ходи — гібриди, фінальні — економіка.
// Варіанти 3-го і 4-го гравців адаптуються до вибору 1-го і 2-го відповідно.
// Використовує "fresh first" з базового класу для мінімізації повторень між гравцями.
@Component
public class BalancedDraftStrategy extends AbstractDraftStrategy {

    @Override
    public DraftStrategyType getType() {
        return DraftStrategyType.BALANCED;
    }

    @Override
    public void initSession(DraftSession session, List<Faction> allFactions) {
        int n = session.getNumberOfPlayers();
        if (n < 5 || n > 6) {
            throw new IllegalArgumentException("Balanced стратегія підтримує 5 або 6 гравців");
        }
        session.getPool().addAll(allFactions);
        // P1 фіксований набір — "fresh first" тут не потрібен (перший хід)
        session.setAvailableOptions(buildOptionsForPlayer1(allFactions));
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

        int step = session.getCurrentStep();

        if (step == session.getNumberOfPlayers()) {
            session.setStatus(DraftStatus.FINISHED);
            return;
        }

        session.setCurrentStep(step + 1);
        session.setAvailableOptions(buildOptionsForStep(step + 1, session));
    }

    // Гравець 1: всі 4 бойові + Richese + Moritani (6 варіантів, фіксований список)
    private List<Faction> buildOptionsForPlayer1(List<Faction> allFactions) {
        List<Faction> options = new ArrayList<>();
        allFactions.stream()
                .filter(f -> f.getCategory() == FactionCategory.MILITARY)
                .forEach(options::add);
        allFactions.stream()
                .filter(f -> f.getName().equals("Richese") || f.getName().equals("Moritani"))
                .forEach(options::add);
        return options;
    }

    // Гравець 2: якщо P1 обрав не бойову → 4 бойові; інакше → 3 бойові + 1 з {Richese/Moritani}
    private List<Faction> buildOptionsForPlayer2(List<Faction> pool, Faction p1Choice, DraftSession session) {
        List<Faction> military = filterByCategory(pool, FactionCategory.MILITARY);
        if (p1Choice.getCategory() != FactionCategory.MILITARY) {
            return military;
        }
        List<Faction> richeseMoritani = pool.stream()
                .filter(f -> f.getName().equals("Richese") || f.getName().equals("Moritani"))
                .collect(Collectors.toList());
        List<Faction> options = new ArrayList<>(military);
        options.addAll(pickFresh(richeseMoritani, session, 1));
        return options;
    }

    // Гравець 3: якщо P1 обрав бойову → 2 бойові + 1 гібрид; інакше → 3 бойові
    private List<Faction> buildOptionsForPlayer3(List<Faction> pool, Faction p1Choice, DraftSession session) {
        List<Faction> military = filterByCategory(pool, FactionCategory.MILITARY);
        if (p1Choice.getCategory() == FactionCategory.MILITARY) {
            List<Faction> hybrids = filterByCategory(pool, FactionCategory.HYBRID);
            List<Faction> options = new ArrayList<>(pickFresh(military, session, 2));
            options.addAll(pickFresh(hybrids, session, 1));
            return options;
        }
        return pickFresh(military, session, 3);
    }

    // Гравець 4: якщо P2 обрав гібрид → 2 бойові + 1 гібрид; інакше → 2 гібриди + 1 бойова
    private List<Faction> buildOptionsForPlayer4(List<Faction> pool, Faction p2Choice, DraftSession session) {
        List<Faction> military = filterByCategory(pool, FactionCategory.MILITARY);
        List<Faction> hybrids = filterByCategory(pool, FactionCategory.HYBRID);
        if (p2Choice.getCategory() == FactionCategory.HYBRID) {
            List<Faction> options = new ArrayList<>(pickFresh(military, session, 2));
            options.addAll(pickFresh(hybrids, session, 1));
            return options;
        }
        List<Faction> options = new ArrayList<>(pickFresh(hybrids, session, 2));
        options.addAll(pickFresh(military, session, 1));
        return options;
    }

    // Гравець 5: 2 економічні + 1 гібрид
    private List<Faction> buildOptionsForPlayer5(List<Faction> pool, DraftSession session) {
        List<Faction> economic = filterByCategory(pool, FactionCategory.ECONOMIC);
        List<Faction> hybrids = filterByCategory(pool, FactionCategory.HYBRID);
        List<Faction> options = new ArrayList<>(pickFresh(economic, session, 2));
        options.addAll(pickFresh(hybrids, session, 1));
        return options;
    }

    // Гравець 6: 3 економічні
    private List<Faction> buildOptionsForPlayer6(List<Faction> pool, DraftSession session) {
        return pickFresh(filterByCategory(pool, FactionCategory.ECONOMIC), session, 3);
    }

    // chosenFactions[0] = вибір P1, chosenFactions[1] = вибір P2
    private List<Faction> buildOptionsForStep(int step, DraftSession session) {
        List<Faction> pool = session.getPool();
        List<Faction> chosen = session.getChosenFactions();
        return switch (step) {
            case 2 -> buildOptionsForPlayer2(pool, chosen.get(0), session);
            case 3 -> buildOptionsForPlayer3(pool, chosen.get(0), session);
            case 4 -> buildOptionsForPlayer4(pool, chosen.get(1), session);
            case 5 -> buildOptionsForPlayer5(pool, session);
            case 6 -> buildOptionsForPlayer6(pool, session);
            default -> throw new IllegalStateException("Невідомий крок: " + step);
        };
    }

    private List<Faction> filterByCategory(List<Faction> factions, FactionCategory category) {
        return factions.stream()
                .filter(f -> f.getCategory() == category)
                .collect(Collectors.toList());
    }

    private Player getActivePlayer(DraftSession session) {
        int order = session.getCurrentStep();
        return session.getPlayers().stream()
                .filter(p -> p.getPlayerOrder() == order)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Гравця з порядком " + order + " не знайдено"));
    }
}
