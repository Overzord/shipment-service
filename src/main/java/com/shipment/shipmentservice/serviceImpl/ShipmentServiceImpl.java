package com.shipment.shipmentservice.serviceImpl;

import com.shipment.shipmentservice.dao.DeliveryAddressRepository;
import com.shipment.shipmentservice.dao.ShipmentLineRepository;
import com.shipment.shipmentservice.dao.ShipmentRepository;
import com.shipment.shipmentservice.exceptions.ShipmentNotFoundException;
import com.shipment.shipmentservice.model.DeliveryAddress;
import com.shipment.shipmentservice.model.Shipment;
import com.shipment.shipmentservice.model.ShipmentLine;
import com.shipment.shipmentservice.service.ShipmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ShipmentServiceImpl implements ShipmentService {

  private final ShipmentRepository shipmentRepository;
  private final ShipmentLineRepository shipmentLineRepository;
  private final DeliveryAddressRepository deliveryAddressRepository;

  @Override
  public Shipment addShipment(Shipment shipment) {
    if (shipment.getDeliveryAddress() != null) {
      deliveryAddressRepository.save(shipment.getDeliveryAddress());
    }
    shipmentRepository.save(shipment);

    for (ShipmentLine line : linesOf(shipment)) {
      line.setShipment(shipment);
      shipmentLineRepository.save(line);
    }
    return shipment;
  }

  @Override
  @Transactional(readOnly = true)
  public Shipment getShipmentByShipmentNumber(String shipmentNumber) {
    return findOrThrow(shipmentNumber);
  }

  @Override
  public Shipment updateShipment(String shipmentNumber, Shipment shipment) {
    Shipment existing = findOrThrow(shipmentNumber);

    for (ShipmentLine incoming : linesOf(shipment)) {
      ShipmentLine line =
          incoming.getId() == null
              ? new ShipmentLine()
              : shipmentLineRepository.findById(incoming.getId()).orElseGet(ShipmentLine::new);
      line.setProduct(incoming.getProduct());
      line.setQty(incoming.getQty());
      line.setShipment(existing);
      shipmentLineRepository.save(line);
    }

    DeliveryAddress incomingAddress = shipment.getDeliveryAddress();
    if (incomingAddress != null) {
      DeliveryAddress address =
          existing.getDeliveryAddress() != null ? existing.getDeliveryAddress() : new DeliveryAddress();
      address.setStreet(incomingAddress.getStreet());
      address.setPostCode(incomingAddress.getPostCode());
      address.setCountry(incomingAddress.getCountry());
      existing.setDeliveryAddress(deliveryAddressRepository.save(address));
    }

    existing.setEdd(shipment.getEdd());
    existing.setPackaging(shipment.getPackaging());
    existing.setType(shipment.getType());
    shipmentRepository.save(existing);
    // Return a fresh view so the response includes every line, new ones included
    shipmentRepository.flush();
    existing.setShipmentLines(new ArrayList<>(shipmentLineRepository.findByShipment(existing)));
    return existing;
  }

  @Override
  public void deleteShipmentByNumber(String shipmentNumber) {
    Shipment shipment = findOrThrow(shipmentNumber);
    shipmentLineRepository.deleteAll(shipmentLineRepository.findByShipment(shipment));
    DeliveryAddress address = shipment.getDeliveryAddress();
    // The shipment holds the foreign key to its address, so it must go first
    shipmentRepository.delete(shipment);
    if (address != null) {
      deliveryAddressRepository.delete(address);
    }
  }

  private Shipment findOrThrow(String shipmentNumber) {
    Shipment shipment = shipmentRepository.findByShipmentNumber(shipmentNumber);
    if (shipment == null) {
      throw new ShipmentNotFoundException(shipmentNumber);
    }
    return shipment;
  }

  private static List<ShipmentLine> linesOf(Shipment shipment) {
    return shipment.getShipmentLines() == null ? List.of() : shipment.getShipmentLines();
  }
}
