package cl.duoc.rinconsur.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EventoRequest(
        @NotBlank @Size(max = 80) String tipo,
        @NotBlank @Size(max = 500) String detalle
) {}
