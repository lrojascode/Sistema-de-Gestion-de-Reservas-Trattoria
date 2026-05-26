package cl.danoi.reservas.common.seeding;

import cl.danoi.reservas.auth.model.Rol;
import cl.danoi.reservas.auth.model.Usuario;
import cl.danoi.reservas.auth.repository.UsuarioRepository;
import cl.danoi.reservas.mesa.domain.Mesa;
import cl.danoi.reservas.mesa.domain.Zona;
import cl.danoi.reservas.mesa.domain.ZonaEnum;
import cl.danoi.reservas.mesa.repository.MesaRepository;
import cl.danoi.reservas.mesa.repository.ZonaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final ZonaRepository zonaRepository;
    private final MesaRepository mesaRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // 1. Sembrar Zonas
        if (zonaRepository.count() == 0) {
            zonaRepository.save(Zona.builder()
                    .nombre(ZonaEnum.COMEDOR_NONNA)
                    .descripcion("Comedor de la Nonna (Zona Historica de madera noble, requiere confirmacion staff)")
                    .capacidadTotal(6)
                    .build());
            zonaRepository.save(Zona.builder()
                    .nombre(ZonaEnum.SALON_PRINCIPAL)
                    .descripcion("Salon Principal (Zona de Arte rodeado de obras artisticas)")
                    .capacidadTotal(12)
                    .build());
            zonaRepository.save(Zona.builder()
                    .nombre(ZonaEnum.TERRAZA_EMPORIO)
                    .descripcion("Terraza y Emporio (Zona Exterior conectada al Emporio)")
                    .capacidadTotal(8)
                    .build());
        }

        // 2. Sembrar Mesas
        if (mesaRepository.count() == 0) {
            Zona nonna = zonaRepository.findByNombre(ZonaEnum.COMEDOR_NONNA).orElseThrow();
            Zona salon = zonaRepository.findByNombre(ZonaEnum.SALON_PRINCIPAL).orElseThrow();
            Zona terraza = zonaRepository.findByNombre(ZonaEnum.TERRAZA_EMPORIO).orElseThrow();

            // Comedor de la Nonna (Mesas 1 a 6)
            mesaRepository.save(Mesa.builder().numeroMesa(1).capacidad(2).zona(nonna).activa(true).build());
            mesaRepository.save(Mesa.builder().numeroMesa(2).capacidad(2).zona(nonna).activa(true).build());
            mesaRepository.save(Mesa.builder().numeroMesa(3).capacidad(4).zona(nonna).activa(true).build());
            mesaRepository.save(Mesa.builder().numeroMesa(4).capacidad(4).zona(nonna).activa(true).build());
            mesaRepository.save(Mesa.builder().numeroMesa(5).capacidad(6).zona(nonna).activa(true).build());
            mesaRepository.save(Mesa.builder().numeroMesa(6).capacidad(6).zona(nonna).activa(true).build());

            // Salon Principal (Mesas 7 a 18)
            for (int i = 7; i <= 12; i++) {
                mesaRepository.save(Mesa.builder().numeroMesa(i).capacidad(2).zona(salon).activa(true).build());
            }
            for (int i = 13; i <= 16; i++) {
                mesaRepository.save(Mesa.builder().numeroMesa(i).capacidad(4).zona(salon).activa(true).build());
            }
            for (int i = 17; i <= 18; i++) {
                mesaRepository.save(Mesa.builder().numeroMesa(i).capacidad(6).zona(salon).activa(true).build());
            }

            // Terraza y Emporio (Mesas 19 a 26)
            for (int i = 19; i <= 22; i++) {
                mesaRepository.save(Mesa.builder().numeroMesa(i).capacidad(2).zona(terraza).activa(true).build());
            }
            for (int i = 23; i <= 26; i++) {
                mesaRepository.save(Mesa.builder().numeroMesa(i).capacidad(4).zona(terraza).activa(true).build());
            }
        }

        // 3. Sembrar/Actualizar Usuarios
        updateOrCreateUser("admin@danoi.cl", "Administrador Da Noi", "admin123", Rol.ADMIN);
        updateOrCreateUser("recepcion@danoi.cl", "Recepcionista Da Noi", "recepcion123", Rol.RECEPCIONISTA);
        updateOrCreateUser("admin1@danoi.cl", "Administrador Secundario", "admin1234", Rol.ADMIN);
    }

    private void updateOrCreateUser(String email, String nombre, String password, Rol rol) {
        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);
        if (usuario == null) {
            usuarioRepository.save(Usuario.builder()
                    .nombre(nombre)
                    .email(email)
                    .password(passwordEncoder.encode(password))
                    .rol(rol)
                    .build());
        } else {
            usuario.setPassword(passwordEncoder.encode(password));
            usuario.setNombre(nombre);
            usuario.setRol(rol);
            usuarioRepository.save(usuario);
        }
    }
}

