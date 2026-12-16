package com.example.ms_usuarios.controller;

import com.example.ms_usuarios.model.Usuario;
import com.example.ms_usuarios.service.UsuarioService;
import com.example.ms_usuarios.service.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final JwtService jwtService;

    @PostMapping("/registro")
    public ResponseEntity<Map<String, Object>> registrar(
            @Valid @RequestBody Usuario usuario) {

        Usuario registrado = usuarioService.registrar(usuario);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(respuestaUsuario(registrado));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @RequestBody Map<String, String> datos) {

        Usuario usuario = usuarioService.login(
                datos.get("email"),
                datos.get("password")
        );

        String token = jwtService.generarToken(usuario);

        return ResponseEntity.ok(
                Map.of(
                        "id", usuario.getId(),
                        "nombre", usuario.getNombre(),
                        "email", usuario.getEmail(),
                        "rol", usuario.getRol(),
                        "token", token
                )
        );
    }

    @PutMapping("/perfil")
    public ResponseEntity<Map<String, Object>> actualizarPerfil(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody Map<String, String> datos) {

        Usuario usuario = usuarioService.actualizarPerfil(
                jwt.getSubject(),
                datos.get("password"),
                datos.get("nombre")
        );

        return ResponseEntity.ok(respuestaUsuario(usuario));
    }

    @PutMapping("/recuperar")
    public ResponseEntity<Map<String, String>> recuperarPassword(
            @AuthenticationPrincipal Jwt jwt,
            @RequestBody Map<String, String> datos) {

        usuarioService.cambiarPassword(
                jwt.getSubject(),
                datos.get("passwordActual"),
                datos.get("nuevaPassword")
        );

        return ResponseEntity.ok(
                Map.of("mensaje", "Contraseña actualizada")
        );
    }

    private Map<String, Object> respuestaUsuario(Usuario usuario) {
        return Map.of(
                "id", usuario.getId(),
                "nombre", usuario.getNombre(),
                "email", usuario.getEmail(),
                "rol", usuario.getRol()
        );
    }
}