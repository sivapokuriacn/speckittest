package com.speckit.hello.docs;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class OpenApiDocsTest {

    @Autowired
    MockMvc mvc;

    @Test
    @DisplayName("AC-001-2-1 api docs list GET /hello with description")
    void AC_001_2_1_apiDocs_listsHelloEndpointWithDescription() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Hello Speckit API"))
                .andExpect(jsonPath("$.info.description").value("Simple greeting service."))
                .andExpect(jsonPath("$.paths['/hello'].get.summary").value("Returns the Speckit greeting"))
                .andExpect(jsonPath("$.paths['/hello'].get.description", not(emptyOrNullString())))
                .andExpect(jsonPath("$.paths['/hello'].get.tags", hasItem("Greeting")));
        // Swagger UI is served (redirects to the index page)
        mvc.perform(get("/swagger-ui.html")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("AC-001-2-2 documented example is Hello Speckit and matches live response")
    void AC_001_2_2_apiDocs_helloResponseExampleIsHelloSpeckit() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hello Speckit")))
                .andExpect(jsonPath("$.paths['/hello'].get.responses['200'].content['application/json'].examples").exists());
        mvc.perform(get("/hello"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Hello Speckit")));
    }
}
