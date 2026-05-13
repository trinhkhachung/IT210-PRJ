package com.example.demoprj.repository;

import com.example.demoprj.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Long> {}

