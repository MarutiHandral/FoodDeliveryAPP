package com.maruti.foodiesapi.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.maruti.foodiesapi.io.FoodRequest;
import com.maruti.foodiesapi.io.FoodResponse;
import com.maruti.foodiesapi.service.FoodService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/foods")
@AllArgsConstructor
public class FoodController {

    @Autowired
    private final FoodService foodService;

    @PostMapping("/addFood")
    public FoodResponse addFood(@RequestPart("food") String foodString, @RequestPart("file")MultipartFile file){
        ObjectMapper objectMapper = new ObjectMapper();
        FoodRequest foodRequest = null;

        try{
            foodRequest = objectMapper.readValue(foodString, FoodRequest.class);
        }catch (JsonProcessingException ex){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid JSON format");
        }

        FoodResponse foodResponse = foodService.addFood(foodRequest,file);
        return foodResponse;
    }

    @GetMapping("/getFoods")
    public List<FoodResponse> readFood(){
        return foodService.readFoods();
    }

    @GetMapping("/getFood")
    public FoodResponse readFood(@RequestParam String id){
        return foodService.readFood(id);
    }

    @DeleteMapping("/deleteFood")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFood(@RequestParam String id){
        foodService.deleteFood(id);
    }

}
