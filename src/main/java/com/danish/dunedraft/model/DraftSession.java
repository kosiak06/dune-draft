package com.danish.dunedraft.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class DraftSession {

    // UUID = "код кімнати" для майбутнього онлайн-режиму.
    @Id
    private UUID id = UUID.randomUUID();

    // Який крок зараз (лічильник дій з 1). Стратегія інтерпретує це число сама.
    private int currentStep = 1;

    @Enumerated(EnumType.STRING)
    private DraftStatus status = DraftStatus.IN_PROGRESS;

    @Enumerated(EnumType.STRING)
    private DraftStrategyType strategyType;

    // Гравці сесії з випадково призначеними номерами (playerOrder).
    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("playerOrder ASC")
    private List<Player> players = new ArrayList<>();

    // Фракції, що зараз входять до активного пулу.
    // PUT додає сюди, BAN прибирає, PICK бере звідси для гравця.
    @ManyToMany
    @JoinTable(
            name = "session_pool",
            joinColumns = @JoinColumn(name = "session_id"),
            inverseJoinColumns = @JoinColumn(name = "faction_id")
    )
    private List<Faction> pool = new ArrayList<>();

    // Фракції, які гравці вже собі обрали (результат PICK).
    @ManyToMany
    @JoinTable(
            name = "session_chosen_factions",
            joinColumns = @JoinColumn(name = "session_id"),
            inverseJoinColumns = @JoinColumn(name = "faction_id")
    )
    private List<Faction> chosenFactions = new ArrayList<>();

    // Забанені фракції — прибрані з пулу дією BAN.
    @ManyToMany
    @JoinTable(
            name = "session_banned_factions",
            joinColumns = @JoinColumn(name = "session_id"),
            inverseJoinColumns = @JoinColumn(name = "faction_id")
    )
    private List<Faction> bannedFactions = new ArrayList<>();

    // Усі фракції, що будь-коли пропонувались будь-якому гравцю (незалежно від вибору).
    // Використовується стратегіями для "fresh first" — щоб уникати повторень між гравцями.
    @ManyToMany
    @JoinTable(
            name = "session_offered_factions",
            joinColumns = @JoinColumn(name = "session_id"),
            inverseJoinColumns = @JoinColumn(name = "faction_id")
    )
    private List<Faction> offeredFactions = new ArrayList<>();

    // Варіанти, що зараз пропонуються активному гравцю.
    // Зберігаються в БД щоб пережити оновлення браузера.
    @ManyToMany
    @JoinTable(
            name = "session_available_options",
            joinColumns = @JoinColumn(name = "session_id"),
            inverseJoinColumns = @JoinColumn(name = "faction_id")
    )
    private List<Faction> availableOptions = new ArrayList<>();

    private LocalDateTime createdAt = LocalDateTime.now();

    public boolean isFinished() {
        return this.status == DraftStatus.FINISHED;
    }

    public int getNumberOfPlayers() {
        return this.players.size();
    }
}