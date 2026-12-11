package grupo25.impltp.servicios;

import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ServicioAutenticacionLDAPMock implements ServicioAutenticacionLDAP {

    private static final Map<String, String> CREDENCIALES_VALIDAS = Map.of(
            "CONSULTOR", "1234"
    );

    @Override
    public Boolean autenticar(String usuario, String contrasenia) {
        if (usuario == null || contrasenia == null) {
            return false;
        }
        String claveEsperada = CREDENCIALES_VALIDAS.get(usuario);
        return claveEsperada != null && claveEsperada.equals(contrasenia);
    }
}
