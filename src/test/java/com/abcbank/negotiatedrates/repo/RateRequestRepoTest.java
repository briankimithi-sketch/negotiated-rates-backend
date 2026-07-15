package com.abcbank.negotiatedrates.repo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Timestamp;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.TestPropertySource;

import com.abcbank.negotiatedrates.entities.RateRequest;
import com.abcbank.negotiatedrates.entities.Transfer;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:postgresql://localhost:5432/abconnect_api_db?currentSchema=nr_test",
        "spring.datasource.username=DevOps",
        "spring.datasource.password=DevOps.",
        "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.default_schema=nr_test",
        "spring.jpa.properties.hibernate.hbm2ddl.create_namespaces=true"
})
class RateRequestRepoTest {

    @Autowired
    private RateRequestRepo rateRequestRepo;

    @Autowired
    private TransferRepo transferRepo;

    private RateRequest buildRequest(String custId, byte status, String src, String dst) {
        RateRequest r = new RateRequest();
        r.setCustId(custId);
        r.setSourceCurrency(src);
        r.setDestinationCurrency(dst);
        r.setRequestedAmountLimit(100.0);
        r.setStatus(status);
        r.setUuid("uuid-" + custId + "-" + status);
        Timestamp now = new Timestamp(System.currentTimeMillis());
        r.setCreatedOn(now);
        r.setEdittedOn(now);
        return r;
    }

    private Transfer buildTransfer(RateRequest rr, double amount, String src, String dst) {
        Transfer t = new Transfer();
        t.setRateRequest(rr);
        t.setAmount(amount);
        t.setSourceCurrency(src);
        t.setDestinationCurrency(dst);
        t.setCreatedOn(new Timestamp(System.currentTimeMillis()));
        return t;
    }

    @Test
    void findByCustIdAndStatus_returnsTodayMatch() {
        rateRequestRepo.save(buildRequest("C1", (byte) 0, "KES", "USD"));
        rateRequestRepo.save(buildRequest("C1", (byte) 1, "KES", "USD"));
        rateRequestRepo.save(buildRequest("C2", (byte) 0, "KES", "USD"));

        List<RateRequest> pending = rateRequestRepo.findByCustIdAndStatus("C1", (byte) 0);

        assertEquals(1, pending.size());
        assertEquals("C1", pending.get(0).getCustId());
    }

    @Test
    void findByCustIdAndStatus_excludesDifferentDay() {
        RateRequest r = buildRequest("C1", (byte) 0, "KES", "USD");
        r.setCreatedOn(new Timestamp(System.currentTimeMillis() - 24L * 3600 * 1000));
        rateRequestRepo.save(r);

        List<RateRequest> pending = rateRequestRepo.findByCustIdAndStatus("C1", (byte) 0);

        assertTrue(pending.isEmpty());
    }

    @Test
    void findExistingNegotiatedRateRequest_filtersByStatusAndCurrency() {
        rateRequestRepo.save(buildRequest("C1", (byte) 0, "KES", "USD"));
        rateRequestRepo.save(buildRequest("C1", (byte) 1, "KES", "USD"));
        rateRequestRepo.save(buildRequest("C1", (byte) 2, "KES", "USD"));
        rateRequestRepo.save(buildRequest("C1", (byte) 0, "KES", "EUR"));

        List<RateRequest> existing = rateRequestRepo
                .findExistingNegotiatedRateRequest("C1", "KES", "USD");

        assertEquals(2, existing.size());
    }

    @Test
    void findByStatus_returnsOnlyMatchingStatus() {
        rateRequestRepo.save(buildRequest("C1", (byte) 0, "KES", "USD"));
        rateRequestRepo.save(buildRequest("C2", (byte) 0, "KES", "USD"));
        rateRequestRepo.save(buildRequest("C3", (byte) 1, "KES", "USD"));

        List<RateRequest> pending = rateRequestRepo.findByStatus((byte) 0);

        assertEquals(2, pending.size());
    }

    @Test
    void findNegotiatedRate_noTransfersWithinLimit() {
        RateRequest r = buildRequest("C1", (byte) 2, "KES", "USD");
        r.setGrantedAmountLimit(1000.0);
        rateRequestRepo.save(r);

        assertFalse(rateRequestRepo.findNegotiatedRate("C1", "KES", "USD", 500.0).isEmpty());
        assertTrue(rateRequestRepo.findNegotiatedRate("C1", "KES", "USD", 1500.0).isEmpty());
    }

    @Test
    void findNegotiatedRate_accountsForExistingTransfers() {
        RateRequest r = buildRequest("C1", (byte) 2, "KES", "USD");
        r.setGrantedAmountLimit(1000.0);
        rateRequestRepo.save(r);

        transferRepo.save(buildTransfer(r, 300.0, "KES", "USD"));

        assertFalse(rateRequestRepo.findNegotiatedRate("C1", "KES", "USD", 500.0).isEmpty());
        assertTrue(rateRequestRepo.findNegotiatedRate("C1", "KES", "USD", 800.0).isEmpty());
    }

    @Test
    void findNegotiatedRate_ignoresOtherCurrenciesAndCustomers() {
        RateRequest r = buildRequest("C1", (byte) 2, "KES", "USD");
        r.setGrantedAmountLimit(1000.0);
        rateRequestRepo.save(r);
        transferRepo.save(buildTransfer(r, 900.0, "KES", "USD"));

        RateRequest other = buildRequest("C2", (byte) 2, "KES", "USD");
        other.setGrantedAmountLimit(1000.0);
        rateRequestRepo.save(other);
        transferRepo.save(buildTransfer(other, 950.0, "KES", "USD"));

        assertFalse(rateRequestRepo.findNegotiatedRate("C1", "KES", "USD", 100.0).isEmpty());
        assertTrue(rateRequestRepo.findNegotiatedRate("C1", "KES", "USD", 200.0).isEmpty());
    }
}
