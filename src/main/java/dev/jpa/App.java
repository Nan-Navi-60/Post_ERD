package dev.jpa;

/**
 * Hello world!
 *
 */
public class App
{
    public static void main( String[] args )
    {
        Comment 댓글1 = Comment.builder()
                .detail("좋은 글이네요!")
                .build();

        System.out.println("댓글1 = " + 댓글1);

        // 댓글에 게시글을 부여
        Post 게시글1 = Post.builder()
                .title("첫 번째 게시글")
                .content("게시글 내용입니다.")
                .build();

        // 객체지향에서 "댓글(Comment)은 하나의 게시글(Post)에 속해있음"
        댓글1.setPost(게시글1);

        // 댓글의 게시글 조회
        Post post = 댓글1.getPost();
        System.out.println("post = " + post);
        // 객체 지향 방식에서는 객체들 간의 연관 관계를 참조 연산자(dot, .기호)를 통해 확인할 수 있음
    }
}
