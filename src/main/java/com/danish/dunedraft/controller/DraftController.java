package com.danish.dunedraft.controller;

import com.danish.dunedraft.dto.ActionRequest;
import com.danish.dunedraft.dto.CreateSessionRequest;
import com.danish.dunedraft.model.DraftSession;
import com.danish.dunedraft.service.DraftService;
import com.danish.dunedraft.strategy.DraftTurn;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/sessions")
public class DraftController {

    private final DraftService draftService;

    public DraftController(DraftService draftService) {
        this.draftService = draftService;
    }

    // POST /api/sessions
    // Тіло: { "nicknames": ["Alice", "Bob", "Carol"], "strategyType": "RANDOM" }
    // Повертає сесію з рандомно призначеними playerOrder і першим DraftTurn.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DraftSession createSession(@RequestBody CreateSessionRequest request) {
        return draftService.createSession(request.nicknames(), request.strategyType());
    }

    // GET /api/sessions/{id}
    // Повний стан сесії: гравці, пул, обрані, забанені фракції.
    @GetMapping("/{id}")
    public DraftSession getSession(@PathVariable UUID id) {
        return draftService.getSession(id);
    }

    // GET /api/sessions/{id}/turn
    // Поточний хід: хто діє, яка дія (PUT/BAN/PICK), які варіанти.
    @GetMapping("/{id}/turn")
    public DraftTurn getCurrentTurn(@PathVariable UUID id) {
        return draftService.getCurrentTurn(id);
    }

    // POST /api/sessions/{id}/action
    // Гравець виконує дію (PUT/BAN/PICK) над фракцією.
    // Повертає наступний DraftTurn, або null якщо драфт завершено.
    @PostMapping("/{id}/action")
    public DraftTurn performAction(@PathVariable UUID id, @RequestBody ActionRequest request) {
        return draftService.performAction(id, request.factionId());
    }
}