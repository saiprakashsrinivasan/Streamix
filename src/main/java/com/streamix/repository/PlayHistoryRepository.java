package com.streamix.repository;
import com.streamix.entity.PlayHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PlayHistoryRepository extends JpaRepository<PlayHistory,Long> {
 List<PlayHistory> findTop50ByUser_IdOrderByPlayedAtDesc(Long userId);
 void deleteBySongId(Long songId);
}
