package cl.danoi.reservas.auth.controller;

import cl.danoi.reservas.auth.config.JwtUtils;
import cl.danoi.reservas.auth.model.JwtResponseDTO;
import cl.danoi.reservas.auth.model.LoginRequestDTO;
import cl.danoi.reservas.auth.model.RegistroRequestDTO;
import cl.danoi.reservas.auth.model.Usuario;
import cl.danoi.reservas.auth.repository.UsuarioRepository;
import cl.danoi.reservas.auth.service.UserDetailsImpl;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticacion", description = "Endpoints para inicio de sesion y registro de personal")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion", description = "Permite a los miembros del personal autenticarse para recibir un token JWT.")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequestDTO loginRequest) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        String rol = userDetails.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");

        return ResponseEntity.ok(new JwtResponseDTO(
                jwt,
                userDetails.getId(),
                userDetails.getNombre(),
                userDetails.getUsername(),
                rol));
    }

    @PostMapping("/register")
    @Operation(summary = "Registrar nuevo personal", description = "Permite a un administrador crear nuevos usuarios en el sistema (ADMIN o RECEPCIONISTA).")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegistroRequestDTO signUpRequest) {
        if (usuarioRepository.existsByEmail(signUpRequest.getEmail())) {
            Map<String, String> response = new HashMap<>();
            response.put("error", "El email ya esta registrado en el sistema.");
            return ResponseEntity.badRequest().body(response);
        }

        Usuario user = Usuario.builder()
                .nombre(signUpRequest.getNombre())
                .email(signUpRequest.getEmail())
                .password(passwordEncoder.encode(signUpRequest.getPassword()))
                .rol(signUpRequest.getRol())
                .build();

        usuarioRepository.save(user);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Usuario registrado exitosamente con rol: " + signUpRequest.getRol().name());
        return ResponseEntity.ok(response);
    }
}
