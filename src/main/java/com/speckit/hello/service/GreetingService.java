package com.speckit.hello.service;

import com.speckit.hello.model.Greeting;
import org.springframework.stereotype.Service;

@Service
public class GreetingService {

    public Greeting greet() {
        return new Greeting("Hello Speckit");
    }
}
