package com.mycompany.protyectopersistencia001.entities;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_conductor")
@Getter @Setter @NoArgsConstructor
public class Conductor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    private String licencia;

    @Column(nullable = false)
    private String nombre;

    // Un conductor maneja muchos buses
    @OneToMany(mappedBy = "conductor")
    private List<Bus> buses = new ArrayList<>();
}