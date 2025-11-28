package com.auth.security.tests;

import com.auth.security.web.dto.LoginRequest;
import com.auth.security.web.dto.RegisterRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LogoutTest {

  @Autowired TestRestTemplate rest;
  @LocalServerPort int port;
  private final ObjectMapper om = new ObjectMapper();
  private String token;

  @BeforeEach
  void login() throws Exception {
    rest.postForEntity("/api/auth/register",
        new RegisterRequest("User", "logout@test.com", "123456", null),
        String.class);

    ResponseEntity<String> r = rest.postForEntity(
        "/api/auth/login",
        new LoginRequest("logout@test.com", "123456"),
        String.class);

    assertThat(r.getStatusCode().is2xxSuccessful())
        .withFailMessage("Login falló. Body: %s", r.getBody())
        .isTrue();

    JsonNode data = om.readTree(r.getBody()).path("data");
    token = data.path("token").asText(null);
    assertThat(token)
        .withFailMessage("Login no devolvió data.token. Body: %s", r.getBody())
        .isNotBlank();
  }

  @Test
  void logout_ok() {
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(token);
    HttpEntity<Void> req = new HttpEntity<>(headers);

    ResponseEntity<String> res = rest.postForEntity("/api/auth/logout", req, String.class);

    assertThat(res.getStatusCode().is2xxSuccessful())
        .withFailMessage("Logout falló. Body: %s", res.getBody())
        .isTrue();

    assertThat(res.getBody()).contains("cerrada").contains("correctamente");
  }
}
