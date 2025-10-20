package com.techelevator.tenmo.services;

import com.techelevator.tenmo.model.AuthenticatedUser;
import com.techelevator.util.BasicLogger;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;

public class AccountService {
    // Base URL declared and initialized here as well
    private static final String API_BASE_URL = "http://localhost:8080/";
    private final RestClient restClient = RestClient.create(API_BASE_URL);
    private AuthenticatedUser currentUser;

    /*public void setAuthorizedToken(String authorizedToken) {
        this.authorizedToken = authorizedToken;
    }*/
    public AccountService(){

    }
    public AccountService(AuthenticatedUser currentUser){
        this.currentUser = currentUser;
    }




    public BigDecimal getCurrentBalanceSvc(int accountId) {
        BigDecimal currentBalance = null;

        try {
            currentBalance = restClient.get()
                    .uri("accounts?accountId=" + accountId)
                    .header("Authorization", "Bearer " + currentUser.getToken())
                    .retrieve()
                    .body(BigDecimal.class);

        } catch (RestClientResponseException | ResourceAccessException ex) {
            BasicLogger.log(ex.getMessage());
            return null;
        }
        return currentBalance;
    }

    public int getAccountIdFromUser(int userId) {
        try {
            return restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/accounts/user")
                            .queryParam("userId", userId)
                            .build())
                    .header("Authorization", "Bearer " + currentUser.getToken())
                    .retrieve()
                    .body(int.class);
        } catch (RestClientResponseException | ResourceAccessException ex) {
            BasicLogger.log(ex.getMessage());
            return -1;
        }
    }

    public String getUserNameFromAccountId(int accountId){
        try{
            return restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/accounts/username")
                            .queryParam("accountId", accountId)
                            .build())
                    .header("Authorization", "Bearer " + currentUser.getToken())
                    .retrieve()
                    .body(String.class);
        }catch(RestClientResponseException | ResourceAccessException ex){
            BasicLogger.log(ex.getMessage());
            return null;
        }
    }
}