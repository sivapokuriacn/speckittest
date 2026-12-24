package com.speckit.hello.ops;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import com.speckit.hello.HelloApplication;

@SpringBootTest
@AutoConfigureMockMvc
class WarPackagingTest {

    @Autowired
    MockMvc mvc;

    @Test
    @DisplayName("AC-001-1-1 application is a servlet initializer so the WAR runs on Tomcat")
    void AC_001_1_1_applicationIsServletInitializer() {
        assertTrue(SpringBootServletInitializer.class.isAssignableFrom(HelloApplication.class));
    }

    @Test
    @DisplayName("AC-001-1-1 build applies the war plugin with Tomcat as providedRuntime")
    void AC_001_1_1_buildUsesWarPluginAndProvidedTomcat() throws Exception {
        String build = Files.readString(Path.of("build.gradle"));
        assertTrue(build.contains("id 'war'"));
        assertTrue(build.contains("providedRuntime 'org.apache.tomcat.embed:tomcat-embed-core'"));
    }

    @Test
    @DisplayName("AC-001-1-1 GET /hello still answers under WAR packaging")
    void AC_001_1_1_helloStillAnswers() throws Exception {
        mvc.perform(get("/hello"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Hello Speckit"));
    }

    @Test
    @DisplayName("AC-001-2-1 /v3/api-docs still answers under WAR packaging")
    void AC_001_2_1_apiDocsStillAnswers() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/hello'].get").exists());
    }
}
