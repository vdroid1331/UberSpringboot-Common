package com.example.contracts;

/** @param deliveryCode only for the sender, who gives it to the recipient. The driver needs it to end the trip */
public record ParcelDetails(String recipientName, String recipientPhone, String description, String deliveryCode) {
}
