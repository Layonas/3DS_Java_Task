package main.models;

import java.io.Serializable;
import java.util.Objects;

public abstract class AbstractRoom implements Serializable{
    protected int roomNumber;
    protected double price;

    public AbstractRoom(int roomNumber, double price) {
        this.roomNumber = roomNumber;
        this.price = price;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        AbstractRoom room = (AbstractRoom) obj;
        return Objects.equals(roomNumber, room.roomNumber) && Objects.equals(price, room.price);
    }

    @Override
    public int hashCode() {
        return Objects.hash(roomNumber, price);
    }


}
