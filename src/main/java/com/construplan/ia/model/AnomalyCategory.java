package com.construplan.ia.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AnomalyCategory {
    SALIDA_OLVIDADA("Salida olvidada"),
    JORNADA_ATIPICA("Jornada atípica"),
    MARCACION_REPETITIVA("Marcaciones idénticas repetitivas"),
    INCOHERENCIA_PRODUCCION("Incoherencia horas vs. producción"),
    PICO_HORAS_EXTRA("Pico anómalo de horas extra"),
    DESCUENTO_ANOMALO("Descuento elevado en planilla");

    private final String displayName;
}
