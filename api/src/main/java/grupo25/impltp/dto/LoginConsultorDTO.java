package grupo25.impltp.dto;

import grupo25.impltp.gestores.GestorAutenticacion;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Credenciales del consultor (CU001, pasos 4 y 5). Los máximos son los que define el LDAP.
 */
public record LoginConsultorDTO(
        @NotBlank(message = "El usuario es obligatorio")
        @Size(max = GestorAutenticacion.MAX_USUARIO, message = "El usuario admite hasta 15 caracteres")
        String usuario,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(max = GestorAutenticacion.MAX_CONTRASENIA, message = "La contraseña admite hasta 20 caracteres")
        String contrasenia) {
}
