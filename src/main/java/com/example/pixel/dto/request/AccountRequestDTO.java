package com.example.pixel.dto.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AccountRequestDTO {
    private String email;
    private String username;
    private String password;
    private String permissions;
}
