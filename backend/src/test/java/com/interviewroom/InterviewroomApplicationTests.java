package com.interviewroom;

import com.interviewroom.question.repository.InterviewQuestionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class InterviewroomApplicationTests {

	@Autowired
	DataSource dataSource;

	@Autowired
	InterviewQuestionRepository questionRepository;

	@Test
	void contextLoads() throws SQLException {
		try (var connection = dataSource.getConnection()) {
			assertThat(connection.getMetaData().getURL()).startsWith("jdbc:h2:mem:");
		}
		assertThat(questionRepository.count()).isZero();
	}

}
