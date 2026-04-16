package com.sleep.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user_audio_favorite")
public class UserAudioFavorite {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long audioId;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
