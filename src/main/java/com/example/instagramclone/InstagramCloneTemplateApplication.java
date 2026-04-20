package com.example.instagramclone;

import com.example.instagramclone.core.config.DotenvInitializer;
import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableJpaAuditing
@EnableScheduling
@EnableAsync
@SpringBootApplication
public class InstagramCloneTemplateApplication {

    public static void main(String[] args) {

        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();

        boolean osEnvSet = System.getenv("SPRING_PROFILES_ACTIVE") != null;
        boolean jvmArgSet = System.getProperty("spring.profiles.active") != null;

        if (!osEnvSet && !jvmArgSet) {
            String profile = dotenv.get("SPRING_PROFILES_ACTIVE", "local");
            System.setProperty("spring.profiles.active", profile);
        }

        SpringApplication app = new SpringApplication(InstagramCloneTemplateApplication.class);
        app.addInitializers(new DotenvInitializer());
        app.run(args);
    }

}

class Calc {
    int cc(int a, int b) {
        return a + b;
    }
    int cc(char a, char b) {
        return a - b;
    }
    int cc(char c) {
        return c ;
    }
}

class Test {
    public static void main(String[] args) {
        Calc calc = new Calc();
        int r1 = calc.cc(5, 4);
        int r2 = calc.cc('c', 'a');
        int r3 = calc.cc('3');
        System.out.println(r1 + r2 + "2" + r3);
    }
}
