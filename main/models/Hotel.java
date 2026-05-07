package main.models;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Hotel implements Serializable {
    private static List<AbstractRoom> rooms = new ArrayList<>();
    private static List<AbstractRoom> availableRooms = new ArrayList<>();
    private static List<Guest> guests = new ArrayList<>();
    private static Map<AbstractRoom, Guest> reservations = new HashMap<>();
    private static Map<Guest, AbstractRoom> guestToRoom = new HashMap<>();
    private static Map<AbstractRoom, List<Guest>> roomOccupancyHistory = new HashMap<>();

    public Hotel(int numberOfRooms, int roomPrice) {
        init(numberOfRooms, roomPrice);
    }

    public Hotel() {}

    private void init(int numberOfRooms, int roomPrice) {
        for (int i = 0; i < numberOfRooms; i++) {
            if (i % 2 == 0) {
                SimpleRoom simpleRoom = new SimpleRoom(i + 1, roomPrice);
                rooms.add(simpleRoom);
                availableRooms.add(simpleRoom);
            } else {
                BusinessRoom businessRoom = new BusinessRoom(i + 1, roomPrice);
                rooms.add(businessRoom);
                availableRooms.add(businessRoom);
            }
        }
    }


    public void guestRegistration(Scanner scanner) {
        printTitle("Guest registration");
        
        System.out.print("Enter guest name: ");
        String name = scanner.nextLine();

        System.out.print("Enter guest surname: ");
        String surname = scanner.nextLine();

        Guest guest = new Guest(name, surname);

        onboardGuest(guest);
    }

    public void checkOutGuest(Scanner scanner) {
        printTitle("Check out guest");
        
        if (guests.isEmpty()) {
            System.out.println("No guests to check out.");

            return;
        }
        
        listGuests();

        scanForBadInput(scanner);

        int guestIndex = scanner.nextInt();

        if (guestIndex < 0 || guestIndex > guests.size()) {
            System.out.println("Invalid guest index: " + guestIndex);
            
            checkOutGuest(scanner);
            return;
        }

        Guest guest = guests.get(guestIndex - 1);

        checkOutGuest(guest);
    }

    public void reviewRoomAvailability() {
        printTitle("Room availability:");
        
        showOccupiedRooms();
        showUnoccupiedRooms();
    }

    public void roomOccupancyHistoryAndStatus(Scanner scanner) {
        printTitle("Room occupancy history and status:");
        
        listRooms();

        System.out.print("Select a room to view: ");
        scanForBadInput(scanner);

        int roomIndex = scanner.nextInt();

        if (roomIndex < 0 || roomIndex > rooms.size()) {
            System.out.println("Invalid room index: " + roomIndex);
            
            roomOccupancyHistoryAndStatus(scanner);
            return;
        }

        AbstractRoom room = rooms.get(roomIndex - 1);

        displayOccupancyHistory(room);
    }

    public void roomOccupancyReport() {
        printTitle("Room occupancy report");

        Map<AbstractRoom, Integer> occupancyCount = new HashMap<>();
        for (AbstractRoom room : rooms) {
            occupancyCount.put(room, roomOccupancyHistory.getOrDefault(room, new ArrayList<>()).size());
        }

        printDashes(52);
        System.out.printf("%-15s | %-20s | %-15s%n", "Room number", "Times occupied", "Total profit");
        printDashes(52);
        occupancyCount.entrySet().stream()
            .sorted((entry1, entry2) -> {
                if (Integer.compare(entry2.getValue(), entry1.getValue()) == 0) {
                    return Integer.compare(entry1.getKey().roomNumber, entry2.getKey().roomNumber);
                }

                return Integer.compare(entry2.getValue(), entry1.getValue());
            })
            .forEach((Map.Entry<AbstractRoom, Integer> entry) -> {
                AbstractRoom room = entry.getKey();
                int count = entry.getValue();

                System.out.printf("%-15d | %-20d | %-15.2f%n", room.roomNumber, count, count * room.price);
            });

            printDashes(52);
    }

    public List<String> getAvailableActions() {
        List<String> actions = new ArrayList<>();
        actions.add("Guest registration");
        actions.add("Check-out guest");
        actions.add("Review room availability");
        actions.add("Room occupancy history and status");
        actions.add("Room occupancy report");
        actions.add("Exit");

        return actions;
    }

    private void displayOccupancyHistory(AbstractRoom room) {
        List<Guest> occupancyHistory = roomOccupancyHistory.get(room);

        if (occupancyHistory == null || occupancyHistory.isEmpty()) {
            printTitle("No occupancy history for this room.");

            return;
        }

        printTitle("Occupancy history");

        printDashes(27);
        occupancyHistory.forEach(guest -> System.out.printf("%-5d | %-20s%n", (occupancyHistory.indexOf(guest) + 1), guest.toString()));
        printDashes(27);

        String currentStatus = availableRooms.contains(room) ? "unoccupied" : "occupied";
        printTitle(String.format("Current status: %s", currentStatus));
    }

    private void listRooms() {
        printTitle("Rooms");
        printDashes(27);
        rooms.forEach(room -> System.out.printf("%-5d | %-20s%n", room.roomNumber, room.getClass().getSimpleName()));
        printDashes(27);
    }

    private void scanForBadInput(Scanner scanner) {
        while(!scanner.hasNextInt()) {
            String badInput = scanner.next();
                    
            System.out.println("Invalid input: " + badInput + ", try again.");
        }
    }

    private void showUnoccupiedRooms() {
        printTitle("Unoccupied rooms");

        if (availableRooms.isEmpty()) {
            System.out.println("No unoccupied rooms.");

            printDashes(16);
            return;
        }

        printDashes(17);
        System.out.printf("%-15s%n", "Room number");
        printDashes(17);
        for (AbstractRoom room : availableRooms) {
            System.out.printf("%-15d%n", room.roomNumber);
        }
        printDashes(17);
    }

    private void showOccupiedRooms() {
        printTitle("Occupied rooms");

        if (reservations.isEmpty()) {
            System.out.println("No occupied rooms.");

            printDashes(14);
            return;
        } 

        printDashes(33);
        System.out.printf("%-11s | %-20s%n", "Room number", "Guest");
        printDashes(33);
        for (Map.Entry<AbstractRoom, Guest> entry : reservations.entrySet()) {
            AbstractRoom room = entry.getKey();
            Guest guest = entry.getValue();

            System.out.printf("%-11d | %-20s%n", room.roomNumber, guest.toString());
        }
        printDashes(33);
    }

    private void checkOutGuest(Guest guest) {
        AbstractRoom room = guestToRoom.get(guest);

        reservations.remove(room);
        guestToRoom.remove(guest);
        guests.remove(guest);

        addToAvailableRooms(room);

        System.out.println(String.format("Guest %s has checked out of room %d", guest.toString(), room.roomNumber));
    }

    private void addToAvailableRooms(AbstractRoom room) {
        availableRooms.add(room);

        if (availableRooms.size() > 1) {
            for (var r : availableRooms) {
                System.out.println(String.format("Available room: %d", r.roomNumber));
            }
            availableRooms.sort((AbstractRoom o1, AbstractRoom o2) -> Integer.compare(o1.roomNumber, o2.roomNumber));
        }
    }

    private void listGuests() {
        printTitle("List of guests");

        int index = 1;
        printDashes(37);
        System.out.printf("%-5s | %-15s | %-15s%n", "Index", "Name", "Surname");
        for (Guest guest : guests) {
            System.out.printf("%-5d | %-15s | %-15s%n", index, guest.getName(), guest.getSurname());

            index++;
        }

        printDashes(37);
    }

    private void onboardGuest(Guest guest) {
        if (availableRooms.isEmpty()) {
            System.out.println("Registration failed. No available rooms.");
            return;
        }

        AbstractRoom room = availableRooms.get(0);
        guests.add(guest);
        reservations.put(room, guest);
        guestToRoom.put(guest, room);
        availableRooms.remove(room);

        roomOccupancyHistory.putIfAbsent(room, new ArrayList<>());
        roomOccupancyHistory.get(room).add(guest);

        System.out.println("\nGuest " + guest.getName() + " " + guest.getSurname() + " has been registered to room " + room.roomNumber);
    }

     private void printTitle(String title) {
        System.out.println();
        printDashes(title.length());
        System.out.println(title);
        printDashes(title.length());
    }

    public static void printDashes(int count) {
        for (int i = 0; i < count; i++) {
            System.out.print("-");
        }
        System.out.println();
    }

    public static void saveData() {
        try (ObjectOutputStream writer = new ObjectOutputStream(new FileOutputStream("rooms.ser"))){
            writer.writeObject(rooms);
        } catch (Exception e) {
            System.err.println("Failed to save rooms data: " + e.getMessage());
        }

        try (ObjectOutputStream writer = new ObjectOutputStream(new FileOutputStream("availableRooms.ser"))){
            writer.writeObject(availableRooms);
        } catch (Exception e) {
            System.err.println("Failed to save available rooms data: " + e.getMessage());
        }

        try (ObjectOutputStream writer = new ObjectOutputStream(new FileOutputStream("guests.ser"))){
            writer.writeObject(guests);
        } catch (Exception e) {
            System.err.println("Failed to save guests data: " + e.getMessage());
        }

        try (ObjectOutputStream writer = new ObjectOutputStream(new FileOutputStream("reservations.ser"))){
            writer.writeObject(reservations);
        } catch (Exception e) {
            System.err.println("Failed to save reservations data: " + e.getMessage());
        }

        try (ObjectOutputStream writer = new ObjectOutputStream(new FileOutputStream("guestToRoom.ser"))){
            writer.writeObject(guestToRoom);
        } catch (Exception e) {
            System.err.println("Failed to save guest to room data: " + e.getMessage());
        }

        try (ObjectOutputStream writer = new ObjectOutputStream(new FileOutputStream("roomOccupancyHistory.ser"))){
            writer.writeObject(roomOccupancyHistory);
        } catch (Exception e) {
            System.err.println("Failed to save room occupancy history data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static boolean readData() {
        if (!new File("rooms.ser").exists() &&
            !new File("availableRooms.ser").exists() &&
            !new File("guests.ser").exists() &&
            !new File("reservations.ser").exists() &&
            !new File("guestToRoom.ser").exists() &&
            !new File("roomOccupancyHistory.ser").exists()) {
                return false;
        }

        try (ObjectInputStream reader = new ObjectInputStream(new FileInputStream("rooms.ser"))){
            rooms = (List<AbstractRoom>) reader.readObject();
        } catch (Exception e) {
            System.err.println("Failed to read rooms data: " + e.getMessage());
        }

        try (ObjectInputStream reader = new ObjectInputStream(new FileInputStream("availableRooms.ser"))){
            availableRooms = (List<AbstractRoom>) reader.readObject();
        } catch (Exception e) {
            System.err.println("Failed to read available rooms data: " + e.getMessage());
        }

        try (ObjectInputStream reader = new ObjectInputStream(new FileInputStream("guests.ser"))){
            guests = (List<Guest>) reader.readObject();
        } catch (Exception e) {
            System.err.println("Failed to read guests data: " + e.getMessage());
        }

        try (ObjectInputStream reader = new ObjectInputStream(new FileInputStream("reservations.ser"))){
            reservations = (Map<AbstractRoom, Guest>) reader.readObject();
        } catch (Exception e) {
            System.err.println("Failed to read reservations data: " + e.getMessage());
        }

        try (ObjectInputStream reader = new ObjectInputStream(new FileInputStream("guestToRoom.ser"))){
            guestToRoom = (Map<Guest, AbstractRoom>) reader.readObject();
        } catch (Exception e) {
            System.err.println("Failed to read guest to room data: " + e.getMessage());
        }

        try (ObjectInputStream reader = new ObjectInputStream(new FileInputStream("roomOccupancyHistory.ser"))){
            roomOccupancyHistory = (Map<AbstractRoom, List<Guest>>) reader.readObject();
        } catch (Exception e) {
            System.err.println("Failed to read room occupancy history data: " + e.getMessage());
        }

        return true;
    }

    public static boolean isRoomsEmpty() {
        return rooms.isEmpty();
    }
}