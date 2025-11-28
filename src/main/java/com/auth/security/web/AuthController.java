

	package com.auth.security.web;


import com.auth.security.web.dto.ApiResponse;
import com.auth.security.web.dto.AuthResponse;
import com.auth.security.web.dto.LoginRequest;
import com.auth.security.web.dto.RegisterRequest;
import com.auth.security.application.AuthService;
import com.auth.security.application.LogoutService;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

	@RestController
	@RequestMapping("/api/auth")
	public class AuthController {

		private final LogoutService logoutService;
		private final  AuthService auth;
		public AuthController(AuthService auth, LogoutService logoutService) {
		    this.auth = auth;
		    this.logoutService = logoutService;
		}




		    @PostMapping("/register")
		    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest req) {
		        AuthResponse data = auth.register(req);
		        return ResponseEntity.ok(
		            new ApiResponse<>(200, "Usuario registrado correctamente", data)
		        );
		    }

		    @PostMapping("/login")
		    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest req) {
		        AuthResponse data = auth.login(req);
		        return ResponseEntity.ok(
		            new ApiResponse<>(200, "Inicio de sesión exitoso", data)
		        );
		    }

		    @PostMapping("/logout")
		    public ResponseEntity<ApiResponse<Void>> logout() {
		        return ResponseEntity.ok(
		            new ApiResponse<>(200, "Sesión cerrada correctamente", null)
		        );
		    }
		}

