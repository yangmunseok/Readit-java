package org.spring.createa.demoproject.recommendation.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "viewed_books",
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "isbn13"}))
public class ViewedBook {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column(name = "user_id", nullable = false)
  private int userId;

  @Column(nullable = false)
  private String isbn13;

  @Setter
  @Column(nullable = false)
  private Instant viewedAt;

  public ViewedBook(int userId, String isbn13) {
    this.userId = userId;
    this.isbn13 = isbn13;
  }
}
