package com.danish.dunedraft.model;

public enum DraftStrategyType {
    // Кожному гравцю пропонується випадковий набір фракцій
    RANDOM,
    // Збалансований розподіл — рівномірне покриття пулу фракцій
    BALANCED
    // В майбутньому: SNAKE, BAN_PICK, BLIND тощо
}