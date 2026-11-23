package io.github.sfakaly.catalog.hall;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface HallRepository extends JpaRepository<Hall, Integer> {

    @EntityGraph(attributePaths = {"cinema", "hallType"})
    @Override
    Optional<Hall> findById(Integer id);

    @EntityGraph(attributePaths = {"cinema", "hallType"})
    @Override
    Page<Hall> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"cinema", "hallType"})
    Page<Hall> findAllByCinema_Id(Integer cinemaId, Pageable pageable);
}
