package com.emi.claritry.dto;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data 
public class MazoForm {
    @NotBlank(message = "El nombre no puede estar vacío")
    @Size(max = 60, message = "El nombre no puede tener más de 60 carácteres")
    private String nombre;

    private List<Long> cartasIds = new ArrayList<>();
}
