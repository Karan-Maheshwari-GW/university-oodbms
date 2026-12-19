package com.university.oodbms.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Complex-object attribute (value object) stored inside its owner. */
@Embeddable
public class Address {

    @Column(name = "street", length = 150)
    private String street;

    @Column(name = "city", length = 80)
    private String city;

    @Column(name = "country", length = 80)
    private String country;

    protected Address() {
    }

    public Address(String street, String city, String country) {
        this.street = street;
        this.city = city;
        this.country = country;
    }

    public String getStreet() {
        return street;
    }

    public String getCity() {
        return city;
    }

    public String getCountry() {
        return country;
    }
}
