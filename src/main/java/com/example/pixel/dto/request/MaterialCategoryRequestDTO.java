package com.example.pixel.dto.request;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class MaterialCategoryRequestDTO {
    private String categoryName;
    private String tags;
}
