package com.example.pixel.dto.response;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AccountResponseDTO {
    private Integer accountId;
    private String email;
    private String username;
    private String permissions;
}
