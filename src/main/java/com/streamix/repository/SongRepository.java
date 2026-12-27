package com.streamix.repository;
import com.streamix.entity.Song;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface SongRepository extends JpaRepository<Song,Long> {
 List<Song> findTop30ByOrderByUploadedAtDesc();
 List<Song> findByTitleContainingIgnoreCaseOrArtistContainingIgnoreCaseOrderByTitleAsc(String title,String artist);
}
