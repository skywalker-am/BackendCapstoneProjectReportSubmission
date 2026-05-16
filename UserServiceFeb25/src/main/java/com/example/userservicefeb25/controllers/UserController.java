package com.example.userservicefeb25.controllers;

import com.example.userservicefeb25.dtos.*;
import com.example.userservicefeb25.models.Token;
import com.example.userservicefeb25.models.User;
import com.example.userservicefeb25.services.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users") // localhost:8080/users/
public class UserController {
    private UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login") // localhost:8080/users/login
    public LoginResponseDto login(@RequestBody LoginRequestDto loginRequestDto) {
        // Implement login logic here
        Token token = userService.login(
                loginRequestDto.getEmail(),
                loginRequestDto.getPassword()
        );

        LoginResponseDto loginResponseDto = new LoginResponseDto();
        loginResponseDto.setTokenValue(token.getValue());

        return loginResponseDto;
    }

    @PostMapping("/signup")    //localhost:8080/users/signup
    public UserDto signUp(@RequestBody SignUpRequestDto signUpRequestDto) {
        // Implement sign-up logic here
        User user = userService.signUp(
                signUpRequestDto.getName(),
                signUpRequestDto.getEmail(),
                signUpRequestDto.getPassword()
        );


        return UserDto.fromModel(user);
    }

    @GetMapping("/logout") // localhost:8080/users/logout
    public ResponseEntity<Boolean> logOut(@RequestBody LogOutRequestDto logOutRequestDto ) {
        // Implement logout logic here
        Boolean aBoolean  = userService.logout(logOutRequestDto.getTokenValue());

        // If the token is not valid, we can return a 401 Unauthorized status
        ResponseEntity<Boolean> responseEntity = null;

        if(!aBoolean) {
            responseEntity = new ResponseEntity<>(
                    false,
                    HttpStatus.UNAUTHORIZED
            );
        }else{
            responseEntity = new ResponseEntity<>(
                    true,
                    HttpStatus.OK
            );
        }


       return responseEntity;
    }

    @GetMapping("/validate/{token}") // localhost:8080/users/validate/{token}
    public ResponseEntity<UserDto> validateToken(@PathVariable("token") String tokenValue) {
        // Implement token validation logic here

        User user = userService.validateToken(tokenValue);

        ResponseEntity<UserDto> responseEntity = null;

        if(user == null){
            responseEntity = new ResponseEntity<>(
                    null,
                    HttpStatus.UNAUTHORIZED
            );
        } else {
            responseEntity = new ResponseEntity<>(
                    UserDto.fromModel(user),
                    HttpStatus.OK
            );
        }

        return responseEntity;
    }
}
