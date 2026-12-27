package com.streamix.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="play_history")
public class PlayHistory {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) @JoinColumn(name="user_id") private AppUser user;
 @ManyToOne(optional=false) @JoinColumn(name="song_id") private Song song;
 @Column(nullable=false) private LocalDateTime playedAt=LocalDateTime.now();
 protected PlayHistory(){}
 public PlayHistory(AppUser user,Song song){this.user=user;this.song=song;}
 public Long getId(){return id;} public Song getSong(){return song;} public LocalDateTime getPlayedAt(){return playedAt;}
}
