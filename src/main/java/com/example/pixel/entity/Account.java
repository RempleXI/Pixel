package com.example.pixel.entity;


import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Account {
    private Integer accountId;
    private String email;
    private String username;
    private String password;
    private String permissions;
}
