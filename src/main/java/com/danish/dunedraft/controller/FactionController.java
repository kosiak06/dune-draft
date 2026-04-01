package com.danish.dunedraft.controller;

import com.danish.dunedraft.model.Faction;
import com.danish.dunedraft.service.FactionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/factions")
public class FactionController {
    private final FactionService factionService;

    public FactionController(FactionService factionService) {
        this.factionService = factionService;
    }

    @GetMapping
    public List<Faction> getAllFactions() {
        return factionService.getAllFactions();
    }
}
