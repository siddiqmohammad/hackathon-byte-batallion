package com.bytebattalion.hackathon.repository;

import com.bytebattalion.hackathon.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
}
