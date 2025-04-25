package com.example.pixel.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class Material {
    private Integer materialId;
    private String title;
    private Integer authorId;
    private String description;
    private LocalDateTime uploadTime;
    private Long fileSize;
    private Integer categoryId;
    @Setter
    @Getter
    private byte[] file; // 文件内容

    private Account account;
    private MaterialCategory materialCategory;


}
