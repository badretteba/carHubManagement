package com.renault.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * A Garage.
 */
@Entity
@Table(name = "garage")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Garage implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "name", nullable = false)
    private String name;

    @NotNull
    @Column(name = "address", nullable = false)
    private String address;

    @NotNull
    @Column(name = "telephone", nullable = false)
    private String telephone;

    @NotNull
    @Column(name = "email", nullable = false)
    private String email;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "garage")
    @JsonIgnoreProperties(value = { "garage" }, allowSetters = true)
    private Set<OpeningTime> openingTimes = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "garage")
    @JsonIgnoreProperties(value = { "accessories", "garage" }, allowSetters = true)
    private Set<Vehicle> vehicles = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Garage id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public Garage name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return this.address;
    }

    public Garage address(String address) {
        this.setAddress(address);
        return this;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getTelephone() {
        return this.telephone;
    }

    public Garage telephone(String telephone) {
        this.setTelephone(telephone);
        return this;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return this.email;
    }

    public Garage email(String email) {
        this.setEmail(email);
        return this;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<OpeningTime> getOpeningTimes() {
        return this.openingTimes;
    }

    public void setOpeningTimes(Set<OpeningTime> openingTimes) {
        if (this.openingTimes != null) {
            this.openingTimes.forEach(i -> i.setGarage(null));
        }
        if (openingTimes != null) {
            openingTimes.forEach(i -> i.setGarage(this));
        }
        this.openingTimes = openingTimes;
    }

    public Garage openingTimes(Set<OpeningTime> openingTimes) {
        this.setOpeningTimes(openingTimes);
        return this;
    }

    public Garage addOpeningTime(OpeningTime openingTime) {
        this.openingTimes.add(openingTime);
        openingTime.setGarage(this);
        return this;
    }

    public Garage removeOpeningTime(OpeningTime openingTime) {
        this.openingTimes.remove(openingTime);
        openingTime.setGarage(null);
        return this;
    }

    public Set<Vehicle> getVehicles() {
        return this.vehicles;
    }

    public void setVehicles(Set<Vehicle> vehicles) {
        if (this.vehicles != null) {
            this.vehicles.forEach(i -> i.setGarage(null));
        }
        if (vehicles != null) {
            vehicles.forEach(i -> i.setGarage(this));
        }
        this.vehicles = vehicles;
    }

    public Garage vehicles(Set<Vehicle> vehicles) {
        this.setVehicles(vehicles);
        return this;
    }

    public Garage addVehicles(Vehicle vehicle) {
        this.vehicles.add(vehicle);
        vehicle.setGarage(this);
        return this;
    }

    public Garage removeVehicles(Vehicle vehicle) {
        this.vehicles.remove(vehicle);
        vehicle.setGarage(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Garage)) {
            return false;
        }
        return getId() != null && getId().equals(((Garage) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Garage{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", address='" + getAddress() + "'" +
            ", telephone='" + getTelephone() + "'" +
            ", email='" + getEmail() + "'" +
            "}";
    }
}
