package com.korit.florographyapi.comment.service;

import com.korit.florographyapi.comment.dto.CommentCreateRequest;
import com.korit.florographyapi.comment.dto.CommentModifyRequest;
import com.korit.florographyapi.comment.dto.CommentResponse;
import com.korit.florographyapi.comment.mapper.CommentMapper;
import com.korit.florographyapi.dto.CreateResponse;
import com.korit.florographyapi.entity.Comment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentMapper commentMapper;

    @Transactional
    public CreateResponse create(CommentCreateRequest dto) {
        Comment comment = dto.toComment();
        commentMapper.insert(comment);
        return CreateResponse.builder()
                .domainName("comment")
                .createdIds(List.of(comment.getId()))
                .build();
    }

    public List<CommentResponse> getSelectByBoardId(Long boardId) {
        return commentMapper.selectByBoardId(boardId).stream().map(Comment::toResponse).toList();
    }

    public void modify(CommentModifyRequest dto) {
        commentMapper.update(dto.toComment());
    }

    public void delete(Long boardId, String userId, Long id ) {commentMapper.delete(boardId,userId, id);}
}
