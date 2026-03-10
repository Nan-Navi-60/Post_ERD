package dev.jpa.dto;

// DTO 클래스

import dev.jpa.Post;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

import java.util.List;
import java.util.stream.Collectors;

// manager.find를 통해 조회된 결과인 Post라는 엔티티(@Entity)의 결과 데이터를
// 임시로 담아두는 역할
@Getter
@AllArgsConstructor
@ToString
public class PostData {
    private int id;
    private String title;
    private String content;
    private List<CommentData> comments;

    // Entity -> DTO 변환 메서드
    public static PostData from(Post post) {
        List<CommentData> commentDataList = post.getComments().stream()
            .map(comment -> CommentData.from(comment))
            .collect(Collectors.toList());
        
        return new PostData(
            post.getId(),
            post.getTitle(),
            post.getContent(),
            commentDataList
        );
    }
}
