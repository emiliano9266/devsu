package com.devsu.person.domain.model;

import com.devsu.person.domain.exception.BusinessRuleException;
import lombok.Getter;

import static com.devsu.person.domain.validation.DomainValidator.requireNonNull;
import static com.devsu.person.domain.validation.DomainValidator.requireText;

@Getter
public abstract class Person {
    public static final int MIN_AGE = 18;
    public static final int MAX_AGE = 110;

    private final Long id;
    private String name;
    private Gender gender;
    private Integer age;
    private String identification;
    private String address;
    private String phone;

    protected Person(Long id, String name, Gender gender, Integer age, String identification,
                     String address, String phone) {
        this.id = id;
        updatePersonalData(name, gender, age, identification, address, phone);
    }

    public final void updatePersonalData(String name, Gender gender, Integer age, String identification,
                                         String address, String phone) {
        this.name = requireText(name, "name");
        this.gender = requireNonNull(gender, "gender");
        this.age = validateAge(age);
        this.identification = requireText(identification, "identification");
        this.address = requireText(address, "address");
        this.phone = requireText(phone, "phone");
    }

    private static Integer validateAge(Integer age) {
        requireNonNull(age, "age");
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new BusinessRuleException("La edad debe estar entre " + MIN_AGE + " y " + MAX_AGE);
        }
        return age;
    }
}
