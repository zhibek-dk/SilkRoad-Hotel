package com.example.demo.service;

import com.example.demo.model.HotelRoom;
import java.util.List;

public interface RoomCrud {
    List<HotelRoom> getAllRooms();
    HotelRoom getRoomById(int roomNumber);
    HotelRoom addRoom(HotelRoom room);
    void updateRoom(int roomNumber, HotelRoom updatedRoom);
    void deleteRoom(int roomNumber);
}
