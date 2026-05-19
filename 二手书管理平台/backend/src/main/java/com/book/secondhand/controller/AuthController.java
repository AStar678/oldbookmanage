package com.book.secondhand.controller;

import com.book.secondhand.common.Result;
import com.book.secondhand.dto.LoginRequest;
import com.book.secondhand.service.AuthService;
import com.book.secondhand.vo.LoginVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }
}
