package com.projeto.usuarios.service;

import com.projeto.usuarios.dto.UsuarioResponse;
import com.projeto.usuarios.entity.Usuario;
import org.springframework.stereotype.Component;

@Component
public class UsuarioMapper {

    public UsuarioResponse toResponse(Usuario u) {
        return UsuarioResponse.builder()
                .id(u.getId())
                .username(u.getUsername())
                .nome(u.getNome())
                .email(u.getEmail())
                .telefone(u.getTelefone())
                .roles(u.getRoles())
                .createdAt(u.getCreatedAt())
                .updatedAt(u.getUpdatedAt())
                .build();
    }
}
