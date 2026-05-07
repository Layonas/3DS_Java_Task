package main.models;

import java.io.Serializable;
import java.util.Objects;

public class Guest implements Serializable{
    private String name;
    private String surname;

    public Guest(String name, String surname) {
        this.name = name;
        this.surname = surname;
    }

    

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSurname() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    @Override
    public String toString() {
        return name + " " + surname;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Guest guest = (Guest) obj;
        return Objects.equals(name, guest.name) && Objects.equals(surname, guest.surname);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, surname);
    }


}
