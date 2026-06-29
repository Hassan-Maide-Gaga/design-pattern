package com.badwallet.api.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "factures")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Facture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String reference; // FAC-ISM-3-1

    @Column(nullable = false)
    private String walletCode;

    @Column(nullable = false)
    private String serviceName; // ISM, WOYAFAL

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate dueDate;

    @Column(nullable = false)
    private String period; // "2026-06", "2026-07"

    @Column(nullable = false)
    private boolean paid = false;

    private LocalDate paidDate;
}