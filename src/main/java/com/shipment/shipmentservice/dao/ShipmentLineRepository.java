package com.shipment.shipmentservice.dao;

import com.shipment.shipmentservice.model.Shipment;
import com.shipment.shipmentservice.model.ShipmentLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShipmentLineRepository extends JpaRepository<ShipmentLine, Long> {

  List<ShipmentLine> findByShipment(Shipment shipment);
}
