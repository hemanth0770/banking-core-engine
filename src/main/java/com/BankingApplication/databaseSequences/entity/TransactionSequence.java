package com.BankingApplication.databaseSequences.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "transaction_sequence")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionSequence {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
}
