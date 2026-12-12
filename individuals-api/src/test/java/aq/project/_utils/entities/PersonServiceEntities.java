package aq.project._utils.entities;

import aq.project.dto.*;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.UUID;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public abstract class PersonServiceEntities {

    public static LoginPersonRequestDto getLoginPersonRequestDto() {
        LoginPersonRequestDto loginPersonRequestDto = new LoginPersonRequestDto();

        loginPersonRequestDto.setEmail("test@mail.aq"); // See realm-config.json by: [Ctrl + F "username": "test"]
        loginPersonRequestDto.setPassword("123"); // See realm-config.json by: [Ctrl + F "username": "test"]

        return loginPersonRequestDto;
    }

    public static CreatePersonRequestDto getCreatePersonRequestDto() {
        CreatePersonRequestDto createPersonRequestDto = new CreatePersonRequestDto();

        createPersonRequestDto.setPersonKeycloakId(UUID.randomUUID());
        createPersonRequestDto.setUsername("person@post.aq");
        createPersonRequestDto.setPassword("password");
        createPersonRequestDto.setConfirmPassword("password");
        createPersonRequestDto.setFirstName("Firstname");
        createPersonRequestDto.setLastName("Lastname");
        createPersonRequestDto.setEmail("person@post.aq");
        createPersonRequestDto.setPhoneNumber("85858585858");
        createPersonRequestDto.setPassportNumber(UUID.randomUUID().toString());
        createPersonRequestDto.setCountry(getCountryDto());
        createPersonRequestDto.setAddress(getAddressDto());
        createPersonRequestDto.setActive(true);

        return createPersonRequestDto;
    }

    public static UpdatePersonRequestDto getUpdatePersonRequestDto() {
        UpdatePersonRequestDto updatePersonRequestDto = new UpdatePersonRequestDto();

        updatePersonRequestDto.setPersonKeycloakId(UUID.randomUUID());
        updatePersonRequestDto.setPassword("password");
        updatePersonRequestDto.setFirstName("Firstname");
        updatePersonRequestDto.setLastName("Lastname");
        updatePersonRequestDto.setPhoneNumber("85858585858");
        updatePersonRequestDto.setPassportNumber(UUID.randomUUID().toString());
        updatePersonRequestDto.setCountry(getCountryDto());
        updatePersonRequestDto.setAddress(getAddressDto());
        updatePersonRequestDto.setActive(true);

        return updatePersonRequestDto;
    }

    public static CountryDto getCountryDto() {
        CountryDto countryDto = new CountryDto();

        countryDto.setCode("ATA");
        countryDto.setName("Antarctica");

        return countryDto;
    }

    public static AddressDto getAddressDto() {
        AddressDto addressDto = new AddressDto();

        addressDto.setAddress("Address");
        addressDto.setCity("City");
        addressDto.setState("State");
        addressDto.setZipCode("ZipCode");

        return addressDto;
    }
}