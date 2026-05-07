package main.models;

public class BusinessRoom extends AbstractRoom {
    public BusinessRoom(int roomNumber, double price) {
        super(roomNumber, price * 1.5);
    }
}
