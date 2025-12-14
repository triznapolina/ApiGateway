package com.controller;


import com.dto.RegistRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/auth")
@Slf4j
public class RegistrationController {

    private final WebClient authClient, userClient;

    public RegistrationController(WebClient.Builder builder) {
        this.authClient = builder.baseUrl("http://auth-service:8081").build();
        this.userClient = builder.baseUrl("http://user-service:8082").build();
    }

    @PostMapping("/register")
    public Mono<ResponseEntity<String>> register(@RequestBody RegistRequest request) {
        log.info("Starting registration for user: {}", request.getUsername());

        RegistRequest authRequest = new RegistRequest();
        authRequest.setUsername(request.getUsername());
        authRequest.setEmail(request.getEmail());
        authRequest.setPassword(request.getPassword());

        return authClient.post()
                .uri("/register")
                .bodyValue(authRequest)
                .retrieve()
                .toBodilessEntity()
                .flatMap(authResponse -> {
                    return userClient.post()
                            .uri("/new")
                            .bodyValue(request.getUserData())
                            .retrieve()
                            .toBodilessEntity()
                            .map(userResponse ->
                                    ResponseEntity.status(HttpStatus.CREATED)
                                            .body("User registered successfully")
                            );
                })
                .onErrorResume(e ->
                        rollbackAuthRegistration(request.getUsername())
                                .then(Mono.error(new RuntimeException("Registration failed, rollback done")))
                );
    }


    private Mono<Void> rollbackAuthRegistration(String username) {
        return authClient.delete()
                .uri("/register/" + username)
                .retrieve()
                .toBodilessEntity()
                .onErrorResume(e -> {
                    log.error("Failed to roll back auth credentials for username: {}: {}", username, e.getMessage());
                    return Mono.empty();
                })
                .then();
    }


}
