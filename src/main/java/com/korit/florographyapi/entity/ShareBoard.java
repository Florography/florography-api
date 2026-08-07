package com.korit.florographyapi.entity;


import com.korit.florographyapi.shareboard.dto.ShareBoardResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShareBoard {
    private Long id;                 //게시글 id
    private String userId;             // 유저 id
    private short typeId;            // 한마디, 정원 분리
    private String body;             // 내용
    private Long like;               // 좋아요 수
    private LocalDateTime createdAt;  // 생성 날짜
    private String gardenImg;         //정원 사진

    public ShareBoardResponse toResponse() {
        return ShareBoardResponse.builder()
                .id(id)
                .userId(userId)
                .typeId(typeId)
                .body(body)
                .like(like)
                .createdAt(createdAt)
                .gardenImg(gardenImg)
                .build();
    }
}
