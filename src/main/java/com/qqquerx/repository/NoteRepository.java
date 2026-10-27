package com.qqquerx.repository;

import com.qqquerx.model.Note;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NoteRepository extends JpaRepository<Note, Long> {

    @Override
    @EntityGraph(attributePaths = "category")
    List<Note> findAll();

    @Override
    @EntityGraph(attributePaths = "category")
    Optional<Note> findById(Long id);
}
