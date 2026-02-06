package com.mybuz.activity.model;

import jakarta.persistence.*;
import java.time.Duration;

@Entity
@DiscriminatorValue("Call")
public class Call extends Activity {

    @Column(name = "call_direction", length = 20)
    private String callDirection; // Inbound, Outbound

    @Column(name = "call_duration")
    private Duration callDuration;

    @Column(name = "call_result", length = 100)
    private String callResult; // Held, No Answer, Busy, Failed, etc.

    @Column(name = "phone_number", length = 50)
    private String phoneNumber;

    // Getters and Setters
    public String getCallDirection() {
        return callDirection;
    }

    public void setCallDirection(String callDirection) {
        this.callDirection = callDirection;
    }

    public Duration getCallDuration() {
        return callDuration;
    }

    public void setCallDuration(Duration callDuration) {
        this.callDuration = callDuration;
    }

    public String getCallResult() {
        return callResult;
    }

    public void setCallResult(String callResult) {
        this.callResult = callResult;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
