package com.itvedant.pethaven;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Starts the whole application on the in-memory H2 database (profile "demo"), so it runs without MySQL, also in CI. */
@SpringBootTest
@ActiveProfiles("demo")
class PetHavenApplicationTests {

	@Test
	void contextLoads() {
	}

}
