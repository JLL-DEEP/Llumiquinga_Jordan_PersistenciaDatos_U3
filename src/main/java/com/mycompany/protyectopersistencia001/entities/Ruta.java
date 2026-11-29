package com.mycompany.protyectopersistencia001.entities;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_ruta")
@Getter @Setter @NoArgsConstructor
public class Ruta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    private String origen;

    @Column(nullable = false)
    private String destino;

    @Column(nullable = false)
    private double distancia;

    // Una ruta tiene muchos boletos
    @OneToMany(mappedBy = "ruta")
    private List<Boleto> boletos = new ArrayList<>();
}