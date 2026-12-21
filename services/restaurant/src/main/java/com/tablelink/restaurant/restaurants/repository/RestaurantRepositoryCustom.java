package com.tablelink.restaurant.restaurants.repository;

import com.tablelink.restaurant.restaurants.entity.Restaurant;
import com.tablelink.restaurant.restaurants.enums.RestaurantType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RestaurantRepositoryCustom {
    Page<Restaurant> SearchByNameOrCity(String name, String city, RestaurantType type, Pageable pageable);
}
