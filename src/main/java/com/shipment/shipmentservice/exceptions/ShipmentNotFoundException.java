package com.shipment.shipmentservice.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ShipmentNotFoundException extends RuntimeException {
  public ShipmentNotFoundException(String shipmentNumber) {
    super("Shipment " + shipmentNumber + " not found");
  }
}
