package com.realmatjip.restaurant.restaurants.repository;

import com.realmatjip.restaurant.restaurants.entity.Restaurant;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RestaurantRepository extends JpaRepository<Restaurant, Long>, RestaurantRepositoryCustom {

    Optional<Restaurant> findByIdAndDeletedAtIsNull(Long id);

    Optional<Restaurant> findByApplicationIdAndDeletedAtIsNull(Long applicationId);

    @EntityGraph(attributePaths = "operatingDays")
    Optional<Restaurant> findWithOperatingDaysByIdAndDeletedAtIsNull(Long id);
}
