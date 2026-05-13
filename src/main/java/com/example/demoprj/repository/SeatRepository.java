package com.example.demoprj.repository;

import com.example.demoprj.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByRoom_Id(Long roomId);

    long countByRoom_Id(Long roomId);

    List<Seat> findByIdIn(List<Long> ids);
}