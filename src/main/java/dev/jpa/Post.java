package dev.jpa;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

// 게시글 클래스
// 하나의 게시글은 여러 개의 댓글을 가질 수 있음
@Getter
@Setter
@Builder
// @ToString
@NoArgsConstructor
@AllArgsConstructor
@Entity // 데이터 베이스 테이블
public class Post {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String title;
    private String content;

    @Builder.Default
    @OneToMany(mappedBy = "post", cascade = CascadeType.REMOVE)
    private List<Comment> comments = new ArrayList<>();
}
