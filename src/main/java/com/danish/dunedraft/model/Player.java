package com.danish.dunedraft.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Player {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nickname;

    // Випадково призначається при створенні сесії (1..n).
    // Визначає порядок ходів у драфті.
    private int playerOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    @JsonIgnore
    private DraftSession session;

    public Player(String nickname, int playerOrder, DraftSession session) {
        this.nickname = nickname;
        this.playerOrder = playerOrder;
        this.session = session;
    }
}
