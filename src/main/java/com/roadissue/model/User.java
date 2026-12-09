package com.roadissue.model;

import jakarta.persistence.Column;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Convert;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A registered account that can report road issues. */
@Entity
@Table(name = "user", uniqueConstraints = {
        @UniqueConstraint(name = "uq_user_username", columnNames = "username")
})
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "username", length = 100, nullable = false)
    private String username;

    @Column(name = "password", length = 200, nullable = false)
    private String password;

    @Column(name = "role", length = 10)
    private String role = "user";

    @Column(name = "created_at")
    @Convert(converter = SqliteLocalDateTimeConverter.class)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "reporter", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Issue> issues = new ArrayList<>();

    protected User() {
        // Required by JPA.
    }

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    @PrePersist
    void setCreationTimeIfMissing() {
        if (role == null) {
            role = "user";
        }
        if (createdAt == null) {
            createdAt = LocalDateTime.now(ZoneOffset.UTC);
        }
    }

    public void addIssue(Issue issue) {
        issues.add(issue);
        issue.setReporter(this);
    }

    public Integer getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<Issue> getIssues() {
        return Collections.unmodifiableList(issues);
    }
}
