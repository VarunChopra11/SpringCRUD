package com.crud.crud.controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.Map;

@RestController
@RequestMapping("/wakeup")
public class WakeUp {
    @GetMapping
    public Map<String, String> wakeup() {
        return Map.of("status", "awake", "message", "This server is awake."
        );
    }

    @RequestMapping(method = RequestMethod.HEAD)
    public ResponseEntity<Void> wakeupHead() {
        return ResponseEntity.ok().build();
    }
}