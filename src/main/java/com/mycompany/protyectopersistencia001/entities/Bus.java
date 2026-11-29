package com.mycompany.protyectopersistencia001.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_bus")
@Getter @Setter @NoArgsConstructor
public class Bus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    private String placa;

    @Column(nullable = false)
    private int capacidad;

    // Muchos buses pertenecen a un conductor (dueño de la llave foránea)
    @ManyToOne
    @JoinColumn(name = "conductor_id", nullable = false)
    private Conductor conductor;
}