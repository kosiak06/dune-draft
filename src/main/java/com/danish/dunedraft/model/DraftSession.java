package com.danish.dunedraft.model;

import com.danish.dunedraft.model.Faction;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class DraftSession {
    private int numberOfPlayers;
    private int currentStep = 1; // Від 1 до 6
    private List<Faction> chosenFactions = new ArrayList<>(); // Ті, що вже обрали
    private List<Faction> availableOptions = new ArrayList<>(); // Ті, що пропонуємо зараз
    private boolean isFinished = false;

    public void addChosenFaction(Faction faction){
        this.chosenFactions.add(faction);
        if(this.chosenFactions.size() == this.numberOfPlayers){
            this.isFinished = true;
        }else{
            this.currentStep++;
        }

    }
}