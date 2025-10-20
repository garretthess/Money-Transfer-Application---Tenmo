package com.techelevator.dao;

import com.techelevator.tenmo.dao.JdbcTransferDao;
import com.techelevator.tenmo.model.Transfer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JdbcTransferDaoTest extends BaseDaoTest {

    private static BigDecimal amount = new BigDecimal("500.00");
    private static final Transfer TRANSFER_1 =
            new Transfer(3001, 1, 1, 2001, 2002, amount);
    private static final Transfer TRANSFER_2 =
            new Transfer(3002, 2, 2, 2002, 2001, amount);

    private static final Transfer TRANSFER_3 =
            new Transfer(3003, 1, 2, 2001, 2002, amount);

    private JdbcTransferDao dao;

    Transfer testTransfer;

    Transfer testTransferTwo;

    @BeforeEach
    void setUp() {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        dao = new JdbcTransferDao(jdbcTemplate);
        testTransfer = new Transfer(3001, 1, 2, 2001, 2002, amount);
        testTransferTwo = new Transfer( 1, 1, 2001, 2002, amount);

    }


    @Test
    public void testGetTransfers() {
        List<Transfer> transferList = dao.getTransfers(2001);
        List<Transfer> expectedTransList = new ArrayList<>();
        expectedTransList.add(TRANSFER_1);
        expectedTransList.add(TRANSFER_2);
        expectedTransList.add(TRANSFER_3);

        assertEquals(expectedTransList, transferList);
    }

    @Test
    public void testGetTransferById() {
        Transfer transfer = dao.getTransferById(TRANSFER_2.getAccountFrom(), TRANSFER_2.getTransferId());
        assertEquals(TRANSFER_2,transfer);
    }

    @Test
    public void testTransferToUser() {
        Transfer transfer = dao.transferToUser(TRANSFER_2.getAccountFrom(), TRANSFER_2.getAccountTo(), TRANSFER_2.getAmount());
        Transfer retrievedTransfer = dao.getTransferById(transfer.getAccountFrom(), transfer.getTransferId());
        assertEquals(retrievedTransfer, transfer);
    }

    @Test
    public void testRequestTransfer() {
        Transfer transfer = dao.requestTransfer(testTransferTwo.getAccountFrom(), testTransferTwo.getAccountTo(), testTransferTwo.getAmount());
        Transfer retrievedTransfer = dao.getTransferById(transfer.getAccountTo(), transfer.getTransferId());
        assertEquals(retrievedTransfer, transfer);
    }

    @Test
    public void testUpdateTransfer() {
        Transfer transfer = dao.updateTransfer(testTransfer, TRANSFER_1.getTransferId());
        assertEquals(transfer.getTransferStatusId(), 2);
    }

    @Test
    public void testGetPendingTransfers() {
        List<Transfer> actual = dao.getPendingTransfers(TRANSFER_1.getAccountFrom());
        assertEquals(TRANSFER_1, actual.get(0));
    }
}