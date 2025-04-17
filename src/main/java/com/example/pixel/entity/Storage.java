package com.example.pixel.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class Storage {
    private Integer storageId;
    private Integer materialId;
    private Integer categoryId;
    private String storagePath;

    private Material material;
    private MaterialCategory materialCategory;
}
