package com.streamix.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="favorites", uniqueConstraints=@UniqueConstraint(columnNames={"user_id","song_id"}))
public class Favorite {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="user_id") private AppUser user;
 @ManyToOne(optional=false) @JoinColumn(name="song_id") private Song song;
 private LocalDateTime addedAt=LocalDateTime.now();
 protected Favorite(){}
 public Favorite(AppUser user,Song song){this.user=user;this.song=song;}
 public Long getId(){return id;} public Song getSong(){return song;} public LocalDateTime getAddedAt(){return addedAt;}
}
