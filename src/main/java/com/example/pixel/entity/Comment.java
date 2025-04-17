package com.example.pixel.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class Comment {
    private Integer commentId;
    private Integer materialId;
    private Integer accountId;
    private String content;
    private LocalDateTime commentTime;

    private Material material;
    private Account account;
}
