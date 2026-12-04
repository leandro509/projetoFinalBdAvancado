package com.leandro.projeto_petshop_web.dto;

import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TokenResponseDto {
    private String token;
    private long expires_in;
}
