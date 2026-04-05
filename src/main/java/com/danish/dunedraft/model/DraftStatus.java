package com.danish.dunedraft.model;

public enum DraftStatus {
    // Гравці зібралися, але драфт ще не стартував (знадобиться для онлайн-режиму)
    LOBBY,
    // Драфт в процесі
    IN_PROGRESS,
    // Всі гравці обрали фракцію
    FINISHED
}