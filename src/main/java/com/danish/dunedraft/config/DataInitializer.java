package com.danish.dunedraft.config;

import com.danish.dunedraft.model.Faction;
import com.danish.dunedraft.model.FactionCategory;
import com.danish.dunedraft.repository.FactionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(FactionRepository repository){
        return args -> {
            if(repository.count() == 0){
                repository.saveAll(List.of(
                        new Faction(null, "Atreides", FactionCategory.MILITARY, "Future sight"),
                        new Faction(null, "Harkonnen", FactionCategory.MILITARY, "Treachery"),
                        new Faction(null, "Ixian", FactionCategory.MILITARY, "Technology"),
                        new Faction(null, "Fremen", FactionCategory.MILITARY, "Desert power"),

                        new Faction(null, "Richese", FactionCategory.HYBRID, "Resources"),
                        new Faction(null, "Bene Gesserit", FactionCategory.HYBRID, "Voice control"),
                        new Faction(null, "Moritani", FactionCategory.HYBRID, "Terror tactics"),
                        new Faction(null, "Ecaz", FactionCategory.HYBRID, "Art of war"),

                        new Faction(null, "Emperor", FactionCategory.ECONOMIC, "Wealth"),
                        new Faction(null, "Spacing Guild", FactionCategory.ECONOMIC, "Shipping"),
                        new Faction(null, "Tleilaxu", FactionCategory.ECONOMIC, "Genetic engineering"),
                        new Faction(null, "CHOAM", FactionCategory.ECONOMIC, "Market control")
                ));
                System.out.println("✅ База даних наповнена фракціями!");
            }
        };

    }
}
