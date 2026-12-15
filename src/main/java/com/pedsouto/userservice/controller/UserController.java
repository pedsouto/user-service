package com.pedsouto.userservice.controller;

import com.pedsouto.userservice.dto.AddressDto;
import com.pedsouto.userservice.dto.PhoneDto;
import com.pedsouto.userservice.dto.UserDto;
import com.pedsouto.userservice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserDto> createUser(@RequestBody UserDto userDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(userDto));
    }

    @PostMapping("/login")
    public ResponseEntity<String> authenticateUser(@RequestBody UserDto userDto) {
        return ResponseEntity.ok(userService.authenticateUser(userDto));
    }

    @GetMapping
    public ResponseEntity<UserDto> findAuthenticatedUser(@RequestHeader("Authorization") String authorizationHeader) {
        return ResponseEntity.ok(userService.findAuthenticatedUser(authorizationHeader));
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAuthenticatedUser(@RequestHeader("Authorization") String authorizationHeader) {
        userService.deleteAuthenticatedUser(authorizationHeader);
        return ResponseEntity.noContent().build();
    }

    @PutMapping
    public ResponseEntity<UserDto> updateUser(@RequestBody UserDto userDto, @RequestHeader("Authorization") String authorizationHeader) {
        return ResponseEntity.ok(userService.updateUser(authorizationHeader, userDto));
    }

    @PutMapping("/address/{addressId}")
    public ResponseEntity<AddressDto> updateAddress(@PathVariable Long addressId, @RequestBody AddressDto addressDto, @RequestHeader("Authorization") String authorizationHeader) {
        return ResponseEntity.ok(userService.updateAddress(authorizationHeader, addressId, addressDto));
    }

    @PutMapping("/phone/{phoneId}")
    public ResponseEntity<PhoneDto> updatePhone(@PathVariable Long phoneId, @RequestBody PhoneDto phoneDto, @RequestHeader("Authorization") String authorizationHeader) {
        return ResponseEntity.ok(userService.updatePhone(authorizationHeader, phoneId, phoneDto));
    }

    @PostMapping("/address")
    public ResponseEntity<AddressDto> createAddress(@RequestBody AddressDto addressDto, @RequestHeader("Authorization") String authorizationHeader) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createAddress(authorizationHeader, addressDto));
    }

    @PostMapping("/phone")
    public ResponseEntity<PhoneDto> createPhone(@RequestBody PhoneDto phoneDto, @RequestHeader("Authorization") String authorizationHeader) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createPhone(authorizationHeader, phoneDto));
    }
}
