package com.mycompany.protyectopersistencia001.entities;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "tb_pasajero")
@Getter @Setter @NoArgsConstructor
public class Pasajero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = false)
    private String cedula;

    @Column(nullable = false)
    private String nombre;

    // Un pasajero puede comprar muchos boletos
    @OneToMany(mappedBy = "pasajero")
    private List<Boleto> boletos = new ArrayList<>();
}