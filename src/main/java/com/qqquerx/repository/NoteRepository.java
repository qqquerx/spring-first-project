package com.qqquerx.repository;

import com.qqquerx.model.Note;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {

    @EntityGraph(attributePaths = "category")
    List<Note> findAllByOwnerId(Long ownerId);

    @EntityGraph(attributePaths = "category")
    Optional<Note> findByIdAndOwnerId(Long id, Long ownerId);

    boolean existsByIdAndOwnerId(Long id, Long ownerId);
}
