package com.example.pixel.dto.response;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class MaterialCategoryResponseDTO {
    private Integer categoryId;
    private String categoryName;
    private String tags;
}
