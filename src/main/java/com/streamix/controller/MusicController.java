package com.streamix.controller;

import com.streamix.entity.*;
import com.streamix.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class MusicController {
 private final SongRepository songs; private final UserRepository users; private final FavoriteRepository favorites;
 private final PlaylistRepository playlists; private final PlayHistoryRepository history;
 @Value("${app.upload-dir:uploads}") private String uploadDir;
 public MusicController(SongRepository songs,UserRepository users,FavoriteRepository favorites,PlaylistRepository playlists,PlayHistoryRepository history){
  this.songs=songs;this.users=users;this.favorites=favorites;this.playlists=playlists;this.history=history;
 }
 private AppUser current(Authentication auth){return users.findByEmailIgnoreCase(auth.getName()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));}
 private Song song(Long id){return songs.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Song not found"));}
 private Map<String,Object> songDto(Song s){Map<String,Object> m=new LinkedHashMap<>();m.put("id",s.getId());m.put("title",s.getTitle());m.put("artist",s.getArtist());m.put("album",s.getAlbum());m.put("genre",s.getGenre());m.put("audioUrl",s.getAudioUrl());m.put("coverUrl",s.getCoverUrl());m.put("durationSeconds",s.getDurationSeconds());m.put("uploadedAt",s.getUploadedAt());return m;}
 private Map<String,Object> playlistDto(Playlist p){Map<String,Object> m=new LinkedHashMap<>();m.put("id",p.getId());m.put("name",p.getName());m.put("createdAt",p.getCreatedAt());m.put("songs",p.getSongs().stream().map(this::songDto).toList());return m;}
 @GetMapping("/songs") public List<Map<String,Object>> allSongs(@RequestParam(required=false) String search){
  List<Song> list=(search==null||search.isBlank())?songs.findTop30ByOrderByUploadedAtDesc():songs.findByTitleContainingIgnoreCaseOrArtistContainingIgnoreCaseOrderByTitleAsc(search,search);
  return list.stream().map(this::songDto).toList();
 }
 @GetMapping("/songs/{id}") public Map<String,Object> getSong(@PathVariable Long id){return songDto(song(id));}
 @PostMapping("/history/{songId}") public Map<String,String> played(@PathVariable Long songId,Authentication auth){
  history.save(new PlayHistory(current(auth),song(songId)));return Map.of("message","Playback recorded");
 }
 @GetMapping("/history") public List<Map<String,Object>> history(Authentication auth){
  return history.findTop50ByUser_IdOrderByPlayedAtDesc(current(auth).getId()).stream().map(h->{Map<String,Object> m=songDto(h.getSong());m.put("playedAt",h.getPlayedAt());return m;}).toList();
 }
 @GetMapping("/favorites") public List<Map<String,Object>> getFavorites(Authentication auth){
  return favorites.findByUser_IdOrderByAddedAtDesc(current(auth).getId()).stream().map(f->songDto(f.getSong())).toList();
 }
 @PostMapping("/favorites/{songId}") public Map<String,String> addFavorite(@PathVariable Long songId,Authentication auth){
  AppUser u=current(auth);Song s=song(songId);if(!favorites.existsByUser_IdAndSong_Id(u.getId(),songId))favorites.save(new Favorite(u,s));return Map.of("message","Added to favourites");
 }
 @DeleteMapping("/favorites/{songId}") public Map<String,String> removeFavorite(@PathVariable Long songId,Authentication auth){
  favorites.deleteByUser_IdAndSong_Id(current(auth).getId(),songId);return Map.of("message","Removed from favourites");
 }
 @GetMapping("/playlists") public List<Map<String,Object>> getPlaylists(Authentication auth){
  return playlists.findByUser_IdOrderByCreatedAtDesc(current(auth).getId()).stream().map(this::playlistDto).toList();
 }
 @PostMapping("/playlists") @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> createPlaylist(@RequestBody Map<String,String> body,Authentication auth){
  String name=body.getOrDefault("name","").trim();if(name.isBlank()||name.length()>100)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Playlist name is required (max 100 characters)");
  return playlistDto(playlists.save(new Playlist(name,current(auth))));
 }
 @PostMapping("/playlists/{playlistId}/songs/{songId}") @Transactional public Map<String,Object> addToPlaylist(@PathVariable Long playlistId,@PathVariable Long songId,Authentication auth){
  Playlist p=playlists.findByIdAndUser_Id(playlistId,current(auth).getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Playlist not found"));
  p.addSong(song(songId));return playlistDto(p);
 }
 @DeleteMapping("/playlists/{playlistId}/songs/{songId}") @Transactional public Map<String,Object> removeFromPlaylist(@PathVariable Long playlistId,@PathVariable Long songId,Authentication auth){
  Playlist p=playlists.findByIdAndUser_Id(playlistId,current(auth).getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Playlist not found"));
  p.removeSong(song(songId));return playlistDto(p);
 }
 @DeleteMapping("/playlists/{playlistId}") public Map<String,String> deletePlaylist(@PathVariable Long playlistId,Authentication auth){
  Playlist p=playlists.findByIdAndUser_Id(playlistId,current(auth).getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Playlist not found"));
  playlists.delete(p);return Map.of("message","Playlist deleted");
 }
 @PostMapping("/admin/songs") @ResponseStatus(HttpStatus.CREATED)
 public Map<String,Object> uploadSong(@RequestParam String title,@RequestParam String artist,@RequestParam(required=false) String album,
  @RequestParam(required=false) String genre,@RequestParam(required=false) Integer durationSeconds,
  @RequestPart MultipartFile audio,@RequestPart(required=false) MultipartFile cover) throws IOException {
  if(audio==null||audio.isEmpty())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Audio file is required");
  String audioUrl=store(audio);String coverUrl=(cover==null||cover.isEmpty())?null:store(cover);
  return songDto(songs.save(new Song(title.trim(),artist.trim(),album,genre,audioUrl,coverUrl,durationSeconds)));
 }
 @PutMapping("/admin/songs/{id}") public Map<String,Object> updateSong(@PathVariable Long id,@RequestBody Map<String,Object> body){
  Song s=song(id);String title=Objects.toString(body.getOrDefault("title",s.getTitle()));
  String artist=Objects.toString(body.getOrDefault("artist",s.getArtist()));
  String album=Objects.toString(body.getOrDefault("album",s.getAlbum()));String genre=Objects.toString(body.getOrDefault("genre",s.getGenre()));
  Integer duration=body.get("durationSeconds")==null?s.getDurationSeconds():Integer.valueOf(body.get("durationSeconds").toString());
  s.update(title,artist,album,genre,duration);return songDto(songs.save(s));
 }
 @DeleteMapping("/admin/songs/{id}") public Map<String,String> deleteSong(@PathVariable Long id){
  songs.delete(song(id));return Map.of("message","Song deleted");
 }
 @GetMapping("/admin/users") public List<Map<String,Object>> users(){
  return users.findAll().stream().map(u->{Map<String,Object> m=new LinkedHashMap<>();m.put("id",u.getId());m.put("name",u.getName());m.put("email",u.getEmail());m.put("role",u.getRole().name());m.put("createdAt",u.getCreatedAt());return m;}).toList();
 }
 private String store(MultipartFile file)throws IOException{
  String original=Objects.requireNonNullElse(file.getOriginalFilename(),"upload.bin");
  String ext=original.contains(".")?original.substring(original.lastIndexOf('.')).replaceAll("[^a-zA-Z0-9.]",""):"";
  String name=UUID.randomUUID()+ext;Path dir=Path.of(uploadDir).toAbsolutePath().normalize();Files.createDirectories(dir);
  Files.copy(file.getInputStream(),dir.resolve(name),StandardCopyOption.REPLACE_EXISTING);return "/uploads/"+name;
 }
}
