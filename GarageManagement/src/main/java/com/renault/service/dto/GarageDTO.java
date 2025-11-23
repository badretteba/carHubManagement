package com.renault.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;
import java.util.Set;

/**
 * A DTO for the {@link com.renault.domain.Garage} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class GarageDTO implements Serializable {

    private Long id;

    @NotNull
    private String name;

    @NotNull
    private String address;

    @NotNull
    private String telephone;

    @NotNull
    private String email;

    private Set<OpeningTimeDTO> openingTimes;

    private Set<VehicleDTO> vehicles;

    public Set<VehicleDTO> getVehicles() {
        return vehicles;
    }

    public void setVehicles(Set<VehicleDTO> vehicles) {
        this.vehicles = vehicles;
    }

    public Set<OpeningTimeDTO> getOpeningTimes() {
        return openingTimes;
    }

    public void setOpeningTimes(Set<OpeningTimeDTO> openingTimes) {
        this.openingTimes = openingTimes;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GarageDTO)) {
            return false;
        }

        GarageDTO garageDTO = (GarageDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, garageDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "GarageDTO{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", address='" + getAddress() + "'" +
            ", telephone='" + getTelephone() + "'" +
            ", email='" + getEmail() + "'" +
            "}";
    }
}
