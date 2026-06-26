package com.BankingApplication.databaseSequences.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "audit_sequence")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuditSequence {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
}
