package com.example.pixel.dto.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class AccountLoginRequestDTO {
    private String email;
    private String password;
}
