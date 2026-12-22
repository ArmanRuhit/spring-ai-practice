package dev.armanruhit.spring.ai.practice;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTest {
    @Test
    void moduleStructureIsValid() {
        ApplicationModules.of(SpringAiPracticeApplication.class).verify();
    }    
}
