package org.spring.createa.demoproject.comment;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.Date;
import java.util.Objects;
import java.util.Set;
import lombok.Data;
import org.hibernate.annotations.UpdateTimestamp;
import org.spring.createa.demoproject.user.User;
import org.springframework.data.annotation.CreatedDate;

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

  @CreatedDate
  Date createdAt;

  @UpdateTimestamp
  Date updatedAt;

  // like_id는 댓글의 id다. 기존 테이블과 맞추기 위해 이름을 고정한다.
  @ManyToMany
  @JoinTable(name = "comments_liker",
      joinColumns = @JoinColumn(name = "like_id"),
      inverseJoinColumns = @JoinColumn(name = "liker_id"))
  Set<User> liker;

  @ManyToOne
  User commenter;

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

  public Comment(String isbn13, String content, Integer score, User commenter) {
    this.isbn13 = isbn13;
    this.content = content;
    this.score = score;
    this.commenter = commenter;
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
        ", commenter=" + commenter +
        '}';
  }
}
