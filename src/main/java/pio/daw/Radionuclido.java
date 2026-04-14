package pio.daw;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class Radionuclido {

    // ── Atributos ─────────────────────────────────────────────────────────────

    private String id;
    private String isotopo;
    private Double masa;
    private Double actividadEspecificaInicial;
    private LocalDateTime fechaEntrega;

    // ── Constructor ───────────────────────────────────────────────────────────

    public Radionuclido(String id, String isotopo, Double actividadEspecificaInicial,
                        Double masa, LocalDateTime fechaEntrega) {
        this.id = id;
        this.isotopo = isotopo;
        this.actividadEspecificaInicial = actividadEspecificaInicial;
        this.masa = masa;
        this.fechaEntrega = fechaEntrega;
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String getId() { return id; }
    public String getIsotopo() { return isotopo; }
    public Double getMasa() { return masa; }
    public Double getActividadEspecificaInicial() { return actividadEspecificaInicial; }
    public LocalDateTime getFechaEntrega() { return fechaEntrega; }

    // Tarea 1 — actividad total inicial (Bq)
    public double getActividadInicial() {
        return actividadEspecificaInicial * masa;
    }

    // ── Tarea 2 — Actividad en una fecha concreta ─────────────────────────────

    public double actividad(LocalDateTime fecha) {
        double semivida = Utilidades.semividas.get(isotopo);
        double lambda = Math.log(2) / semivida;
        long t = ChronoUnit.SECONDS.between(fechaEntrega, fecha);
        return getActividadInicial() * Math.exp(-lambda * t);
    }

    // ── Tarea 3 — Fracción de actividad restante (0..1) ───────────────────────

    public double porcentajeActividad(LocalDateTime fecha) {
        return actividad(fecha) / getActividadInicial();
    }

    // ── Tarea 4 — Fecha en que la actividad baja al 10% ──────────────────────

    public LocalDateTime getFechaSegura() {
        double semivida = Utilidades.semividas.get(isotopo);

        // Paso 1: buscar tMax tal que porcentajeActividad < 0.1
        double tMax = semivida;
        while (porcentajeActividad(fechaEntrega.plusSeconds((long) tMax)) >= 0.1) {
            tMax *= 2;
        }

        // Paso 2: bisección para encontrar el instante exacto
        double tSeg = Utilidades.biseccion(
            t -> porcentajeActividad(fechaEntrega.plusSeconds((long) t)),
            0.1,
            0,
            tMax
        );

        // Paso 3: convertir segundos a fecha
        return fechaEntrega.plusSeconds((long) tSeg);
    }

    // ── Tarea 5 — Coste de refrigeración ─────────────────────────────────────

    public double getCosteRefrigeracion() {
        LocalDateTime fechaSegura = getFechaSegura();
        double tSeg = ChronoUnit.SECONDS.between(fechaEntrega, fechaSegura);
        double eDesintegracion = Utilidades.energias.get(isotopo);

        // 5a+5b: potencia eléctrica en función del tiempo (vatios)
        FuncionUnivariable pEle = t ->
            actividad(fechaEntrega.plusSeconds((long) t)) * eDesintegracion / 4.0;

        // 5c: energía total en Julios
        double eGastada = Utilidades.integrar(pEle, 0, tSeg);

        // 5d: conversión a euros (1 kWh = 3.600.000 J, precio 1 €/kWh)
        return eGastada / 3_600_000.0;
    }

    // ── Tarea 6 — Bloque de factura en texto ─────────────────────────────────

    public String toFactura() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
        LocalDateTime fechaSegura = getFechaSegura();
        double coste = getCosteRefrigeracion();

        return String.format(
            "========================================%n" +
            "FACTURA DE REFRIGERACIÓN — RESIDUO #%s%n" +
            "========================================%n" +
            "Isótopo           : %s%n" +
            "Masa              : %.1f kg%n" +
            "Fecha de entrega  : %s%n" +
            "Fecha segura      : %s%n" +
            "Coste total       : %.2f €%n" +
            "----------------------------------------%n",
            id, isotopo, masa,
            fechaEntrega.format(fmt),
            fechaSegura.format(fmt),
            coste
        );
    }
}
