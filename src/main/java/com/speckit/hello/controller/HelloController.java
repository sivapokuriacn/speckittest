package com.speckit.hello.controller;

import com.speckit.hello.model.Greeting;
import com.speckit.hello.service.GreetingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Greeting")
public class HelloController {

    private static final Logger log = LoggerFactory.getLogger(HelloController.class);

    private final GreetingService greetingService;

    public HelloController(GreetingService greetingService) {
        this.greetingService = greetingService;
    }

    @Operation(summary = "Returns the Speckit greeting",
            description = "Returns a JSON greeting whose message is 'Hello Speckit'.")
    @ApiResponse(responseCode = "200", description = "OK",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    examples = @ExampleObject(name = "greeting", value = "{\"message\":\"Hello Speckit\"}")))
    @GetMapping(value = "/hello", produces = MediaType.APPLICATION_JSON_VALUE)
    public Greeting hello() {
        log.debug("GET /hello");
        return greetingService.greet();
    }
}
