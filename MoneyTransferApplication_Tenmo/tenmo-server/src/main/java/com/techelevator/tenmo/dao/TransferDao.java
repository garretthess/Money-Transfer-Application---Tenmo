package com.techelevator.tenmo.dao;

import com.techelevator.tenmo.model.Transfer;

import java.math.BigDecimal;
import java.util.List;

public interface TransferDao {

    Transfer transferToUser(int fromId, int toId, BigDecimal transferAmount);       // represents creating transfer
    Transfer updateTransfer(Transfer transfer, int transferId);                     // represents updating transfer

    List<Transfer> getTransfers(int accountId);

    Transfer getTransferById(int accountId, int transferId);

    Transfer requestTransfer(int fromId, int toId, BigDecimal transferAmount);

    List<Transfer> getPendingTransfers(int accountId);


}
