package com.techelevator.tenmo;

import com.fasterxml.jackson.databind.introspect.TypeResolutionContext;
import com.techelevator.tenmo.model.AuthenticatedUser;
import com.techelevator.tenmo.model.Transfer;
import com.techelevator.tenmo.model.User;
import com.techelevator.tenmo.model.UserCredentials;
import com.techelevator.tenmo.services.*;
import com.techelevator.util.BasicLogger;
import org.springframework.core.io.Resource;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class App {

    private static final String API_BASE_URL = "http://localhost:8080/";

    private final ConsoleService consoleService = new ConsoleService();
    private final AuthenticationService authenticationService = new AuthenticationService(API_BASE_URL);
    private AccountService accountService;
    private TransferService transferService;
    private UserService userService;
    private AuthenticatedUser currentUser;

    private final int TYPE_ID_SEND = 2;

    private final int TYPE_ID_REQUEST = 1;
    private final int STATUS_ID_PENDING = 1;
    private final int STATUS_ID_APPROVED = 2;
    private final int STATUS_ID_REJECTED = 3;


    public static void main(String[] args) {
        App app = new App();
        app.run();
    }

    private void run() {
        consoleService.printGreeting();
        loginMenu();
        if (currentUser != null) {
            // Addition before main menu flow --> to initialize the service object with current user info upon successful login
            accountService = new AccountService(currentUser);
            transferService = new TransferService(currentUser, accountService);
            userService = new UserService(currentUser);
            mainMenu();
        }
    }
    private void loginMenu() {
        int menuSelection = -1;
        while (menuSelection != 0 && currentUser == null) {
            consoleService.printLoginMenu();
            menuSelection = consoleService.promptForMenuSelection("Please choose an option: ");
            if (menuSelection == 1) {
                handleRegister();
            } else if (menuSelection == 2) {
                handleLogin();
            } else if (menuSelection != 0) {
                System.out.println("Invalid Selection");
                consoleService.pause();
            }
        }
    }

    private void handleRegister() {
        System.out.println("Please register a new user account");
        UserCredentials credentials = consoleService.promptForCredentials();
        if (authenticationService.register(credentials)) {
            System.out.println("Registration successful. You can now login.");
        } else {
            consoleService.printErrorMessage();
        }
    }

    private void handleLogin() {
        UserCredentials credentials = consoleService.promptForCredentials();
        currentUser = authenticationService.login(credentials);
        if (currentUser == null) {
            consoleService.printErrorMessage();
        }
    }

    private void mainMenu() {
        int menuSelection = -1;
        while (menuSelection != 0) {
            consoleService.printMainMenu();
            menuSelection = consoleService.promptForMenuSelection("Please choose an option: ");
            if (menuSelection == 1) {
                viewCurrentBalance();
            } else if (menuSelection == 2) {
                viewTransferHistory();
            } else if (menuSelection == 3) {
                viewPendingRequests();
            } else if (menuSelection == 4) {
                sendBucks();
            } else if (menuSelection == 5) {
                requestBucks();
            } else if (menuSelection == 0) {
                continue;
            } else {
                System.out.println("Invalid Selection");
            }
            consoleService.pause();
        }
    }

	private void viewCurrentBalance() {
        try{
            int userId = currentUser.getUser().getId();
            int accountId = accountService.getAccountIdFromUser(userId);
            if(accountId == -1){
                System.out.println("Account ID not found");
                return;
            }
            BigDecimal accountBalance = accountService.getCurrentBalanceSvc(accountId);
            if(accountBalance != null){
                System.out.println();
                System.out.println("Your current account balance is: $" + accountBalance + "\n");
            }else{
                System.out.println("Balance could not be retrieved. Please try again.");
            }
        }catch(Exception ex){
            System.out.println("Error with retrieving account balance: " + ex.getMessage());
        }
	}

	private void viewTransferHistory() {
        try{
            int userId = currentUser.getUser().getId();
            List<Transfer> transfers = transferService.getUserTransferHistory(userId);
            if(transfers.size() == 0 || transfers == null){
                System.out.println("No transfers on record");
                return;
            }
            int accountId = accountService.getAccountIdFromUser(userId);

            transferService.printListOfTransfers(transfers, accountId);

            int selectedTransferId = consoleService.promptForInt("Please enter transfer ID to view details (0 to cancel): ");
            if(selectedTransferId != 0){
                // Selected a valid (existing) transfer
                Transfer transfer = transferService.getTransferById(selectedTransferId, accountId);
                if(transfer != null){
                    String payerName = accountService.getUserNameFromAccountId(transfer.getAccountFrom());
                    String receiverName = accountService.getUserNameFromAccountId(transfer.getAccountTo());

                    transferService.printTransferDetails(transfer.getTransferId(), payerName, receiverName,
                            transfer.getTransferTypeId(), transfer.getTransferStatusId(), transfer.getAmount());
                }else{
                    System.out.println("Transfer ID not found");
                }
            }
        }catch(Exception ex){
            System.out.println("Error with retrieving transfer history: " + ex.getMessage());
        }
	}

	private void viewPendingRequests() {
        try{
            int userId = currentUser.getUser().getId();
            int accountId = accountService.getAccountIdFromUser(userId);
            List<Transfer> pendingTransferList = transferService.getPendingTransfers(accountId);
            if(pendingTransferList.isEmpty() || pendingTransferList == null){
                System.out.println("No pending transfer request");
                return;
            }
            transferService.printPendingTransfers(pendingTransferList);

            int selectedPendingRequestId = consoleService.promptForInt("Please enter transfer ID to approve/reject (0 to cancel): ");
            List<Integer> listOfIds = new ArrayList<>();
            for(Transfer t: pendingTransferList){
                listOfIds.add(t.getTransferId());
            }

            if(selectedPendingRequestId != 0 && listOfIds.contains(selectedPendingRequestId) ){
                Transfer transfer = transferService.getTransferById(selectedPendingRequestId, accountId);

                transferService.printTransferRequestDecisionMenu();

                int selectedAction = consoleService.promptForInt("Please choose an option: ");
                BigDecimal amountInAccount = accountService.getCurrentBalanceSvc(accountId);
                boolean decisionSuccessful;
                switch(selectedAction){
                    case 1:
                        transfer.setTransferStatusId(STATUS_ID_APPROVED);
                        decisionSuccessful = transferService.processPendingTransferRequest(transfer, amountInAccount);
                        System.out.println(decisionSuccessful ? "Transfer approved." : "Failure in approving transfer");
                        break;
                    case 2:
                        transfer.setTransferStatusId(STATUS_ID_REJECTED);
                        decisionSuccessful = transferService.processPendingTransferRequest(transfer, amountInAccount);
                        System.out.println(decisionSuccessful ? "Transfer rejected." : "Failure in rejecting transfer");
                        break;
                    case 3:
                        System.out.println("No change to the pending transfer.");
                }
            } else {
                System.out.println("Please select a valid ID.");
            }
        }catch(Exception ex){
            System.out.println("Error with retrieving pending request(s): " + ex.getMessage());
        }
	}

	private void sendBucks() {
        Transfer transfer = new Transfer();
        List<User> userList = userService.getAllUsers();
        userService.showAllUsers(userList, currentUser);
        int selectedUserId = consoleService.promptForInt("Enter ID of user you are sending to (0 to cancel): ");
        if(selectedUserId == 0){
            return;
        }
        BigDecimal amountToSend = consoleService.promptForBigDecimal("Enter amount: ");

        int fromAccountId = accountService.getAccountIdFromUser(currentUser.getUser().getId());
        BigDecimal fromBalance = accountService.getCurrentBalanceSvc(fromAccountId);

        if(amountToSend.compareTo(BigDecimal.ZERO) <= 0){
            System.out.println("Transfer amount cannot be negative or zero.");
            return;
        }
        if(amountToSend.compareTo(fromBalance) > 0){
            System.out.println("Insufficient balance");
            return;
        }

        int toAccountId = accountService.getAccountIdFromUser(selectedUserId);
        transfer.setAccountTo(toAccountId);
        transfer.setAccountFrom(fromAccountId);
        transfer.setTransferTypeId(TYPE_ID_SEND);
        transfer.setAmount(amountToSend);
        transfer.setTransferStatusId(STATUS_ID_APPROVED);
        boolean result = transferService.sendTransfer(transfer);
        if(result){
            System.out.println("Success");
        } else {
            System.out.println("An error occurred, please try again");
        }
	}

	private void requestBucks() {
        Transfer transfer = new Transfer();
        List<User> userList = userService.getAllUsers();
        userService.showAllUsers(userList, currentUser);
        int selectedUserId = consoleService.promptForInt("Enter ID of user you are requesting from (0 to cancel): ");
        if(selectedUserId == 0){
            return;
        }
        BigDecimal amountToRequest = consoleService.promptForBigDecimal("Enter amount: ");

        int toAccountId = accountService.getAccountIdFromUser(currentUser.getUser().getId());

        if(amountToRequest.compareTo(BigDecimal.ZERO) <= 0){
            System.out.println("Transfer amount cannot be negative or zero.");
            return;
        }

        int fromAccountId = accountService.getAccountIdFromUser(selectedUserId);
        transfer.setAccountTo(toAccountId);
        transfer.setAccountFrom(fromAccountId);
        transfer.setTransferTypeId(TYPE_ID_REQUEST);
        transfer.setAmount(amountToRequest);
        transfer.setTransferStatusId(STATUS_ID_PENDING);
        boolean result = transferService.sendTransfer(transfer);
        if(result){
            System.out.println("Success");
        } else {
            System.out.println("An error occurred, please try again");
        }
	}
}
