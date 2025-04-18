package com.example.pixel.entity;


import com.fasterxml.jackson.annotation.JsonIgnore;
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
    @JsonIgnore
    private String password;
    private String permissions;
}
