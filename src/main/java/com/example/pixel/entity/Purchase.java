package com.example.pixel.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class Purchase {
    private Integer purchaseId;
    private Integer accountId;
    private Integer materialId;
    private LocalDateTime purchaseTime;

    private Account account;
    private Material material;
}
