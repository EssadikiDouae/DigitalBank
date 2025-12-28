package org.example.digitalbank.web;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestController {

    @GetMapping("/test-public")
    public String testPublic() {
        return "Public endpoint works!";
    }

    @GetMapping("/h2-test")
    public String h2Test() {
        return "H2 path works!";
    }
}