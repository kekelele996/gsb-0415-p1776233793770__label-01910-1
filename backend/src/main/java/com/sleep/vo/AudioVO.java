package com.sleep.vo;

import lombok.Data;

@Data
public class AudioVO {
    private Long id;
    private Long categoryId;
    private String name;
    private String description;
    private String coverUrl;
    private String audioUrl;
    private Integer duration;
    private Integer playCount;
    private Boolean favorited;
}
