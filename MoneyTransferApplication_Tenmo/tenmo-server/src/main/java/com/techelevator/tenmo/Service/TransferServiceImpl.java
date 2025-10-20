package com.techelevator.tenmo.Service;

import com.techelevator.tenmo.dao.AccountDao;
import com.techelevator.tenmo.dao.TransferDao;
import com.techelevator.tenmo.exception.DaoException;
import com.techelevator.tenmo.model.Transfer;
import org.springframework.boot.autoconfigure.batch.BatchProperties;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransferServiceImpl implements TransferService{

    private static final int STAT_ID_PENDING = 1;
    private static final int STAT_ID_APPROVED = 2;
    private static final int STAT_ID_REJECTED = 3;
    private TransferDao transferDao;

    private AccountDao accountDao;

    public TransferServiceImpl(TransferDao transferDao, AccountDao accountDao) {
        this.transferDao = transferDao;
        this.accountDao = accountDao;
    }

    /* This method creates a new transfer of one of the following types:
        Type (1) To request transfer from another user
        Type (2) To initiate transfer to another user
     */
    @Override
    public Transfer createTransfer(int fromId, int toId, BigDecimal amount, int transferTypeId){
        // transfer type: Request (initial status - pending)
        if(transferTypeId == 1){
            return transferDao.requestTransfer(fromId, toId,
                    amount);
        }
        // transfer type: SEND (initial status - approved)
        else if(transferTypeId == 2) {
            accountDao.withdraw(fromId, amount);
            accountDao.deposit(toId, amount);
            return transferDao.transferToUser(fromId, toId,
                    amount);
        }else {
            throw new DaoException("could not process new transfer");
        }
    }
    // This method represents the money movement and the transfer status change upon a recipient's decision input
    // on pending transfer request.
    @Override
    public Transfer updateTransfer(Transfer transfer, int transferId){
        try {
            if(transfer.getTransferStatusId() == STAT_ID_APPROVED){
                accountDao.withdraw(transfer.getAccountFrom(), transfer.getAmount());
                accountDao.deposit(transfer.getAccountTo(), transfer.getAmount());
                return transferDao.updateTransfer(transfer, transferId);
            }else if(transfer.getTransferStatusId() == STAT_ID_REJECTED){
                return transferDao.updateTransfer(transfer, transferId);
            }else{
                return transferDao.getTransferById(transfer.getAccountTo(), transferId);
            }

        } catch(DaoException ex){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Error with processing transfer request");
        }
    }

    @Override
    public List<Transfer> listTransfers(int accountId){
        return transferDao.getTransfers(accountId);
    }

    @Override
    public Transfer getTransferByIdSvc(int accountId, int transferId){
        Transfer transfer = null;
            transfer = transferDao.getTransferById(accountId, transferId);

            if(transfer == null){
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Could not find transfer");
            } else{
                return transfer;
            }
    }

    @Override
    public List<Transfer> getPendingTransfers(int accountId){
        return transferDao.getPendingTransfers(accountId);
    }



}
