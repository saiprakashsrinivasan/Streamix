package com.streamix.repository;
import com.streamix.entity.Playlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.List;
import java.util.Optional;
public interface PlaylistRepository extends JpaRepository<Playlist,Long> {
 @EntityGraph(attributePaths = {"songs"})
List<Playlist> findByUser_IdOrderByCreatedAtDesc(Long userId);
 Optional<Playlist> findByIdAndUser_Id(Long id,Long userId);
 List<Playlist> findBySongs_Id(Long songId);
}
