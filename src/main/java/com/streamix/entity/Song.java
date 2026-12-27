package com.streamix.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="songs")
public class Song {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,length=160) private String title;
    @Column(nullable=false,length=120) private String artist;
    @Column(length=120) private String album;
    @Column(length=80) private String genre;
    @Column(nullable=false,length=500) private String audioUrl;
    @Column(length=500) private String coverUrl;
    private Integer durationSeconds;
    @Column(nullable=false) private LocalDateTime uploadedAt=LocalDateTime.now();
    protected Song() {}
    public Song(String title,String artist,String album,String genre,String audioUrl,String coverUrl,Integer durationSeconds) {
        this.title=title; this.artist=artist; this.album=album; this.genre=genre;
        this.audioUrl=audioUrl; this.coverUrl=coverUrl; this.durationSeconds=durationSeconds;
        this.uploadedAt=LocalDateTime.now();
    }
    public Long getId(){return id;} public String getTitle(){return title;} public String getArtist(){return artist;}
    public String getAlbum(){return album;} public String getGenre(){return genre;} public String getAudioUrl(){return audioUrl;}
    public String getCoverUrl(){return coverUrl;} public Integer getDurationSeconds(){return durationSeconds;}
    public LocalDateTime getUploadedAt(){return uploadedAt;}
    public void update(String title,String artist,String album,String genre,Integer durationSeconds){
        this.title=title; this.artist=artist; this.album=album; this.genre=genre; this.durationSeconds=durationSeconds;
    }
}
