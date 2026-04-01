package com.danish.dunedraft.repository;

import com.danish.dunedraft.model.Faction;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;


@Repository
public interface FactionRepository extends  JpaRepository<Faction, Long> {}
