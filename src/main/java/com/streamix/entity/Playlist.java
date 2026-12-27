package com.streamix.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;
@Entity @Table(name="playlists")
public class Playlist {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=100) private String name;
 @ManyToOne(optional=false) @JoinColumn(name="user_id") private AppUser user;
 @ManyToMany @JoinTable(name="playlist_songs",joinColumns=@JoinColumn(name="playlist_id"),inverseJoinColumns=@JoinColumn(name="song_id"))
 @OrderBy("title ASC") private Set<Song> songs=new LinkedHashSet<>();
 private LocalDateTime createdAt=LocalDateTime.now();
 protected Playlist(){}
 public Playlist(String name,AppUser user){this.name=name;this.user=user;}
 public Long getId(){return id;} public String getName(){return name;} public Set<Song> getSongs(){return songs;}
 public LocalDateTime getCreatedAt(){return createdAt;} public Long getOwnerId(){return user.getId();}
 public void addSong(Song song){songs.add(song);} public void removeSong(Song song){songs.remove(song);}
}
