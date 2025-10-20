package com.techelevator.tenmo.dao;

import com.techelevator.tenmo.exception.DaoException;
import com.techelevator.tenmo.model.Transfer;
import com.techelevator.tenmo.model.User;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
public class JdbcTransferDao implements TransferDao{

    private final JdbcTemplate jdbcTemplate;


    public JdbcTransferDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Method for getting the list of transfers in which the user is either: sender or recipient
    @Override
    public List<Transfer> getTransfers(int accountId){
        List<Transfer> transfersList = new ArrayList<>();
        String sql = "SELECT * FROM transfer WHERE account_from = ? OR "
                + "account_to = ?";
        try{
            SqlRowSet result = jdbcTemplate.queryForRowSet(sql, accountId, accountId);
            while(result.next()){
                Transfer transfer = mapRowToTransfer(result);
                transfersList.add(transfer);

            }
        }catch(DaoException | DataIntegrityViolationException | CannotGetJdbcConnectionException ex){        //as with other exceptions, come back to it for specific custom exceptions
            throw new DaoException("Could not connect to database", ex);
        }
        return transfersList;
    }

    // Method for getting a single transfer of the current user by transfer ID
    @Override
    public Transfer getTransferById(int accountId, int transferId){
        Transfer transfer = null;
        String sql = "SELECT * FROM transfer WHERE (account_from = ? OR account_to = ?) AND transfer_id = ?;";
        try{
            SqlRowSet result =  jdbcTemplate.queryForRowSet(sql, accountId, accountId, transferId);
            if(result.next()){
                transfer = mapRowToTransfer(result);
            }
        } catch(DaoException | DataIntegrityViolationException | CannotGetJdbcConnectionException ex){
            throw new DaoException("Could not connect to dataBase", ex);
        }

        return transfer;
    }

    // Dao method for sending transfer with initial transfer status - approved
    @Override
    public Transfer transferToUser(int fromId, int toId, BigDecimal transferAmount){
        Transfer newTransfer = null;
        String transferSql = "INSERT INTO transfer(transfer_type_id, transfer_status_id, account_from, account_to, amount) " +
                "VALUES(2, 2, ?, ?, ?) RETURNING transfer_id;";
        try{
            //int rowsAffectedWithdraw = jdbcTemplate.update(withdrawSql, )
            int newId = jdbcTemplate.queryForObject(transferSql, int.class, fromId, toId, transferAmount);
            newTransfer = getTransferById(fromId,newId);
        } catch(DaoException | DataIntegrityViolationException | CannotGetJdbcConnectionException ex){
            throw new DaoException("Could not connect to database", ex);
        }

        return newTransfer;
    }

    // Dao method for requesting transfer with initial transfer status - pending
    @Override
    public  Transfer requestTransfer(int fromId, int toId, BigDecimal transferAmount){
        Transfer newTransfer = null;
        String sql = "INSERT INTO transfer(transfer_type_id, transfer_status_id, account_from, account_to, amount) " +
                "VALUES(1, 1, ?, ?, ?) RETURNING transfer_id;";
        try{
            int newId = jdbcTemplate.queryForObject(sql, int.class, fromId, toId, transferAmount);
            newTransfer = getTransferById(fromId, newId);
        }catch(DaoException | DataIntegrityViolationException | CannotGetJdbcConnectionException ex){
            throw new DaoException("Could not connect to database", ex);
        }
        return newTransfer;
    }

    // Dao method for updating the status of a transfer
    @Override
    public Transfer updateTransfer(Transfer transfer,  int transferId){
        Transfer updatedTransfer = null;
        String sql = "UPDATE transfer SET transfer_status_id = ? WHERE transfer_id = ?;";
        try{
            int numRowsAffected = jdbcTemplate.update(sql, transfer.getTransferStatusId(), transferId);
            if(numRowsAffected == 0){
                throw new DaoException("Expected 1 but was 0");
            }else {
                updatedTransfer = getTransferById(transfer.getAccountTo(), transfer.getTransferId());
            }
        }catch(DaoException | DataIntegrityViolationException | CannotGetJdbcConnectionException ex){
            throw new DaoException("Could not connect to database", ex);
        }
        return updatedTransfer;
    }


    // Dao method for retrieving a list of transfers with status id corresponding to 'pending'
    @Override
    public List<Transfer> getPendingTransfers(int accountId){
        List<Transfer> pendingTransfersList = new ArrayList<>();
        String sql = "SELECT * FROM transfer WHERE transfer_status_id = 1 AND account_from = ?;";


        try{
            SqlRowSet result = jdbcTemplate.queryForRowSet(sql, accountId);
            while(result.next()){
                Transfer transfer = mapRowToTransfer(result);
                pendingTransfersList.add(transfer);
            }
        }catch(DaoException | DataIntegrityViolationException | CannotGetJdbcConnectionException ex){
            throw new DaoException("Could not connect to database", ex);
        }
        return pendingTransfersList;
    }

    // Mapper method to create a transfer object from a query row set's column data
    private Transfer mapRowToTransfer(SqlRowSet rs) {
        Transfer transfer = new Transfer();
        transfer.setTransferId(rs.getInt("transfer_id"));
        transfer.setTransferTypeId(rs.getInt("transfer_type_id"));
        transfer.setTransferStatusId(rs.getInt("transfer_status_id"));
        transfer.setAccountFrom(rs.getInt("account_from"));
        transfer.setAccountTo(rs.getInt("account_to"));
        transfer.setAmount(rs.getBigDecimal("amount"));
        return transfer;
    }

}
