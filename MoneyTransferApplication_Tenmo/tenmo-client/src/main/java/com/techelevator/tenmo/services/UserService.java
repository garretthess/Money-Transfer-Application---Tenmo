package com.techelevator.tenmo.services;

import com.techelevator.tenmo.model.AuthenticatedUser;
import com.techelevator.tenmo.model.User;
import com.techelevator.util.BasicLogger;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Arrays;
import java.util.List;

public class UserService {
    // Base URL declared and initialized here as well
    private static final String API_BASE_URL = "http://localhost:8080/";
    private final RestClient restClient = RestClient.create(API_BASE_URL);

    private final AuthenticatedUser currentUser;


    public UserService(AuthenticatedUser currentUser){
        this.currentUser = currentUser;
    }

    public List<User> getAllUsers(){
        try{
            User[] users = restClient.get()
                    .uri("/users")
                    .header("Authorization", "Bearer " + currentUser.getToken())
                    .retrieve()
                    .body(User[].class);
            return Arrays.asList(users);
        }catch(RestClientResponseException | ResourceAccessException ex){
            BasicLogger.log("Error with retrieving all users: " + ex.getMessage());
            return List.of();
        }
    }

    public void showAllUsers(List<User> userList, AuthenticatedUser operatingUser){
        System.out.println("-------------------------------------------");
        System.out.println("Users");
        System.out.printf("%-8s %-20s \n", "ID", "Name");
        System.out.println("-------------------------------------------");
        for(User indivUser: userList){
            if(indivUser.getId() != operatingUser.getUser().getId()){
                System.out.printf("%-8s %-20s \n", indivUser.getId(), indivUser.getUsername());
            }
        }
        System.out.println("---------------------\n");
    }

}
