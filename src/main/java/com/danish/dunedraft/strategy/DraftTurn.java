package com.danish.dunedraft.strategy;

import com.danish.dunedraft.model.DraftActionType;
import com.danish.dunedraft.model.Faction;
import com.danish.dunedraft.model.Player;

import java.util.List;

// Відповідь на питання "що зараз відбувається в драфті".
// Фронтенд використовує це щоб показати чий хід, яку кнопку відображати і які варіанти.
public record DraftTurn(
        Player activePlayer,
        DraftActionType action,
        List<Faction> options
) {}