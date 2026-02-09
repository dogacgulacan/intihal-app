package com.intihalapp.jpa.repository;

import com.intihalapp.jpa.entity.Author;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AuthorRepository extends JpaRepository<Author, Long> {

    // N+1 example: calling findAll() and then iterating author.getPublications()
    // triggers an extra query per author due to LAZY loading.
    List<Author> findAll();

    // Fix: preload publications using EntityGraph to avoid N+1.
    @EntityGraph(attributePaths = "publications")
    @Query("select a from Author a")
    List<Author> findAllWithPublications();
}
