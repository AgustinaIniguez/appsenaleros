package com.auth.security.tests;

import com.auth.security.web.dto.RegisterRequest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RegisterTest {

@Autowired TestRestTemplate rest;
@LocalServerPort int port;
private final ObjectMapper om = new ObjectMapper();

@Test
void register_ok() throws Exception {
String expectedEmail = "agustina@test.com";
var body = new RegisterRequest("agustina", expectedEmail, "123456", null);

ResponseEntity<String> res = rest.postForEntity("/api/auth/register", body, String.class);

assertThat(res.getStatusCode().is2xxSuccessful())
.withFailMessage("Register falló. Body: %s", res.getBody())
.isTrue();

JsonNode data = om.readTree(res.getBody()).path("data");
assertThat(data.path("token").asText(null))
.withFailMessage("Register no devolvió data.token. Body: %s", res.getBody())
.isNotBlank();
assertThat(data.path("email").asText(null)).isEqualTo(expectedEmail);
}
}