package com.projeto.usuarios.service;

import com.projeto.usuarios.dto.ChangePasswordRequest;
import com.projeto.usuarios.dto.UpdateUsuarioRequest;
import com.projeto.usuarios.dto.UsuarioResponse;
import com.projeto.usuarios.entity.Usuario;
import com.projeto.usuarios.exception.BusinessException;
import com.projeto.usuarios.exception.ResourceNotFoundException;
import com.projeto.usuarios.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioMapper usuarioMapper;

    public List<UsuarioResponse> listarTodos() {
        return usuarioRepository.findAll().stream()
                .map(usuarioMapper::toResponse)
                .toList();
    }

    public UsuarioResponse buscarPorId(Long id) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado com id: " + id));
        return usuarioMapper.toResponse(u);
    }

    public UsuarioResponse buscarUsuarioAtual() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Usuario u = usuarioRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario autenticado nao encontrado"));
        return usuarioMapper.toResponse(u);
    }

    @Transactional
    public UsuarioResponse atualizar(Long id, UpdateUsuarioRequest request) {
        Usuario existente = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado com id: " + id));

        // valida email se mudou
        if (!existente.getEmail().equals(request.getEmail())
                && usuarioRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email ja esta em uso");
        }

        existente.setNome(request.getNome());
        existente.setEmail(request.getEmail());
        existente.setTelefone(request.getTelefone());

        return usuarioMapper.toResponse(usuarioRepository.save(existente));
    }

    @Transactional
    public void alterarSenha(Long id, ChangePasswordRequest request) {
        Usuario u = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado com id: " + id));

        if (!passwordEncoder.matches(request.getSenhaAtual(), u.getPassword())) {
            throw new BusinessException("Senha atual incorreta");
        }

        u.setPassword(passwordEncoder.encode(request.getNovaSenha()));
        usuarioRepository.save(u);
    }

    @Transactional
    public void deletar(Long id) {
        if (!usuarioRepository.existsById(id)) {
            throw new ResourceNotFoundException("Usuario nao encontrado com id: " + id);
        }
        usuarioRepository.deleteById(id);
    }
}
