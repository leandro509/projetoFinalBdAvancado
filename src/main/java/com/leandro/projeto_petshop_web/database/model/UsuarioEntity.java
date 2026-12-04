package com.leandro.projeto_petshop_web.database.model;


import lombok.*;
import org.jspecify.annotations.Nullable;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.ReadOnlyProperty;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.DocumentReference;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.*;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "usuarios")
public class UsuarioEntity implements UserDetails {

    @Id
    private Long usuarioId;
    private String nome;
    @Indexed(unique = true)
    private String email;
    private String senha;
    @Field("numero_telefone")
    private String numeroTelefone;

    // Lado inverso: pets cujo campo "usuario" aponta para este usuário
    @ReadOnlyProperty
    @DocumentReference(lookup = "{ 'usuario' : ?#{#self._id} }", lazy = true)
    private Set<PetEntity> pets = new HashSet<>();

    // Guarda a lista de ids das roles: { roles: [1] } (substitui a tabela usuario_roles)
    @DocumentReference
    private Set<RolesEntity> roles = new HashSet<>();

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles;
    }

    @Override
    public @Nullable String getPassword() {
        return senha;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return UserDetails.super.isAccountNonExpired();
    }

    @Override
    public boolean isAccountNonLocked() {
        return UserDetails.super.isAccountNonLocked();
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return UserDetails.super.isCredentialsNonExpired();
    }

    @Override
    public boolean isEnabled() {
        return UserDetails.super.isEnabled();
    }

}
