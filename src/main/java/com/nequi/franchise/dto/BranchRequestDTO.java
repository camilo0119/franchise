package com.nequi.franchise.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BranchRequestDTO {

    @NotBlank(message = "El nombre de la sucursal es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    private String name;

    @Size(max = 500, message = "La direccion no puede exceder 500 caracteres")
    private String address;

    @Size(max = 20, message = "El telefono no puede exceder 20 caracteres")
    private String phoneNumber;

    @NotNull(message = "El ID de la franquicia es obligatorio")
    private Long franchiseId;
}
