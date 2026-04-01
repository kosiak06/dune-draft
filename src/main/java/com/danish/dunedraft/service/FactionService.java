package com.danish.dunedraft.service;

import com.danish.dunedraft.model.Faction;
import com.danish.dunedraft.repository.FactionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FactionService {

    private final FactionRepository factionRepository;

    public FactionService(FactionRepository factionRepository) {
        this.factionRepository = factionRepository;
    }

    public List<Faction> getAllFactions(){
        return factionRepository.findAll();
    }
}
