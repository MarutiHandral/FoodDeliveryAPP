package com.maruti.foodiesapi.implementation;

import com.maruti.foodiesapi.entity.FoodEntity;
import com.maruti.foodiesapi.io.FoodRequest;
import com.maruti.foodiesapi.io.FoodResponse;
import com.maruti.foodiesapi.repository.FoodRepo;
import com.maruti.foodiesapi.service.FoodService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class FoodServiceImpl implements FoodService {

    @Autowired
    private S3Client s3Client;

    @Autowired
    private FoodRepo foodRepo;

    @Value("${aws.s3.bucketname}")
    private String bucketName;


    @Override
    public String uploadFile(MultipartFile file) {
        String fileNameExtenstion = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".")+1);
        String key = UUID.randomUUID().toString()+"."+fileNameExtenstion;

        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .acl("public-read")
                    .contentType(file.getContentType())
                    .build();

            PutObjectResponse putObjectResponse = s3Client.putObject(putObjectRequest, RequestBody.fromBytes(file.getBytes()));

            if(putObjectResponse.sdkHttpResponse().isSuccessful()){
                return "https://"+bucketName+".s3.amazonaws.com/"+key;
            }
            else {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to upload the file");
            }
        }catch (IOException ex){
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"A error occured while uploading the file");

        }
    }

    @Override
    public FoodResponse addFood(FoodRequest request, MultipartFile file) {
            FoodEntity newFoodEntity = convertToEntity(request);
            String imageUrl = uploadFile(file);
            newFoodEntity.setImageUrl(imageUrl);
            newFoodEntity = foodRepo.save(newFoodEntity);
            return convertToResponse(newFoodEntity);
    }

    @Override
    public List<FoodResponse> readFoods() {
        List<FoodEntity> foodEntities = foodRepo.findAll();
        return foodEntities.stream().map(i -> convertToResponse(i)).collect(Collectors.toList());
    }

    @Override
    public FoodResponse readFood(String id) {
        FoodEntity foodEntity = foodRepo.findById(id).orElseThrow(() -> new RuntimeException("Food not found for the id : "+id));
       return convertToResponse(foodEntity);
    }

    // it will delete file from s3 bucket
    @Override
    public boolean deleteFile(String fileName) {
       DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(fileName)
                .build();

        s3Client.deleteObject(deleteObjectRequest);
        return true;
    }

    //it will delete the file from s3 and data from DB
    @Override
    public void deleteFood(String id) {
        FoodResponse foodResponse = readFood(id);
        String imageUrl = foodResponse.getImageUrl();
        String fileName = imageUrl.substring(imageUrl.lastIndexOf("/")+1);
        if(deleteFile(fileName)){
            foodRepo.deleteById(foodResponse.getId());
        }
    }

    //convert's the req to entity
    private FoodEntity convertToEntity(FoodRequest request){
        return FoodEntity.builder()
                .name(request.getName())
                .description(request.getDescription())
                .category(request.getCategory())
                .price(request.getPrice())
                .build();
    }

    //convert's the req to response
    private FoodResponse convertToResponse(FoodEntity foodEntity){
        return FoodResponse.builder()
                .id(foodEntity.getId())
                .name(foodEntity.getName())
                .description(foodEntity.getDescription())
                .price(foodEntity.getPrice())
                .imageUrl(foodEntity.getImageUrl())
                .build();
    }
}
