/*
 * Copyright (C) 2016 Pivotal Software, Inc.
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package edu.eci.arsw.myrestaurant.restcontrollers;


import edu.eci.arsw.myrestaurant.model.Order;
import edu.eci.arsw.myrestaurant.model.ProductType;
import edu.eci.arsw.myrestaurant.model.RestaurantProduct;
import edu.eci.arsw.myrestaurant.services.OrderServicesException;
import edu.eci.arsw.myrestaurant.services.RestaurantOrderServicesStub;

import java.util.HashMap;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 *
 * @author hcadavid
 */
@RestController
@RequestMapping("/restaurants")
public class OrdersAPIController {

    @Autowired
    private RestaurantOrderServicesStub restaurantOrderServicesStub;
    @GetMapping("/orders")
    public ResponseEntity<?> getOrders(){
        Map<Integer, Order> tableOrders = restaurantOrderServicesStub.getTableOrders();
        Map<Integer, Map<String, Object>> totalOrders = new HashMap<>();
        tableOrders.forEach((tableNumber,order) -> {
            Map<String, Object> orderDetail = new HashMap<>();
            orderDetail.put("Order:", order);
            try {
                int total = restaurantOrderServicesStub.calculateTableBill(tableNumber);
                orderDetail.put("Total:", total);
            } catch (OrderServicesException e) {
                throw new RuntimeException(e);
            }
            totalOrders.put(tableNumber,orderDetail);
        });
        return new ResponseEntity<>(totalOrders, HttpStatus.ACCEPTED);
    }

    @GetMapping("/orders/taxes")
    public ResponseEntity<?> getOrdersTaxes(){
        Map<Integer, Order> tableOrders = restaurantOrderServicesStub.getTableOrders();
        Map<Integer, Map<String, Object>> totalOrders = new HashMap<>();
        tableOrders.forEach((tableNumber,order) -> {
            Map<String, Object> orderDetail = new HashMap<>();
            orderDetail.put("Order:", order);
            try {
                int total = restaurantOrderServicesStub.calculateTableTaxesBill(tableNumber);
                orderDetail.put("Total:", total);
            } catch (OrderServicesException e) {
                throw new RuntimeException(e);
            }
            totalOrders.put(tableNumber,orderDetail);
        });
        return new ResponseEntity<>(totalOrders, HttpStatus.ACCEPTED);
    }
}

