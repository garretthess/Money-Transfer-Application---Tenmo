package com.techelevator.tenmo.Service;

import com.techelevator.tenmo.model.Transfer;

import java.math.BigDecimal;
import java.util.List;

public interface TransferService {

    public Transfer createTransfer(int fromId, int toId, BigDecimal amount, int transferTypeId);


    public List<Transfer> listTransfers(int accountId);

    public Transfer getTransferByIdSvc(int accountId, int transferId);

    public List<Transfer> getPendingTransfers(int accountId);

    public Transfer updateTransfer(Transfer transfer, int transferId);

}
