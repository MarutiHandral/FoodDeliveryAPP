package com.maruti.foodiesapi.repository;

import com.maruti.foodiesapi.entity.FoodEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FoodRepo extends MongoRepository<FoodEntity, String> {

}
