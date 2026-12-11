package com.emi.claritry.dto;

import org.springframework.web.multipart.MultipartFile;

import com.emi.claritry.entities.Tipo;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

// DTO de FORMULARIO: solo los campos que el usuario puede escribir.
// - No tiene id ni codigo: nadie puede colar un id en el POST para machacar otra carta.
// - Las validaciones de formulario viven aquí (Bean Validation); las que necesitan
//   la base de datos (nombre duplicado) se hacen en el controlador con rejectValue.
@Data
public class CartaForm {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 60, message = "Máximo 60 caracteres")
    private String nombre;

    @NotNull(message = "Elige un tipo")
    private Tipo tipo;

    @NotNull(message = "El valor es obligatorio")
    @Min(value = 1, message = "El valor debe estar entre 1 y 10")
    @Max(value = 10, message = "El valor debe estar entre 1 y 10")
    private Integer valor;

    // Opcional. De momento el servicio lo ignora (siguiente paso: ImagenService).
    private MultipartFile imagenArchivo;
}
