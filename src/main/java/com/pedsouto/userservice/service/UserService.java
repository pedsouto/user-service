package com.pedsouto.userservice.service;

import com.pedsouto.userservice.dto.AddressDto;
import com.pedsouto.userservice.dto.PhoneDto;
import com.pedsouto.userservice.dto.UserDto;
import com.pedsouto.userservice.entity.Address;
import com.pedsouto.userservice.entity.Phone;
import com.pedsouto.userservice.entity.User;
import com.pedsouto.userservice.exception.ConflictException;
import com.pedsouto.userservice.exception.ResourceNotFoundException;
import com.pedsouto.userservice.exception.UnauthorizedException;
import com.pedsouto.userservice.mapper.UserMapper;
import com.pedsouto.userservice.repository.AddressRepository;
import com.pedsouto.userservice.repository.PhoneRepository;
import com.pedsouto.userservice.repository.UserRepository;
import com.pedsouto.userservice.security.JwtUtil;
import io.jsonwebtoken.JwtException;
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
    private final AddressRepository addressRepository;
    private final PhoneRepository phoneRepository;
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

    @Transactional
    public UserDto updateUser(String token, UserDto userDto) {
        User user = findAuthenticatedUser(token);

        if (userDto.email() != null && !userDto.email().equals(user.getEmail())) {
            checkEmailAvailability(userDto.email());
        }

        userMapper.updateUser(userDto, user);

        if (userDto.password() != null) {
            user.setPassword(passwordEncoder.encode(userDto.password()));
        }

        return userMapper.toDto(userRepository.save(user));
    }

    @Transactional
    public AddressDto updateAddress(String token, Long addressId, AddressDto addressDto) {
        User user = findAuthenticatedUser(token);

        Address address = addressRepository.findByIdAndUserId(addressId, user.getId()).orElseThrow(() -> new ResourceNotFoundException("Endereço não encontrado: " + addressId));

        userMapper.updateAddress(addressDto, address);

        return userMapper.toDto(addressRepository.save(address));
    }

    @Transactional
    public PhoneDto updatePhone(String token, Long phoneId, PhoneDto phoneDto) {
        User user = findAuthenticatedUser(token);

        Phone phone = phoneRepository.findByIdAndUserId(phoneId, user.getId()).orElseThrow(() -> new ResourceNotFoundException("Telefone não encontrado: " + phoneId));

        userMapper.updatePhone(phoneDto, phone);

        return userMapper.toDto(phoneRepository.save(phone));
    }

    private User findAuthenticatedUser(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Token inválido");
        }

        try {
            String username = jwtUtil.extractUsername(authorizationHeader.substring(7).trim());

            return userRepository.findByEmail(username).orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));

        } catch (JwtException | IllegalArgumentException e) {
            throw new UnauthorizedException("Token inválido", e);
        }
    }
}
