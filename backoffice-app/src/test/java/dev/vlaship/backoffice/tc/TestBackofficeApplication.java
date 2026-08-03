package dev.vlaship.backoffice.tc;

import dev.vlaship.backoffice.App;
import org.springframework.boot.SpringApplication;

public class TestBackofficeApplication {

    public static void main(String[] args) {
        SpringApplication.from(App::main)
                .with(TestcontainersConfiguration.class)
                .run(args);
    }
}
