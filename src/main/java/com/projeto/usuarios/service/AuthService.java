package com.projeto.usuarios.service;

import com.projeto.usuarios.dto.AuthResponse;
import com.projeto.usuarios.dto.LoginRequest;
import com.projeto.usuarios.dto.RegisterRequest;
import com.projeto.usuarios.entity.Role;
import com.projeto.usuarios.entity.Usuario;
import com.projeto.usuarios.exception.BusinessException;
import com.projeto.usuarios.repository.UsuarioRepository;
import com.projeto.usuarios.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UsuarioMapper usuarioMapper;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // valida unicidade
        if (usuarioRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("Username ja esta em uso");
        }
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email ja esta em uso");
        }

        Usuario usuario = Usuario.builder()
                .username(request.getUsername())
                .nome(request.getNome())
                .email(request.getEmail())
                .telefone(request.getTelefone())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(Set.of(Role.ROLE_USER))
                .build();

        usuario = usuarioRepository.save(usuario);

        String token = jwtService.generateToken(usuario);

        return AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .expiresIn(jwtService.getJwtExpiration())
                .usuario(usuarioMapper.toResponse(usuario))
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        // Spring valida a senha aqui (lanca BadCredentialsException se errada)
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        // permite login por username OU email
        Usuario usuario = usuarioRepository.findByUsername(request.getUsername())
                .or(() -> usuarioRepository.findByEmail(request.getUsername()))
                .orElseThrow(() -> new BusinessException("Usuario nao encontrado"));

        String token = jwtService.generateToken(usuario);

        return AuthResponse.builder()
                .token(token)
                .type("Bearer")
                .expiresIn(jwtService.getJwtExpiration())
                .usuario(usuarioMapper.toResponse(usuario))
                .build();
    }
}
