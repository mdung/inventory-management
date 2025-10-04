package com.inventory.masterdata.application.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WarehouseResponse {
    private UUID id;
    private String code;
    private String name;
    private String description;
    private String address;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private String phone;
    private String email;
    private String contactPerson;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Explicit builder alternative if Lombok processing is unavailable in some environments
    public static WarehouseResponse of(
            java.util.UUID id,
            String code,
            String name,
            String description,
            String address,
            String city,
            String state,
            String country,
            String postalCode,
            String phone,
            String email,
            String contactPerson,
            Boolean isActive,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {
        WarehouseResponse wr = new WarehouseResponse();
        wr.setId(id);
        wr.setCode(code);
        wr.setName(name);
        wr.setDescription(description);
        wr.setAddress(address);
        wr.setCity(city);
        wr.setState(state);
        wr.setCountry(country);
        wr.setPostalCode(postalCode);
        wr.setPhone(phone);
        wr.setEmail(email);
        wr.setContactPerson(contactPerson);
        wr.setIsActive(isActive);
        wr.setCreatedAt(createdAt);
        wr.setUpdatedAt(updatedAt);
        return wr;
    }
}
