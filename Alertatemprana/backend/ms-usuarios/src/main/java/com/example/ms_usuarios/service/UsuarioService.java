package com.example.ms_usuarios.service;

import com.example.ms_usuarios.model.Usuario;
import com.example.ms_usuarios.model.RolUsuario;
import com.example.ms_usuarios.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    private final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

    public Usuario registrar(Usuario usuario) {

        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El correo ya está registrado"
            );
        }

        usuario.setId(null);
        usuario.setRol(RolUsuario.ADMINISTRADOR);
        usuario.setPassword(encoder.encode(usuario.getPassword()));

        return usuarioRepository.save(usuario);
    }

    public Usuario login(String email, String password) {

        if (email == null || email.isBlank()
                || password == null || password.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe ingresar correo y contraseña"
            );
        }

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Credenciales inválidas"
                ));

        if (!encoder.matches(password, usuario.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Credenciales inválidas"
            );
        }

        return usuario;
    }

    public Usuario actualizarPerfil(
            String email,
            String password,
            String nombre) {

        Usuario usuario = login(email, password);

        if (nombre == null || nombre.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El nombre no puede estar vacío"
            );
        }

        usuario.setNombre(nombre);

        return usuarioRepository.save(usuario);
    }

    public void cambiarPassword(
            String email,
            String passwordActual,
            String nuevaPassword) {

        Usuario usuario = login(email, passwordActual);

        if (nuevaPassword == null
                || nuevaPassword.isBlank()
                || nuevaPassword.length() < 8) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La contraseña debe tener al menos 8 caracteres"
            );
        }

        if (encoder.matches(nuevaPassword, usuario.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La nueva contraseña debe ser diferente"
            );
        }

        usuario.setPassword(encoder.encode(nuevaPassword));

        usuarioRepository.save(usuario);
    }
}