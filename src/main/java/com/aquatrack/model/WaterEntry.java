package com.aquatrack.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "water_entries",
        indexes = @Index(name = "idx_entry_account_time", columnList = "account_id, consumedAt"))
public class WaterEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(nullable = false)
    private int amountMl;

    @Column(nullable = false)
    private LocalDateTime consumedAt;

    protected WaterEntry() {
    }

    public WaterEntry(Account account, int amountMl, LocalDateTime consumedAt) {
        this.account = account;
        this.amountMl = amountMl;
        this.consumedAt = consumedAt;
    }

    public Long getId() { return id; }
    public Account getAccount() { return account; }
    public int getAmountMl() { return amountMl; }
    public LocalDateTime getConsumedAt() { return consumedAt; }
}
