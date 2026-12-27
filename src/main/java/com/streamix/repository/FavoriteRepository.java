package com.streamix.repository;
import com.streamix.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface FavoriteRepository extends JpaRepository<Favorite,Long> {
 List<Favorite> findByUser_IdOrderByAddedAtDesc(Long userId);
 boolean existsByUser_IdAndSong_Id(Long userId,Long songId);
 void deleteByUser_IdAndSong_Id(Long userId,Long songId);
 void deleteBySongId(Long songId);
}
