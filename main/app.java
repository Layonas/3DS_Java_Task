package main;

import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;
import main.models.Hotel;

public class app {
    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nSaving data...");
            Hotel.saveData();
            System.out.println("Data saved. Exiting");
        }));

        try (Scanner scanner = new Scanner(System.in)) {
            Hotel hotel;
            if (!Hotel.readData() || Hotel.isRoomsEmpty()) {
                System.out.print("Enter number of rooms: ");
                int numberOfRooms = scanner.nextInt();
    
                if (numberOfRooms % 2 != 0) {
                    throw new IllegalArgumentException("Number of rooms must be even");
                }
    
                System.out.print("Enter room price: ");
                int roomPrice = scanner.nextInt();
                scanner.nextLine();
    
                hotel = new Hotel(numberOfRooms, roomPrice);
            } else {
                hotel = new Hotel();
            }

            while(true) {
                printActions(hotel);

                System.out.print("Enter action number: ");

                if (scanner.hasNextInt()) {
                    int action = scanner.nextInt();
                    scanner.nextLine();
    
                    switch (action) {
                        case 1 -> hotel.guestRegistration(scanner);
                        case 2 -> hotel.checkOutGuest(scanner);
                        case 3 -> hotel.reviewRoomAvailability();
                        case 4 -> hotel.roomOccupancyHistoryAndStatus(scanner);
                        case 5 -> hotel.roomOccupancyReport();
                        case 6 -> System.exit(0);
                        default -> System.out.println("Invalid action");
                    }
                } else {
                    String badInput = scanner.next();

                    System.out.println("Invalid input: " + badInput);
                }
            }
        } catch(NoSuchElementException e) {}
    }

    public static void printActions(Hotel hotel) {
        Hotel.printDashes(41);
        System.out.printf("%-5s | %-25s%n", "ID", "Action");
        Hotel.printDashes(41);
        
        AtomicInteger index = new AtomicInteger(1);
        hotel.getAvailableActions().forEach(action -> {
            System.out.printf("%-5s | %-25s%n", index, action);

            index.set(index.get() + 1);
        });
        Hotel.printDashes(41);
    }
}
