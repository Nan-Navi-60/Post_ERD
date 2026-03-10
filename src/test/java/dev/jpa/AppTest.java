package dev.jpa;

import dev.jpa.dto.PostData;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AppTest {

    EntityManagerFactory factory;
    EntityManager manager;
    EntityTransaction transaction;

    @BeforeEach
    void setUp() {
        factory = Persistence.createEntityManagerFactory("post-jpa");
        manager = factory.createEntityManager();
        transaction = manager.getTransaction();
    }

    @Test
    @DisplayName("게시물에 댓글이 정상적으로 생성된다")
    void testCreateCommentOnPost() {
        transaction.begin();

        // 게시글 생성
        Post post = Post.builder()
                .title("테스트 게시글")
                .content("게시글 내용입니다.")
                .build();
        manager.persist(post);

        // 댓글 생성 및 게시글에 연결
        Comment comment1 = Comment.builder()
                .detail("첫 번째 댓글입니다.")
                .build();
        comment1.setPost(post);

        Comment comment2 = Comment.builder()
                .detail("두 번째 댓글입니다.")
                .build();
        comment2.setPost(post);

        manager.persist(comment1);
        manager.persist(comment2);

        transaction.commit();

        // 검증: 게시글에 댓글이 정상적으로 연결되었는지 확인
        manager.clear(); // 영속성 컨텍스트 초기화
        Post foundPost = manager.find(Post.class, post.getId());

        assertNotNull(foundPost);
        assertEquals(2, foundPost.getComments().size());
        assertEquals("첫 번째 댓글입니다.", foundPost.getComments().get(0).getDetail());
        assertEquals("두 번째 댓글입니다.", foundPost.getComments().get(1).getDetail());

        System.out.println("게시글 제목: " + foundPost.getTitle());
        System.out.println("댓글 개수: " + foundPost.getComments().size());
    }

    @Test
    @DisplayName("게시글 id에 관련된 모든 댓글을 조회할 수 있다")
    void testFindAllCommentsByPostId() {
        // 검증: 특정 게시글의 모든 댓글 조회
        manager.clear();
        Post foundPost = manager.find(Post.class, 9);
        List<Comment> comments = foundPost.getComments();

        System.out.println("=== 게시글 ID " + foundPost.getId() + "의 모든 댓글 ===");
        for (Comment comment : comments) {
            System.out.println("댓글 ID: " + comment.getId() + ", 내용: " + comment.getDetail());
        }
    }

    @Test
    @DisplayName("게시글을 삭제할 때 댓글이 정상적으로 삭제된다")
    void testDeletePostWithComments() {
        transaction.begin();

        // 게시글 생성
        Post post = Post.builder()
                .title("삭제될 게시글")
                .content("댓글과 함께 삭제됩니다.")
                .build();
        manager.persist(post);

        // 댓글 생성
        Comment comment1 = Comment.builder().detail("삭제될 댓글 1").build();
        Comment comment2 = Comment.builder().detail("삭제될 댓글 2").build();

        comment1.setPost(post);
        comment2.setPost(post);

        manager.persist(comment1);
        manager.persist(comment2);

        int postId = post.getId();
        int comment1Id = comment1.getId();
        int comment2Id = comment2.getId();

        transaction.commit();

        // 게시글 삭제
        transaction.begin();
        Post postToDelete = manager.find(Post.class, postId);
        assertNotNull(postToDelete);
        assertEquals(2, postToDelete.getComments().size());

        manager.remove(postToDelete);
        transaction.commit();

        // 검증: 게시글과 댓글이 모두 삭제되었는지 확인
        manager.clear();
        Post deletedPost = manager.find(Post.class, postId);
        Comment deletedComment1 = manager.find(Comment.class, comment1Id);
        Comment deletedComment2 = manager.find(Comment.class, comment2Id);

        assertNull(deletedPost, "게시글이 삭제되어야 합니다.");
        assertNull(deletedComment1, "댓글1이 삭제되어야 합니다.");
        assertNull(deletedComment2, "댓글2가 삭제되어야 합니다.");

        System.out.println("게시글과 모든 댓글이 정상적으로 삭제되었습니다.");
    }

    @Test
    @DisplayName("게시글 리스트를 id 역순으로 조회한다")
    void testFindPostListOrderByIdDesc() {
        transaction.begin();

        // 여러 게시글 생성
        Post post1 = Post.builder()
                .title("첫 번째 게시글")
                .content("내용 1")
                .build();
        Post post2 = Post.builder()
                .title("두 번째 게시글")
                .content("내용 2")
                .build();
        Post post3 = Post.builder()
                .title("세 번째 게시글")
                .content("내용 3")
                .build();

        manager.persist(post1);
        manager.persist(post2);
        manager.persist(post3);

        transaction.commit();

        // JPQL을 사용하여 id 역순으로 조회
        List<Post> posts = manager.createQuery(
                        "SELECT p FROM Post p ORDER BY p.id DESC", Post.class)
                .getResultList();

        assertNotNull(posts);
        assertTrue(posts.size() >= 3);

        System.out.println("=== 게시글 리스트 (ID 역순) ===");
        for (Post post : posts) {
            System.out.println("ID: " + post.getId() +
                    ", 제목: " + post.getTitle() +
                    ", 내용: " + post.getContent());
        }

        // 검증: 첫 번째 게시글의 ID가 두 번째 게시글의 ID보다 크거나 같아야 함
        if (posts.size() >= 2) {
            assertTrue(posts.get(0).getId() >= posts.get(1).getId(),
                    "ID가 역순으로 정렬되어야 합니다.");
        }
    }

    @Test
    @DisplayName("게시글 리스트를 id 역순으로 조회하고 각 게시글의 댓글도 함께 조회한다")
    void testFindPostListWithCommentsOrderByIdDesc() {
        transaction.begin();

        // 게시글과 댓글 생성
        Post post1 = Post.builder()
                .title("게시글 1")
                .content("내용 1")
                .build();
        manager.persist(post1);

        Comment comment1_1 = Comment.builder().detail("게시글1의 댓글1").build();
        Comment comment1_2 = Comment.builder().detail("게시글1의 댓글2").build();
        comment1_1.setPost(post1);
        comment1_2.setPost(post1);
        manager.persist(comment1_1);
        manager.persist(comment1_2);

        Post post2 = Post.builder()
                .title("게시글 2")
                .content("내용 2")
                .build();
        manager.persist(post2);

        Comment comment2_1 = Comment.builder().detail("게시글2의 댓글1").build();
        comment2_1.setPost(post2);
        manager.persist(comment2_1);

        transaction.commit();

        // 게시글 리스트 조회 (id 역순)
        List<Post> posts = manager.createQuery(
                        "SELECT p FROM Post p ORDER BY p.id DESC", Post.class)
                .getResultList();

        System.out.println("=== 게시글 리스트 (ID 역순, 댓글 포함) ===");
        for (Post post : posts) {
            System.out.println("\n게시글 ID: " + post.getId() +
                    ", 제목: " + post.getTitle());
            System.out.println("댓글 개수: " + post.getComments().size());
            for (Comment comment : post.getComments()) {
                System.out.println("  - 댓글: " + comment.getDetail());
            }
        }

        assertNotNull(posts);
        assertTrue(posts.size() >= 2);
    }

    @Test
    @DisplayName("DTO를 사용하여 순환 참조 없이 게시글과 댓글을 조회한다")
    void testFindPostWithCommentsUsingDTO() {
        transaction.begin();

        // 게시글과 댓글 생성
        Post post = Post.builder()
                .title("DTO 테스트 게시글")
                .content("순환 참조 방지 테스트")
                .build();
        manager.persist(post);

        Comment comment1 = Comment.builder().detail("DTO 댓글 1").build();
        Comment comment2 = Comment.builder().detail("DTO 댓글 2").build();
        comment1.setPost(post);
        comment2.setPost(post);
        manager.persist(comment1);
        manager.persist(comment2);

        transaction.commit();

        // Entity를 DTO로 변환
        manager.clear();
        Post foundPost = manager.find(Post.class, post.getId());
        PostData postData = PostData.from(foundPost);

        assertNotNull(postData);
        assertEquals("DTO 테스트 게시글", postData.getTitle());
        assertEquals(2, postData.getComments().size());

        System.out.println("=== DTO 변환 결과 ===");
        System.out.println(postData);
    }

    @Test
    void search() {
        List<Post> posts = manager.createQuery(
                        "SELECT p FROM Post p ORDER BY p.id DESC", Post.class)
                .getResultList();
    }


    @Test
    @DisplayName("N+1 문제 발생 케이스 - 여러 게시글 조회 시 각 게시글의 댓글을 조회할 때")
    void testNPlusOneProblem() {
        manager.clear(); // 영속성 컨텍스트 초기화

        System.out.println("\n=== N+1 문제 발생 시나리오 ===");
        System.out.println("1. 모든 게시글을 조회하는 쿼리 실행 (1번의 쿼리)");

        // 1번의 쿼리로 모든 게시글 조회
        List<Post> posts = manager.createQuery(
                        "SELECT p FROM Post p ORDER BY p.id DESC", Post.class)
                .getResultList();

        System.out.println("-> 게시글 " + posts.size() + "개 조회 완료\n");
        System.out.println("2. 각 게시글의 댓글을 조회할 때 추가 쿼리 발생 (N번의 쿼리)");
    }

    @Test
    @DisplayName("N+1 문제 해결 - Fetch Join 사용")
    void testNPlusOneProblemSolvedWithFetchJoin() {
        transaction.begin();

        // 테스트 데이터 생성: 5개의 게시글과 각각 2~3개의 댓글
        for (int i = 1; i <= 5; i++) {
            Post post = Post.builder()
                    .title("게시글 " + i)
                    .content("내용 " + i)
                    .build();
            manager.persist(post);

            for (int j = 1; j <= (i % 2 == 0 ? 2 : 3); j++) {
                Comment comment = Comment.builder()
                        .detail("게시글 " + i + "의 댓글 " + j)
                        .build();
                comment.setPost(post);
                manager.persist(comment);
            }
        }

        transaction.commit();
        manager.clear(); // 영속성 컨텍스트 초기화

        System.out.println("\n=== N+1 문제 해결: Fetch Join 사용 ===");
        System.out.println("1. Fetch Join을 사용하여 게시글과 댓글을 한 번에 조회");

        // Fetch Join을 사용하여 게시글과 댓글을 한 번의 쿼리로 조회
        List<Post> posts = manager.createQuery(
                        "SELECT DISTINCT p FROM Post p LEFT JOIN FETCH p.comments ORDER BY p.id DESC", Post.class)
                .getResultList();

        System.out.println("-> 게시글과 모든 댓글을 1번의 쿼리로 조회 완료\n");
        System.out.println("2. 각 게시글의 댓글 조회 시 추가 쿼리 발생하지 않음");

        // 댓글 조회 시 추가 쿼리가 발생하지 않음
        for (Post post : posts) {
            System.out.println("\n게시글 ID: " + post.getId() + ", 제목: " + post.getTitle());

            // 이미 Fetch Join으로 로딩되어 있어 추가 쿼리 발생하지 않음
            List<Comment> comments = post.getComments();

            System.out.println("-> 추가 쿼리 없이 댓글 조회 (이미 로딩됨)");
            System.out.println("   댓글 개수: " + comments.size());

            for (Comment comment : comments) {
                System.out.println("   - " + comment.getDetail());
            }
        }

        System.out.println("\n=== Fetch Join 해결 방법 요약 ===");
        System.out.println("총 쿼리 실행 횟수: 1번 (게시글 + 댓글 동시 조회)");
        System.out.println("장점: 게시글 개수와 관계없이 항상 1번의 쿼리만 실행됩니다.");
    }

    @Test
    @DisplayName("N+1 문제 해결 - EntityGraph 사용")
    void testNPlusOneProblemSolvedWithEntityGraph() {
        transaction.begin();

        // 테스트 데이터 생성
        for (int i = 1; i <= 3; i++) {
            Post post = Post.builder()
                    .title("EntityGraph 테스트 게시글 " + i)
                    .content("내용 " + i)
                    .build();
            manager.persist(post);

            for (int j = 1; j <= 2; j++) {
                Comment comment = Comment.builder()
                        .detail("게시글 " + i + "의 댓글 " + j)
                        .build();
                comment.setPost(post);
                manager.persist(comment);
            }
        }

        transaction.commit();
        manager.clear();

        System.out.println("\n=== N+1 문제 해결: EntityGraph 사용 ===");
        System.out.println("EntityGraph를 사용하여 연관된 엔티티를 함께 로딩");

        // EntityGraph를 사용한 조회 (Fetch Join과 유사한 효과)
        List<Post> posts = manager.createQuery(
                        "SELECT p FROM Post p ORDER BY p.id DESC", Post.class)
                .setHint("jakarta.persistence.fetchgraph",
                        manager.getEntityGraph("Post.withComments"))
                .getResultList();

        System.out.println("-> 게시글과 댓글을 함께 조회 완료\n");

        for (Post post : posts) {
            System.out.println("게시글: " + post.getTitle());
            System.out.println("댓글 개수: " + post.getComments().size());
        }

        System.out.println("\n참고: EntityGraph는 @NamedEntityGraph 어노테이션과 함께 사용됩니다.");
    }

    @Test
    @DisplayName("N+1 문제 비교 - 일반 조회 vs Fetch Join")
    void testCompareNPlusOneWithFetchJoin() {
        // 케이스 1: 일반 조회 (N+1 문제 발생)
        manager.clear();
        System.out.println("\n=== 케이스 1: 일반 조회 (N+1 문제 발생) ===");
        long startTime1 = System.currentTimeMillis();

        List<Post> posts1 = manager.createQuery(
                        "SELECT p FROM Post p", Post.class)
                .getResultList();

        int totalComments1 = 0;
        for (Post post : posts1) {
            totalComments1 += post.getComments().size();
        }

        long endTime1 = System.currentTimeMillis();
        System.out.println("조회된 게시글: " + posts1.size() + "개");
        System.out.println("조회된 댓글: " + totalComments1 + "개");
        System.out.println("예상 쿼리 수: 1 + " + posts1.size() + " = " + (1 + posts1.size()) + "번");
        System.out.println("실행 시간: " + (endTime1 - startTime1) + "ms");

        // 케이스 2: Fetch Join 사용 (N+1 문제 해결)
        manager.clear();
        System.out.println("\n=== 케이스 2: Fetch Join 사용 (N+1 문제 해결) ===");
        long startTime2 = System.currentTimeMillis();

        List<Post> posts2 = manager.createQuery(
                        "SELECT DISTINCT p FROM Post p LEFT JOIN FETCH p.comments", Post.class)
                .getResultList();

        int totalComments2 = 0;
        for (Post post : posts2) {
            totalComments2 += post.getComments().size();
        }

        long endTime2 = System.currentTimeMillis();
        System.out.println("조회된 게시글: " + posts2.size() + "개");
        System.out.println("조회된 댓글: " + totalComments2 + "개");
        System.out.println("예상 쿼리 수: 1번");
        System.out.println("실행 시간: " + (endTime2 - startTime2) + "ms");

        System.out.println("\n=== 성능 비교 결과 ===");
        System.out.println("쿼리 수 감소: " + (1 + posts1.size()) + "번 -> 1번");
        System.out.println("개선율: " + String.format("%.1f", (1.0 - 1.0 / (1 + posts1.size())) * 100) + "%");
    }
}