package com.example.RestoSync.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "restaurant_tables",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"branch_code", "table_number"})
        }
)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "table_number", nullable = false)
    private Integer tableNumber;

    @Column(nullable = false)
    private int capacity = 4;

    @Column(nullable = false)
    private boolean reserved = false;

    @Column(name = "branch_code", nullable = false)
    private String branchCode;

    @Version
    private Long version;
}
