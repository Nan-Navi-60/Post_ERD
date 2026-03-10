package dev.jpa.dto;

import dev.jpa.Comment;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@AllArgsConstructor
@ToString
public class CommentData {
    private int id;
    private String detail;
    private int postId;

    // Entity -> DTO 변환 메서드
    public static CommentData from(Comment comment) {
        return new CommentData(
            comment.getId(),
            comment.getDetail(),
            comment.getPost() != null ? comment.getPost().getId() : 0
        );
    }
}
