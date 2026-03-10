package dev.jpa;

import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder // 빌더(Builder) 패턴(객체 생성 패턴)
// @ToString
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private String detail;

    @ManyToOne
    // (fetch = FetchType.LAZY) // N+1발생 원인
    // 외래키 매핑할 때 사용
    private Post post;

    // 연관관계 편의 메서드
    public void setPost(Post post) {
        // 새로운 게시글 설정
        this.post = post;
        
        // 양방향 관계 설정
        if (post != null && !post.getComments().contains(this)) {
            post.getComments().add(this);
        }
    }

}
