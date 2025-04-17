package com.example.pixel.dto.response;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AccountLoginResponseDTO {
    private Integer accountId;
    private String email;
    private String username;
    private String permissions;

    public AccountLoginResponseDTO(Integer accountId, String email, String username, String permissions) {
        this.accountId = accountId;
        this.email = email;
        this.username = username;
        this.permissions = permissions;
    }
}
