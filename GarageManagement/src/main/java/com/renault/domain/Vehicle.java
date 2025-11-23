package com.renault.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.renault.domain.enumeration.FuelType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * A Vehicle.
 */
@Entity
@Table(name = "vehicle")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Vehicle implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "brand", nullable = false)
    private String brand;

    @NotNull
    @Column(name = "model", nullable = false)
    private String model;

    @NotNull
    @Column(name = "manufacture_year", nullable = false)
    private Integer manufactureYear;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "fuel_type", nullable = false)
    private FuelType fuelType;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "vehicle")
    @JsonIgnoreProperties(value = { "vehicle" }, allowSetters = true)
    private Set<Accessory> accessories = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "openingTimes", "vehicles" }, allowSetters = true)
    private Garage garage;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Vehicle id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBrand() {
        return this.brand;
    }

    public Vehicle brand(String brand) {
        this.setBrand(brand);
        return this;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return this.model;
    }

    public Vehicle model(String model) {
        this.setModel(model);
        return this;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public Integer getManufactureYear() {
        return this.manufactureYear;
    }

    public Vehicle manufactureYear(Integer manufactureYear) {
        this.setManufactureYear(manufactureYear);
        return this;
    }

    public void setManufactureYear(Integer manufactureYear) {
        this.manufactureYear = manufactureYear;
    }

    public FuelType getFuelType() {
        return this.fuelType;
    }

    public Vehicle fuelType(FuelType fuelType) {
        this.setFuelType(fuelType);
        return this;
    }

    public void setFuelType(FuelType fuelType) {
        this.fuelType = fuelType;
    }

    public Set<Accessory> getAccessories() {
        return this.accessories;
    }

    public void setAccessories(Set<Accessory> accessories) {
        if (this.accessories != null) {
            this.accessories.forEach(i -> i.setVehicle(null));
        }
        if (accessories != null) {
            accessories.forEach(i -> i.setVehicle(this));
        }
        this.accessories = accessories;
    }

    public Vehicle accessories(Set<Accessory> accessories) {
        this.setAccessories(accessories);
        return this;
    }

    public Vehicle addAccessory(Accessory accessory) {
        this.accessories.add(accessory);
        accessory.setVehicle(this);
        return this;
    }

    public Vehicle removeAccessory(Accessory accessory) {
        this.accessories.remove(accessory);
        accessory.setVehicle(null);
        return this;
    }

    public Garage getGarage() {
        return this.garage;
    }

    public void setGarage(Garage garage) {
        this.garage = garage;
    }

    public Vehicle garage(Garage garage) {
        this.setGarage(garage);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Vehicle)) {
            return false;
        }
        return getId() != null && getId().equals(((Vehicle) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Vehicle{" +
            "id=" + getId() +
            ", brand='" + getBrand() + "'" +
            ", model='" + getModel() + "'" +
            ", manufactureYear=" + getManufactureYear() +
            ", fuelType='" + getFuelType() + "'" +
            "}";
    }
}
