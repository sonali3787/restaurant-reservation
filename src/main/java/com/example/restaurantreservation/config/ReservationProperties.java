package com.example.restaurantreservation.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "reservation")
public class ReservationProperties {
    private long cancellationMinutesBeforeSlot = 120;
    private List<LocalTime> slots = new ArrayList<>();

    public long getCancellationMinutesBeforeSlot() { return cancellationMinutesBeforeSlot; }
    public void setCancellationMinutesBeforeSlot(long value) { this.cancellationMinutesBeforeSlot = value; }
    public List<LocalTime> getSlots() { return slots; }
    public void setSlots(List<LocalTime> slots) { this.slots = slots; }
    
    
}
