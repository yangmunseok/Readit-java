package org.spring.createa.demoproject.comment.internal;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.util.Date;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Data
@Table(name = "comments")
public class Comment {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  int id;
  String isbn13;
  String content;
  int likes;
  int score;

  @CreationTimestamp
  Date createdAt;

  @UpdateTimestamp
  Date updatedAt;

  // like_id는 댓글의 id다. 기존 테이블과 맞추기 위해 이름을 고정한다.
  @ElementCollection
  @CollectionTable(name = "comments_liker", joinColumns = @JoinColumn(name = "like_id"))
  @Column(name = "liker_id", nullable = false)
  Set<Integer> likerIds = new HashSet<>();

  Integer commenterId;

  // 리뷰를 쓸 때의 이름. 이 컬럼이 생기기 전에 쓴 리뷰는 null일 수 있다.
  String commenterName;

  public boolean isWrittenBy(int userId) {
    return Objects.equals(commenterId, userId);
  }

  @Override
  public boolean equals(Object o) {
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Comment comment = (Comment) o;
    return id == comment.id;
  }

  @Override
  public int hashCode() {
    return Objects.hashCode(id);
  }

  public Comment(String isbn13, String content, Integer score, Integer commenterId,
      String commenterName) {
    this.isbn13 = isbn13;
    this.content = content;
    this.score = score;
    this.commenterId = commenterId;
    this.commenterName = commenterName;
  }

  public Comment() {
  }

  @Override
  public String toString() {
    return "Comment{" +
        "id=" + id +
        ", isbn13='" + isbn13 + '\'' +
        ", content='" + content + '\'' +
        ", likes=" + likes +
        ", score=" + score +
        ", createdAt=" + createdAt +
        ", updatedAt=" + updatedAt +
        ", commenterId=" + commenterId +
        '}';
  }
}
