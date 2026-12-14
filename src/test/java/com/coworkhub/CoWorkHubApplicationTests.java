package com.coworkhub;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.boot.test.context.SpringBootTest;

// Never reset the regular development schema just by running the unit tests.
@EnabledIfEnvironmentVariable(named = "RUN_MYSQL_TESTS", matches = "true")
@SpringBootTest(properties = {
        "spring.datasource.url=${TEST_DB_URL:jdbc:mysql://localhost:3306/coworkhub_test}",
        "spring.datasource.username=${TEST_DB_USERNAME:coworkhub_test}",
        "spring.datasource.password=${TEST_DB_PASSWORD:coworkhub_test}",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class CoWorkHubApplicationTests {

    @Test
    void contextLoads() {
    }
}
