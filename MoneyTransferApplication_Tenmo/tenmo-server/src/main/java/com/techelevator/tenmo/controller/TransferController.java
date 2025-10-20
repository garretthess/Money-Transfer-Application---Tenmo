package com.techelevator.tenmo.controller;

import com.techelevator.tenmo.Service.AccountService;
import com.techelevator.tenmo.Service.TransferService;
import com.techelevator.tenmo.model.Transfer;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transfers")
@PreAuthorize("isAuthenticated()")
public class TransferController {

   private final TransferService transferService;

   private final AccountService accountService;

   public TransferController(TransferService transferService, AccountService accountService){
       this.transferService = transferService;
       this.accountService = accountService;
   }

   // (Create method) Creating (Posting) transfer transaction
   @ResponseStatus(HttpStatus.CREATED)
   @PostMapping(path = "")
    public Transfer createTransfer(@RequestBody Transfer transfer){

           return transferService.createTransfer(transfer.getAccountFrom(), transfer.getAccountTo(),
                   transfer.getAmount(), transfer.getTransferTypeId());
   }
    // (Update method) - Updating the current user decision of approval/rejection on another user's transfer request
    @ResponseStatus(HttpStatus.OK)
    @PutMapping(path="/{id}") // this id refers to the transfers/id i.e transfer ID
    public Transfer processTransferDecision(@Valid @RequestBody Transfer transferToUpdate, @Valid @PathVariable("id") int transferId){

        return transferService.updateTransfer(transferToUpdate, transferId);
    }

    // (Get method) - Getting the list of transfers the user sent/received
    @ResponseStatus(HttpStatus.FOUND)
    @GetMapping(path="")
    public List<Transfer> getTransfersList(@Valid @RequestParam int accountId){
       return transferService.listTransfers(accountId);
    }

    // (Get method) - Getting the transfer by transfer transaction ID
    @ResponseStatus(HttpStatus.FOUND)
    @GetMapping(path="/{id}")
    public Transfer getTransferById(@Valid @PathVariable("id") int transferId, @Valid @RequestParam int accountId){

       return transferService.getTransferByIdSvc(accountId, transferId);
    }

    // (Get method) - Getting the list of pending transfer transactions
    @ResponseStatus(HttpStatus.FOUND)
    @GetMapping(path="/pending")
    public List<Transfer> getTransfersPending(@Valid @RequestParam int accountId){
       return transferService.getPendingTransfers(accountId);
    }


}
