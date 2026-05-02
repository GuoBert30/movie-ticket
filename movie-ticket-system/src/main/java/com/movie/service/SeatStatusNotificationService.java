package com.movie.service;

import com.movie.dto.SeatStatusMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SeatStatusNotificationService {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    public void notifySeatsLocked(Long scheduleId, List<Long> seatIds) {
        SeatStatusMessage message = SeatStatusMessage.seatsLocked(scheduleId, seatIds);
        messagingTemplate.convertAndSend("/topic/schedule/" + scheduleId, message);
    }

    public void notifySeatsUnlocked(Long scheduleId, List<Long> seatIds) {
        SeatStatusMessage message = SeatStatusMessage.seatsUnlocked(scheduleId, seatIds);
        messagingTemplate.convertAndSend("/topic/schedule/" + scheduleId, message);
    }

    public void notifySeatsSold(Long scheduleId, List<Long> seatIds) {
        SeatStatusMessage message = SeatStatusMessage.seatsSold(scheduleId, seatIds);
        messagingTemplate.convertAndSend("/topic/schedule/" + scheduleId, message);
    }
}
