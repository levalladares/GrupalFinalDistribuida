package com.programacion.distribuida;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Persona {
    private String name;
    private LocalDateTime hechaHora;
}
