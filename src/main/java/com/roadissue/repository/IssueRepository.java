package com.roadissue.repository;

import com.roadissue.model.Issue;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/** Database queries for road issue reports. */
public interface IssueRepository extends JpaRepository<Issue, Integer> {

    @EntityGraph(attributePaths = "reporter")
    List<Issue> findByReporter_UsernameOrderByCreatedAtDesc(String username);

    @EntityGraph(attributePaths = "reporter")
    List<Issue> findAllByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = "reporter")
    List<Issue> findByStatusOrderByCreatedAtDesc(String status);

    @EntityGraph(attributePaths = "reporter")
    List<Issue> findByAreaContainingIgnoreCaseOrderByCreatedAtDesc(String area);

    @EntityGraph(attributePaths = "reporter")
    List<Issue> findByStatusAndAreaContainingIgnoreCaseOrderByCreatedAtDesc(String status, String area);

    Optional<Issue> findByPhoto(String photo);
}
