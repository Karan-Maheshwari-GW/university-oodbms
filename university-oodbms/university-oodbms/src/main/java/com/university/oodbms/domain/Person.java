package com.university.oodbms.domain;

import java.time.LocalDate;
import java.time.Period;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

/**
 * OODBMS concept: INHERITANCE (superclass).
 * Person is the general class; Teacher and Student are specialised subclasses.
 * Mapped as class-table inheritance: person (shared state) + one table per subclass (specialised state).
 *
 * OODBMS concept: ENCAPSULATION - state is private, changed only through behaviour methods.
 */
@Entity
@Table(name = "person")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Person extends BaseObject {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "email", nullable = false, length = 150)
    private String email;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Embedded
    private Address address;

    protected Person() {
    }

    protected Person(String name, String email, LocalDate dateOfBirth, Address address) {
        this.name = name;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
        this.address = address;
    }

    /** Polymorphic operation: every subclass answers differently. */
    public abstract String getRole();

    public String describe() {
        return getRole() + ": " + name + " <" + email + ">";
    }

    public void updateProfile(String name, String email, LocalDate dateOfBirth, Address address) {
        this.name = name;
        this.email = email;
        this.dateOfBirth = dateOfBirth;
        this.address = address;
    }

    public void rename(String newName) {
        this.name = newName;
    }

    public int getAge() {
        return dateOfBirth == null ? 0 : Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public Address getAddress() {
        return address;
    }
}
