package grupo25.impltp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Datos de ingreso del candidato (CU001, flujo alternativo 3.A.1): tipo y número de documento
 * y la clave de ingreso de 8 caracteres que recibió para su cuestionario.
 */
public record LoginCandidatoDTO(
        @NotBlank(message = "El tipo de documento es obligatorio")
        @Size(max = 10, message = "El tipo de documento es inválido")
        String tipoDocumento,

        @NotBlank(message = "El número de documento es obligatorio")
        @Size(max = 20, message = "El número de documento admite hasta 20 caracteres")
        String nroDocumento,

        @NotBlank(message = "La clave es obligatoria")
        @Size(max = 20, message = "La clave es inválida")
        String clave) {
}
