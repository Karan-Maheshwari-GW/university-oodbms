package com.university.oodbms.dto;

import com.university.oodbms.domain.Address;

public record AddressDto(String street, String city, String country) {

    public static AddressDto from(Address a) {
        return a == null ? null : new AddressDto(a.getStreet(), a.getCity(), a.getCountry());
    }

    public Address toEntity() {
        return new Address(street, city, country);
    }

    public static Address toEntity(AddressDto dto) {
        return dto == null ? null : dto.toEntity();
    }
}
