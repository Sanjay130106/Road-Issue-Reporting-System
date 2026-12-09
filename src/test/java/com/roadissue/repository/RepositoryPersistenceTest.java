package com.roadissue.repository;

import com.roadissue.model.Issue;
import com.roadissue.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataAccessException;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:sqlite:target/phase2-test.db",
        "spring.jpa.hibernate.ddl-auto=validate",
        "logging.level.root=ERROR"
})
@Transactional
class RepositoryPersistenceTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private IssueRepository issueRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void createsMappedTablesAndPersistsRelatedRecords() throws InterruptedException {
        List<String> tables = jdbcTemplate.queryForList(
                "SELECT name FROM sqlite_master WHERE type = 'table' ORDER BY name",
                String.class);
        assertThat(tables).contains("user", "issue");

        List<Map<String, Object>> foreignKeys = jdbcTemplate.queryForList("PRAGMA foreign_key_list('issue')");
        assertThat(foreignKeys).anySatisfy(foreignKey -> {
            assertThat(foreignKey.get("table")).isEqualTo("user");
            assertThat(foreignKey.get("from")).isEqualTo("user_id");
            assertThat(foreignKey.get("to")).isEqualTo("id");
        });
        List<Map<String, Object>> usernameIndexes = jdbcTemplate.queryForList("PRAGMA index_list('user')");
        assertThat(usernameIndexes).anySatisfy(index -> assertThat(((Number) index.get("unique")).intValue()).isEqualTo(1));
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO issue (user_id, title, description, address, area) VALUES (-1, 'bad', 'bad', 'bad', 'bad')"))
                .isInstanceOf(DataAccessException.class);

        User user = new User("phase2-check", "test-hash-placeholder");
        User savedUser = userRepository.saveAndFlush(user);

        Issue issue = new Issue(
                "Database mapping check",
                "Temporary integration verification record.",
                "1 Test Road",
                "Test Area");
        savedUser.addIssue(issue);
        Issue savedIssue = issueRepository.saveAndFlush(issue);

        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getRole()).isEqualTo("user");
        assertThat(savedUser.getCreatedAt()).isNotNull();
        assertThat(savedIssue.getId()).isNotNull();
        assertThat(savedIssue.getStatus()).isEqualTo("Pending");
        assertThat(savedIssue.getCreatedAt()).isNotNull();
        assertThat(savedIssue.getUpdatedAt()).isNotNull();
        assertThat(userRepository.findByUsername("phase2-check")).contains(savedUser);
        assertThat(userRepository.existsByUsername("phase2-check")).isTrue();
        assertThatThrownBy(() -> jdbcTemplate.update(
                "INSERT INTO \"user\" (username, password) VALUES (?, ?)",
                "phase2-check", "duplicate"))
                .isInstanceOf(DataAccessException.class);
        assertThat(issueRepository.findByReporter_UsernameOrderByCreatedAtDesc(savedUser.getUsername()))
                .extracting(Issue::getId)
                .containsExactly(savedIssue.getId());

        Thread.sleep(25);
        savedIssue.setStatus("In Progress");
        Issue updatedIssue = issueRepository.saveAndFlush(savedIssue);
        assertThat(updatedIssue.getUpdatedAt()).isAfter(updatedIssue.getCreatedAt());
    }
}
