package com.example.demoprj.repository;

import com.example.demoprj.entity.Showtime;
import com.example.demoprj.entity.ShowtimeStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ShowtimeRepository
        extends JpaRepository<Showtime, Long> {

    List<Showtime> findAllByOrderByStartTimeAsc();

    List<Showtime> findByMovieId(Long movieId);

    List<Showtime> findByRoomId(Long roomId);

    List<Showtime> findByStatus(ShowtimeStatus status);

    long countByStatus(ShowtimeStatus status);

    List<Showtime> findByStartTimeAfter(LocalDateTime now);

    // FIX LỖI
    List<Showtime> findByStatusAndStartTimeAfter(
            ShowtimeStatus status,
            LocalDateTime time
    );

    @Query("""
        SELECT s FROM Showtime s
        WHERE s.room.id = :roomId
        AND (
            s.startTime < :endTime
            AND s.endTime > :startTime
        )
    """)
    List<Showtime> findConflictingShowtimes(
            @Param("roomId") Long roomId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );
}