package com.example.pixel.entity;


import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;


@Getter
@Setter
@ToString
public class Audit {
    private Integer auditId;
    private Integer materialId;
    private Integer auditorId;
    private String status;
    private LocalDateTime auditTime;

    private Material material;
    private Account auditor;
}
