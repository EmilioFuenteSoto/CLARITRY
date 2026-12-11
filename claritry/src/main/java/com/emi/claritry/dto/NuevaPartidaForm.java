package com.emi.claritry.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class NuevaPartidaForm {

    @NotBlank(message = "Indica un alias")
    @Size(max = 40, message = "Máximo 40 caracteres")
    private String alias;

    @NotNull(message = "Elige uno de tus mazos")
    private Long mazoId;

    @NotNull(message = "Elige el tipo de partida")
    private Integer numRondas = 5;
}