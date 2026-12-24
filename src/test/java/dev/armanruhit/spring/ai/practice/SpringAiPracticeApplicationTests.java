package dev.armanruhit.spring.ai.practice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestAiConfig.class)
class SpringAiPracticeApplicationTests {

	@Test
	void contextLoads() {
	}

}
