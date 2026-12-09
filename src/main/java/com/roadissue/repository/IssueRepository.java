package com.roadissue.repository;

import com.roadissue.model.Issue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Database queries for road issue reports. */
public interface IssueRepository extends JpaRepository<Issue, Integer> {

    List<Issue> findByReporter_IdOrderByCreatedAtDesc(Integer reporterId);

    List<Issue> findAllByOrderByCreatedAtDesc();

    List<Issue> findByStatusOrderByCreatedAtDesc(String status);

    List<Issue> findByAreaContainingIgnoreCaseOrderByCreatedAtDesc(String area);

    List<Issue> findByStatusAndAreaContainingIgnoreCaseOrderByCreatedAtDesc(String status, String area);
}
