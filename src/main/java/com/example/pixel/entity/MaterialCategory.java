package com.example.pixel.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class MaterialCategory {
    private Integer categoryId;
    private String categoryName;
    private String tags;
}
