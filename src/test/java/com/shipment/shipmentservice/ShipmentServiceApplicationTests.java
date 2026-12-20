package com.shipment.shipmentservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ShipmentServiceApplicationTests {

  @Autowired private MockMvc mvc;

  private static String shipmentJson(String number, String qty, String country) {
    return "{"
        + "\"shipmentNumber\":\"" + number + "\","
        + "\"packaging\":\"AUTOMATIC\",\"type\":\"B2B\",\"edd\":\"2026-12-24\","
        + "\"deliveryAddress\":{\"street\":\"12 Rue Hassan II\",\"postCode\":\"20000\",\"country\":\"" + country + "\"},"
        + "\"shipmentLines\":[{\"product\":\"Laptop\",\"qty\":\"" + qty + "\"}]"
        + "}";
  }

  @Test
  void createsReadsUpdatesAndDeletesAShipment() throws Exception {
    mvc.perform(post("/shipment").contentType(MediaType.APPLICATION_JSON)
            .content(shipmentJson("12345678", "2", "Morocco")))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.shipmentNumber").value("12345678"))
        .andExpect(jsonPath("$.shipmentLines", hasSize(1)));

    mvc.perform(get("/shipment/12345678"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.deliveryAddress.country").value("Morocco"))
        .andExpect(jsonPath("$.shipmentLines[0].product").value("Laptop"));

    mvc.perform(put("/shipment/12345678").contentType(MediaType.APPLICATION_JSON)
            .content(shipmentJson("12345678", "5", "France")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.deliveryAddress.country").value("France"))
        .andExpect(jsonPath("$.shipmentLines[*].qty", hasItem("5")));

    mvc.perform(delete("/shipment/12345678")).andExpect(status().isNoContent());
    mvc.perform(get("/shipment/12345678")).andExpect(status().isNotFound());
  }

  @Test
  void rejectsInvalidShipmentWithReadableErrors() throws Exception {
    mvc.perform(post("/shipment").contentType(MediaType.APPLICATION_JSON)
            .content(shipmentJson("12AB", "", "Morocco")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors", hasItem("shipmentNumber must be a number and must be equals to 8")))
        .andExpect(jsonPath("$.errors", hasItem("qty is required")));
  }

  @Test
  void unknownShipmentReturns404() throws Exception {
    mvc.perform(get("/shipment/99999999")).andExpect(status().isNotFound());
    mvc.perform(delete("/shipment/99999999")).andExpect(status().isNotFound());
  }
}
