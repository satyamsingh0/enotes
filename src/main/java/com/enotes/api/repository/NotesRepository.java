package com.enotes.api.repository;

import com.enotes.api.entity.Notes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotesRepository extends JpaRepository<Notes,Integer> {
    Page<Notes> findByCreatedBy(Integer userId, Pageable pageable);
}
