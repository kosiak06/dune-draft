package com.danish.dunedraft.dto;

import com.danish.dunedraft.model.DraftStrategyType;

import java.util.List;

// nicknames — список нікнеймів гравців. Кількість гравців = nicknames.size().
// strategyType — опціональний: якщо не передано, за замовчуванням RANDOM.
public record CreateSessionRequest(List<String> nicknames, DraftStrategyType strategyType) {

    public CreateSessionRequest {
        if (strategyType == null) {
            strategyType = DraftStrategyType.RANDOM;
        }
    }
}