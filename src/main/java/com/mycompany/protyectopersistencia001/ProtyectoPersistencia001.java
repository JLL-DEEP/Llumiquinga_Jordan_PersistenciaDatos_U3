package com.mycompany.protyectopersistencia001;

import com.mycompany.protyectopersistencia001.entities.Boleto;
import com.mycompany.protyectopersistencia001.entities.Bus;
import com.mycompany.protyectopersistencia001.entities.Conductor;
import com.mycompany.protyectopersistencia001.entities.Pasajero;
import com.mycompany.protyectopersistencia001.entities.Ruta;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class ProtyectoPersistencia001 {

    public static void main(String[] args) {
        // El EntityManagerFactory se crea UNA sola vez (es costoso)
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory("ArcaContinentalPU")) {
            cargarDatos(emf);
            consultas(emf);
            consultasU3(emf);
            cicloDeVida(emf);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    //       Datos de prueba 
    private static void cargarDatos(EntityManagerFactory emf) {
                        // El EntityManager es ligero: uno por transaccion
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();

            Conductor c1 = conductor("A-1001", "Carlos Mena");
            Conductor c2 = conductor("A-1002", "Luis Andrade");
            em.persist(c1);
            em.persist(c2);

            em.persist(bus("PBA-1234", 40, c1));
            em.persist(bus("PCD-5678", 35, c1));
            em.persist(bus("PEF-9012", 45, c2));

            Pasajero p1 = pasajero("1700000001", "Ana Torres");
            Pasajero p2 = pasajero("1700000002", "Pedro Vera");
            em.persist(p1);
            em.persist(p2);

            Ruta r1 = ruta("Quito", "Guayaquil", 420);
            Ruta r2 = ruta("Cuenca", "Manta", 380.5);
            Ruta r3 = ruta("Quito", "Ambato", 130);
            em.persist(r1);
            em.persist(r2);
            em.persist(r3);

            em.persist(boleto("2026-11-01", 5, 12.5, r1, p1));
            em.persist(boleto("2026-11-01", 6, 12.5, r1, p2));
            em.persist(boleto("2026-11-02", 10, 15.0, r2, p1));
            em.persist(boleto("2026-11-03", 3, 4.0, r3, p2));
            em.persist(boleto("2026-11-03", 4, 4.0, r3, p1));

            em.getTransaction().commit();
            System.out.println("[CREATE] Datos de prueba guardados");
        }
    }

    //   Consultas JPQL 
    private static void consultas(EntityManagerFactory emf) {
        try (EntityManager em = emf.createEntityManager()) {

            System.out.println("\n[1] BASICA: todas las rutas");
            List<Ruta> rutas = em.createQuery("SELECT r FROM Ruta r", Ruta.class).getResultList();
            for (Ruta r : rutas) {
                System.out.println("  " + r.getId() + " | " + r.getOrigen() + "->" + r.getDestino() + " | " + r.getDistancia() + " km");
            }

            System.out.println("\n[2] ORDER BY: rutas de mayor a menor distancia");
            List<Ruta> ordenadas = em.createQuery("SELECT r FROM Ruta r ORDER BY r.distancia DESC", Ruta.class).getResultList();
            for (Ruta r : ordenadas) {
                System.out.println("  " + r.getDestino() + " | " + r.getDistancia() + " km");
            }

            System.out.println("\n[3] PARAMETRO: boletos de la ruta 1");
            imprimirBoletos(consultarBoletosPorRuta(em, 1));

            System.out.println("\n[4] JOIN: boletos del pasajero 1");
            imprimirBoletos(consultarBoletosPorPasajero(em, 1));

            System.out.println("\n[5] RELACION: buses del conductor 1");
            for (Bus b : consultarBusesPorConductor(em, 1)) {
                System.out.println("  " + b.getPlaca() + " | capacidad " + b.getCapacidad());
            }

            System.out.println("\n[6] AGREGACION: COUNT y SUM");
            Long cantidad = em.createQuery("SELECT COUNT(b) FROM Boleto b WHERE b.ruta.id = :idRuta", Long.class)
                    .setParameter("idRuta", 1).getSingleResult();
            Double total = em.createQuery("SELECT SUM(b.precio) FROM Boleto b", Double.class).getSingleResult();
            System.out.println("  Boletos vendidos en la ruta 1: " + cantidad);
            System.out.println("  Total recaudado: $" + total);
        }
    }

    //   UNIDAD 3: consultas con FILTRO + ORDENAMIENTO + PAGINACION
    private static void consultasU3(EntityManagerFactory emf) {
        try (EntityManager em = emf.createEntityManager()) {

            // Consulta A: boletos con precio mayor o igual a 4, del mas caro al mas barato (paginas de 2)
            System.out.println("\n[U3-A] Boletos con precio >= 4, ORDER BY precio DESC (2 por pagina)");
            for (int pagina = 0; pagina < 3; pagina++) {
                TypedQuery<Boleto> qA = em.createQuery(
                        "SELECT b FROM Boleto b WHERE b.precio >= :min ORDER BY b.precio DESC, b.id ASC", Boleto.class);
                qA.setParameter("min", 4.0);
                qA.setFirstResult(pagina * 2); // desde que registro empieza la pagina
                qA.setMaxResults(2);           // cuantos registros trae por pagina
                List<Boleto> resultado = qA.getResultList();
                System.out.println("  --- Pagina " + (pagina + 1) + " ---");
                imprimirBoletos(resultado);
            }

            // Consulta B: rutas que salen de Quito, de la mas corta a la mas larga (paginas de 1)
            System.out.println("\n[U3-B] Rutas con origen Quito, ORDER BY distancia ASC (1 por pagina)");
            for (int pagina = 0; pagina < 2; pagina++) {
                TypedQuery<Ruta> qB = em.createQuery(
                        "SELECT r FROM Ruta r WHERE r.origen = :origen ORDER BY r.distancia ASC", Ruta.class);
                qB.setParameter("origen", "Quito");
                qB.setFirstResult(pagina * 1);
                qB.setMaxResults(1);
                System.out.println("  --- Pagina " + (pagina + 1) + " ---");
                for (Ruta r : qB.getResultList()) {
                    System.out.println("  " + r.getOrigen() + "->" + r.getDestino() + " | " + r.getDistancia() + " km");
                }
            }

            // Consulta C: boletos de pasajeros cuyo nombre contiene "Ana", de la fecha mas reciente a la mas antigua (paginas de 2)
            System.out.println("\n[U3-C] Boletos de pasajeros con nombre LIKE 'Ana', ORDER BY fecha DESC (2 por pagina)");
            for (int pagina = 0; pagina < 2; pagina++) {
                TypedQuery<Boleto> qC = em.createQuery(
                        "SELECT b FROM Boleto b JOIN b.pasajero p WHERE p.nombre LIKE :nombre ORDER BY b.fecha DESC, b.id ASC", Boleto.class);
                qC.setParameter("nombre", "%Ana%");
                qC.setFirstResult(pagina * 2);
                qC.setMaxResults(2);
                System.out.println("  --- Pagina " + (pagina + 1) + " ---");
                imprimirBoletos(qC.getResultList());
            }
        }
    }

    // Operaciones diagrama 
    static List<Bus> consultarBusesPorConductor(EntityManager em, int idCond) {
        return em.createQuery("SELECT b FROM Bus b WHERE b.conductor.id = :idCond", Bus.class)
                .setParameter("idCond", idCond).getResultList();
    }

    static List<Boleto> consultarBoletosPorRuta(EntityManager em, int idRuta) {
        return em.createQuery("SELECT b FROM Boleto b WHERE b.ruta.id = :idRuta", Boleto.class)
                .setParameter("idRuta", idRuta).getResultList();
    }

    static List<Boleto> consultarBoletosPorPasajero(EntityManager em, int idPasajero) {
        return em.createQuery("SELECT b FROM Boleto b JOIN b.pasajero p WHERE p.id = :idPasajero", Boleto.class)
                .setParameter("idPasajero", idPasajero).getResultList();
    }

    //       Ciclo de vida 
    private static void cicloDeVida(EntityManagerFactory emf) {
        // NUEVA (transient): existe solo en Java, sin identidad en la BD
        Pasajero p = pasajero("0000000000", "Demo Ciclo");
        System.out.println("\n[CICLO] new      -> id: " + p.getId() + " (aun no existe en la BD)");

        // GESTIONADA (managed): persist la mete al contexto de persistencia
        EntityManager em1 = emf.createEntityManager();
        em1.getTransaction().begin();
        em1.persist(p);
        System.out.println("[CICLO] persist  -> gestionada: " + em1.contains(p) + " | id: " + p.getId());
        em1.getTransaction().commit();

        // SEPARADA (detached): al cerrar el EntityManager ya no se sincroniza
        em1.close();
        System.out.println("[CICLO] close    -> gestionada: false (separada)");
        p.setNombre("Demo Ciclo Modificado"); // este cambio la BD todavia no lo ve

        // merge en un EntityManager nuevo: vuelve a estar gestionada
        EntityManager em2 = emf.createEntityManager();
        em2.getTransaction().begin();
        Pasajero gestionada = em2.merge(p);
        System.out.println("[CICLO] merge    -> gestionada: " + em2.contains(gestionada));
        em2.getTransaction().commit(); // aqui se genera el UPDATE

        // ELIMINADA (removed): se marca y se borra al hacer commit
        em2.getTransaction().begin();
        em2.remove(gestionada);
        em2.getTransaction().commit();
        System.out.println("[CICLO] remove   -> gestionada: " + em2.contains(gestionada));
        em2.close();
    }

    //    Metodos auxiliares 
    private static void imprimirBoletos(List<Boleto> lista) {
        for (Boleto b : lista) {
            System.out.println("  Boleto " + b.getId() + " | " + b.getFecha() + " | asiento " + b.getAsiento()
                    + " | $" + b.getPrecio() + " | " + b.getRuta().getOrigen() + "->" + b.getRuta().getDestino()
                    + " | " + b.getPasajero().getNombre());
        }
    }

    private static Conductor conductor(String licencia, String nombre) {
        Conductor c = new Conductor();
        c.setLicencia(licencia);
        c.setNombre(nombre);
        return c;
    }

    private static Bus bus(String placa, int capacidad, Conductor conductor) {
        Bus b = new Bus();
        b.setPlaca(placa);
        b.setCapacidad(capacidad);
        b.setConductor(conductor);
        return b;
    }

    private static Pasajero pasajero(String cedula, String nombre) {
        Pasajero p = new Pasajero();
        p.setCedula(cedula);
        p.setNombre(nombre);
        return p;
    }

    private static Ruta ruta(String origen, String destino, double distancia) {
        Ruta r = new Ruta();
        r.setOrigen(origen);
        r.setDestino(destino);
        r.setDistancia(distancia);
        return r;
    }

    private static Boleto boleto(String fecha, int asiento, double precio, Ruta ruta, Pasajero pasajero) {
        Boleto b = new Boleto();
        b.setFecha(fecha);
        b.setAsiento(asiento);
        b.setPrecio(precio);
        b.setRuta(ruta);
        b.setPasajero(pasajero);
        return b;
    }
}