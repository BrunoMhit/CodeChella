package br.com.alura.codechella;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
		"spring.datasource.url=jdbc:postgresql://localhost/codechella_test_db",
		"spring.jpa.hibernate.ddl-auto=update"
})
class CodechellaApplicationTests {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void contextLoads() {
		String banco = jdbcTemplate.queryForObject(
				"SELECT current_database()", String.class);

		assertEquals("codechella_test_db", banco,
				"A aplicação deve utilizar o banco de testes.");
	}
}