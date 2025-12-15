package com.example.service;

import com.example.entity.*;
import com.example.entity.enums.RoomType;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class Service {

    public List<Room> rooms = new ArrayList<>();
    public List<User> users = new ArrayList<>();
    public List<Booking> bookings = new ArrayList<>();

    public void setRoom(int roomNumber, RoomType roomType, int pricePerNight) {
        for (Room r : rooms) {
            if (r.roomNumber == roomNumber) {
                r.roomType = roomType;
                r.pricePerNight = pricePerNight;
                return;
            }
        }

        rooms.add(new Room(roomNumber, roomType, pricePerNight));
    }

    public void setUser(int userId, int balance) {
        for (User u : users) {
            if (u.userId == userId) {
                return;
            }
        }
        users.add(new User(userId, balance));
    }

    public void bookRoom(int userId, int roomNumber, LocalDate checkIn, LocalDate checkOut) {

        if (!checkOut.isAfter(checkIn)) {
            System.out.println("Invalid dates");
            return;
        }

        User user = null;
        for (User u : users) {
            if (u.userId == userId) {
                user = u;
                break;
            }
        }
        if (user == null) {
            System.out.println("User not found");
            return;
        }

        Room room = null;
        for (Room r : rooms) {
            if (r.roomNumber == roomNumber) {
                room = r;
                break;
            }
        }
        if (room == null) {
            System.out.println("Room not found");
            return;
        }

        for (Booking b : bookings) {
            if (b.roomNumber == roomNumber) {

                if (checkIn.isBefore(b.checkOut) && checkOut.isAfter(b.checkIn)) {
                    System.out.println("Room not available");
                    return;
                }
            }
        }

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        int totalPrice = (int) nights * room.pricePerNight;

        if (user.balance < totalPrice) {
            System.out.println("Not enough balance");
            return;
        }

        user.balance -= totalPrice;

        bookings.add(new Booking(
                user.userId,
                room.roomNumber,
                room.roomType,
                room.pricePerNight,
                checkIn,
                checkOut
        ));
    }

    public void printAll() {
        System.out.println("---- ROOMS ----");
        for (Room r : rooms.reversed()) {
            System.out.println("Room " + r.roomNumber +
                    " | " + r.roomType +
                    " | " + r.pricePerNight);
        }

        System.out.println("---- BOOKINGS ----");
        for (Booking b : bookings.reversed()) {

            System.out.println("User " + b.userId +
                    " Room " + b.roomNumber +
                    " (" + b.roomType + ")" +
                    " from " + b.checkIn +
                    " to " + b.checkOut +
                    " price/night=" + b.pricePerNight);
        }
    }

    public void printAllUsers() {
        System.out.println("---- USERS ----");
        for (User u : users.reversed()) {
            System.out.println("User " + u.userId +
                    " | balance = " + u.balance);
        }
    }
}
