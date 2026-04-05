package com.danish.dunedraft.strategy;

import com.danish.dunedraft.model.DraftSession;
import com.danish.dunedraft.model.DraftStrategyType;
import com.danish.dunedraft.model.Faction;

import java.util.List;

public interface DraftStrategy {

    DraftStrategyType getType();

    // Викликається один раз при створенні сесії.
    // Стратегія сама вирішує що покласти в pool/availableOptions залежно від свого алгоритму.
    void initSession(DraftSession session, List<Faction> allFactions);

    // Повертає поточний хід: хто діє, яка дія (PUT/BAN/PICK), які варіанти показати.
    DraftTurn getCurrentTurn(DraftSession session);

    // Обробляє дію гравця. Стратегія сама оновлює стан сесії:
    // PUT → додає в pool, BAN → прибирає з pool, PICK → призначає гравцю.
    void processAction(DraftSession session, Long factionId);
}