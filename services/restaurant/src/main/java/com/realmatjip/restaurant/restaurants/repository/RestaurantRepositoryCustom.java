package com.realmatjip.restaurant.restaurants.repository;

import com.realmatjip.restaurant.restaurants.entity.Restaurant;
import com.realmatjip.restaurant.restaurants.enums.RestaurantType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface RestaurantRepositoryCustom {
    Page<Restaurant> SearchByNameOrCity(String name, String city, RestaurantType type, Pageable pageable);
}
