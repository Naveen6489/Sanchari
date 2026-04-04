package com.uberapp.uber_backend.controller;

import com.uberapp.uber_backend.dto.LocationMessage;
import com.uberapp.uber_backend.service.DriverService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class WebSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final DriverService driverService;

    // Driver sends location → broadcast to all riders
    @MessageMapping("/driver.location")
    @SendTo("/topic/driver-locations")
    public LocationMessage updateDriverLocation(LocationMessage message) {
        // Update location in database
        driverService.updateLocation(
                message.getDriverId(),
                message.getLat(),
                message.getLng()
        );

        // Broadcast to all connected clients
        return message;
    }

    // Driver sends location for specific ride
    @MessageMapping("/ride.location")
    public void updateRideLocation(LocationMessage message) {
        // Send location update to specific rider
        messagingTemplate.convertAndSend(
                "/topic/ride/" + message.getRideId(),
                message
        );
    }

    // Send ride status update to rider
    public void sendRideStatusUpdate(Long rideId, String status) {
        LocationMessage message = new LocationMessage();
        message.setRideId(rideId);
        message.setStatus(status);
        messagingTemplate.convertAndSend(
                "/topic/ride/" + rideId,
                message
        );
    }
}