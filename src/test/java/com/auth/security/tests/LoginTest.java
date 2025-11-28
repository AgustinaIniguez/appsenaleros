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
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LoginTest {

@Autowired TestRestTemplate rest;
@LocalServerPort int port;
private final ObjectMapper om = new ObjectMapper();

@BeforeEach
void ensureUser() {
rest.postForEntity("/api/auth/register",
new RegisterRequest("User", "login@test.com", "123456", null),
String.class);
}

@Test
void login_ok() throws Exception {
ResponseEntity<String> res = rest.postForEntity(
"/api/auth/login",
new LoginRequest("login@test.com", "123456"),
String.class);

assertThat(res.getStatusCode().is2xxSuccessful())
.withFailMessage("Status no OK. Body: %s", res.getBody())
.isTrue();

JsonNode root = om.readTree(res.getBody());
JsonNode data = root.path("data");
String token = data.path("token").asText(null);
String email = data.path("email").asText(null);

assertThat(token)
.withFailMessage("Login no devolvió data.token. Body: %s", res.getBody())
.isNotBlank();
assertThat(email).isEqualTo("login@test.com");
}
}