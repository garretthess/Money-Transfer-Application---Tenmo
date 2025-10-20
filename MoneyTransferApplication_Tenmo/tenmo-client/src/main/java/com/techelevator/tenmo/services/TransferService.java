package com.techelevator.tenmo.services;

import com.techelevator.tenmo.model.AuthenticatedUser;
import com.techelevator.tenmo.model.Transfer;
import com.techelevator.util.BasicLogger;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TransferService {
    private static final String API_BASE_URL = "http://localhost:8080/";
    private final RestClient restClient = RestClient.create(API_BASE_URL);
    private final AuthenticatedUser currentUser;

    private final AccountService accountService;


    private final int STATUS_ID_PENDING = 1;
    private final int STATUS_ID_APPROVED = 2;
    private final int STATUS_ID_REJECTED = 3;


    public TransferService(AuthenticatedUser currentUser, AccountService accountService){
        this.currentUser = currentUser;
        this.accountService = accountService;
    }

    public boolean sendTransfer(Transfer transfer){
        boolean success = false;
        try{
            restClient.post()
                    .uri("/transfers")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + currentUser.getToken())
                    .body(transfer)
                    .retrieve()
                    .toBodilessEntity();
            success = true;
        } catch(RestClientResponseException | ResourceAccessException ex){
            BasicLogger.log(ex.getMessage());
        }
        return success;
    }

    public List<Transfer> getUserTransferHistory(int userId){
        int accountId = accountService.getAccountIdFromUser(userId);
        Transfer[] transfersArray = null;
        if(accountId == -1){
            System.out.println("Account ID could not be retrieved");
            return new ArrayList<>();
        }
        try{
            transfersArray = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("transfers")
                            .queryParam("accountId", accountId)
                            .build())
                    .header("Authorization", "Bearer " + currentUser.getToken())
                    .retrieve()
                    .body(Transfer[].class);
        }catch(RestClientResponseException | ResourceAccessException ex){
            BasicLogger.log(ex.getMessage());
        }

        return Arrays.asList(transfersArray);
    }

    public Transfer getTransferById(int transferId, int accountId){

        try{
            return restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("transfers/"+transferId)
                            .queryParam("accountId", accountId)
                            .build())
                    .header("Authorization", "Bearer " + currentUser.getToken())
                    .retrieve()
                    .body(Transfer.class);
        }catch(RestClientResponseException | ResourceAccessException ex){
            BasicLogger.log(ex.getMessage());
            return null;
        }
    }

    public List<Transfer> getPendingTransfers(int accountId){

        try{
            Transfer[] pendingTransfers = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("transfers/pending")
                            .queryParam("accountId", accountId)
                            .build())
                    .header("Authorization", "Bearer " +  currentUser.getToken())
                    .retrieve()
                    .body(Transfer[].class);
            for(Transfer t: pendingTransfers){
                if(t.getAccountTo() == accountId){

                }
            }
            return Arrays.asList(pendingTransfers);
        }catch(RestClientResponseException | ResourceAccessException ex){
            BasicLogger.log(ex.getMessage());
        }
        return null;
    }

    public boolean processPendingTransferRequest(Transfer transferToProcess, BigDecimal amountInAccount){
        boolean isRequestApproved = false;
        try {
            if(-1 == amountInAccount.compareTo(transferToProcess.getAmount()) && transferToProcess.getTransferStatusId() == STATUS_ID_APPROVED){
                System.out.println("Insufficient funds");
                return isRequestApproved;
            }
            restClient.put()
                    .uri("/transfers/"+transferToProcess.getTransferId())
                    .header("Authorization", "Bearer " +  currentUser.getToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(transferToProcess)
                    .retrieve()
                    .toBodilessEntity();

            isRequestApproved = true;
        } catch (RestClientResponseException | ResourceAccessException e) {
            BasicLogger.log(e.getMessage());
        }
        return isRequestApproved;
    }

    public void printListOfTransfers(List<Transfer> transferList, int accountId){
        System.out.println("-------------------------------------------");
        System.out.println("Transfers");
        System.out.printf("%-8s %-20s %12s\n", "ID", "From/To", "Amount");
        System.out.println("-------------------------------------------");

        for(Transfer indivTransfer : transferList){
            // Finding the sender and receiver account ID's.
            int fromId = indivTransfer.getAccountFrom();
            int toId = indivTransfer.getAccountTo();
            // Finding the names of the sender and receiver
            String payerName = accountService.getUserNameFromAccountId(fromId);
            String receiverName = accountService.getUserNameFromAccountId(toId);
            // The current user's status as either a sender or receiver
            String payerOrReceiver = (fromId == accountId)?
                    "To: " + receiverName : "From: " + payerName;

            // Print out formatted line entry of transfer transaction
            System.out.printf("%-8s %-20s %12.2f\n", indivTransfer.getTransferId(), payerOrReceiver, indivTransfer.getAmount());
        }
        System.out.println("-------------------------------------------");
    }

    public void printTransferDetails(int transferId, String fromName, String toName, int transferTypeId,
                                     int transferStatusId, BigDecimal amount)
    {
        System.out.println("--------------------------------------------");
        System.out.println("Transfer Details");
        System.out.println("--------------------------------------------");
        System.out.println("Id: " + transferId);
        System.out.println("From: " + fromName);
        System.out.println("To: " + toName);
        System.out.println("Type: " + ((transferTypeId == 1)? "Request" : "Send"));
        System.out.println("Status: " + ((transferStatusId == 1)? "Pending" :
                (transferStatusId == 2)? "Approved" : "Rejected"));
        System.out.println("Amount: $" + amount);
    }

    public void printPendingTransfers(List<Transfer> pendingTransfersList){
        System.out.println("-------------------------------------------");
        System.out.println("Transfers");
        System.out.printf("%-8s %-20s %12s\n", "ID", "To", "Amount");
        System.out.println("-------------------------------------------");

        for(Transfer pendingTransfer : pendingTransfersList){
            // Finding the sender and receiver account ID's.
            int toId = pendingTransfer.getAccountTo();
            // Finding the name of the user requesting transfer
            String requesterName = accountService.getUserNameFromAccountId(toId);

            String requester = "To: " + requesterName;

            // Print out formatted line entry of transfer request
            System.out.printf("%-8s %-20s %12.2f\n", pendingTransfer.getTransferId(), requester, pendingTransfer.getAmount());
        }
        System.out.println("-------------------------------------------");

    }

    public void printTransferRequestDecisionMenu(){
        System.out.println("1: Approve");
        System.out.println("2: Reject");
        System.out.println("0: Don't approve or reject");
        System.out.println("---------");
    }
}
