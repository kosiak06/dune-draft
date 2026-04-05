package com.danish.dunedraft.repository;

import com.danish.dunedraft.model.DraftSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface DraftSessionRepository extends JpaRepository<DraftSession, UUID> {
}