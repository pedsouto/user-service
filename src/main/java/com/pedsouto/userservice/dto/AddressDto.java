package com.pedsouto.userservice.dto;

public record AddressDto(String street, Long number, String complement, String city, String state, String zipCode) {
}
