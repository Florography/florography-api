package com.korit.florographyapi.shareboard.dto;

import com.korit.florographyapi.entity.ShareBoard;
import lombok.Data;
import tools.jackson.databind.annotation.JsonSerialize;
import tools.jackson.databind.ser.std.ToStringSerializer;

import java.time.LocalDateTime;

@Data
public class ShareBoardCreateRequest {
    @JsonSerialize(using = ToStringSerializer.class)
    private String userId;
    private short typeId;
    private String body;
    private Long like;
    private String gardenImg;

    public ShareBoard toShareBoard() {
        return ShareBoard.builder()
                .userId(userId)
                .typeId(typeId)
                .body(body)
                .like(like)
                .createdAt(LocalDateTime.now())
                .gardenImg(gardenImg)
                .build();
    }
}
