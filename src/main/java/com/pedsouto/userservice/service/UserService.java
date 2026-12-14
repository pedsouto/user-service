package com.pedsouto.userservice.service;

import com.pedsouto.userservice.dto.UserDto;
import com.pedsouto.userservice.entity.User;
import com.pedsouto.userservice.exception.ConflictException;
import com.pedsouto.userservice.exception.ResourceNotFoundException;
import com.pedsouto.userservice.exception.UnauthorizedException;
import com.pedsouto.userservice.mapper.UserMapper;
import com.pedsouto.userservice.repository.UserRepository;
import com.pedsouto.userservice.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    public UserDto createUser(UserDto userDto) {
        checkEmailAvailability(userDto.email());

        User user = userMapper.toEntity(userDto);
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        return userMapper.toDto(userRepository.save(user));
    }

    public String authenticateUser(UserDto userDto) {
        try {
            var authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(userDto.email(), userDto.password()));

            return "Bearer " + jwtUtil.generateToken(authentication.getName());

        } catch (AuthenticationException e) {
            throw new UnauthorizedException("Usuário ou senha inválidos", e);
        }
    }

    public void checkEmailAvailability(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("E-mail já cadastrado: " + email);
        }
    }

    public UserDto findUserByEmail(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("E-mail não encontrado: " + email));

        return userMapper.toDto(user);
    }

    @Transactional
    public void deleteUserByEmail(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("E-mail não encontrado: " + email));

        userRepository.delete(user);
    }
}
