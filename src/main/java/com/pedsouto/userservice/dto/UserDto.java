package com.pedsouto.userservice.dto;

import java.util.List;

public record UserDto(String name, String email, String password, List<AddressDto> addresses, List<PhoneDto> phones) {
}
