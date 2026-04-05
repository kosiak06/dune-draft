package com.danish.dunedraft.service;

import com.danish.dunedraft.model.DraftSession;
import com.danish.dunedraft.model.DraftStrategyType;
import com.danish.dunedraft.model.Faction;
import com.danish.dunedraft.model.Player;
import com.danish.dunedraft.repository.DraftSessionRepository;
import com.danish.dunedraft.repository.FactionRepository;
import com.danish.dunedraft.strategy.DraftStrategy;
import com.danish.dunedraft.strategy.DraftTurn;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.hibernate.Hibernate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
public class DraftService {

    private final DraftSessionRepository sessionRepository;
    private final FactionRepository factionRepository;
    // Spring ін'єктує всі @Component реалізації DraftStrategy в один список.
    // Ми будуємо Map щоб швидко знаходити стратегію за типом — O(1) замість O(n) перебору.
    private final Map<DraftStrategyType, DraftStrategy> strategies;

    public DraftService(DraftSessionRepository sessionRepository,
                        FactionRepository factionRepository,
                        List<DraftStrategy> strategyList) {
        this.sessionRepository = sessionRepository;
        this.factionRepository = factionRepository;
        this.strategies = strategyList.stream()
                .collect(Collectors.toMap(DraftStrategy::getType, Function.identity()));
    }

    @Transactional
    public DraftSession createSession(List<String> nicknames, DraftStrategyType strategyType) {
        DraftSession session = new DraftSession();

        session.setStrategyType(strategyType);

        // Перемішуємо нікнейми і призначаємо playerOrder 1..n
        List<String> shuffled = new ArrayList<>(nicknames);
        Collections.shuffle(shuffled);
        IntStream.range(0, shuffled.size())
                .mapToObj(i -> new Player(shuffled.get(i), i + 1, session))
                .forEach(session.getPlayers()::add);

        List<Faction> allFactions = factionRepository.findAll();
        getStrategy(strategyType).initSession(session, allFactions);

        return sessionRepository.save(session);
    }

    @Transactional(readOnly = true)
    public DraftSession getSession(UUID id) {
        DraftSession session = sessionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Сесію не знайдено: " + id));
        // Ініціалізуємо ліниві колекції щоб не було LazyInitializationException
        Hibernate.initialize(session.getPlayers());
        Hibernate.initialize(session.getAvailableOptions());
        Hibernate.initialize(session.getChosenFactions());
        Hibernate.initialize(session.getPool());
        Hibernate.initialize(session.getBannedFactions());
        Hibernate.initialize(session.getOfferedFactions());
        return session;
    }

    @Transactional(readOnly = true)
    public DraftTurn getCurrentTurn(UUID sessionId) {
        DraftSession session = getSession(sessionId);
        return getStrategy(session.getStrategyType()).getCurrentTurn(session);
    }

    // Повертає наступний DraftTurn, або null якщо драфт завершено.
    @Transactional
    public DraftTurn performAction(UUID sessionId, Long factionId) {
        DraftSession session = getSession(sessionId);

        if (session.isFinished()) {
            throw new IllegalStateException("Драфт вже завершено");
        }

        // Записуємо поточні варіанти до того як стратегія їх замінить.
        // Це дозволяє будь-якій стратегії уникати повторень між гравцями.
        session.getOfferedFactions().addAll(session.getAvailableOptions());

        getStrategy(session.getStrategyType()).processAction(session, factionId);
        sessionRepository.save(session);

        if (session.isFinished()) {
            return null;
        }
        return getStrategy(session.getStrategyType()).getCurrentTurn(session);
    }

    private DraftStrategy getStrategy(DraftStrategyType type) {
        DraftStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalArgumentException("Невідома стратегія: " + type);
        }
        return strategy;
    }
}
