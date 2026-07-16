package com.abcbank.negotiatedrates.repo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
class TransferRepoTest {

    @Autowired
    private TransferRepo transferRepo;

    @Autowired
    private RateRequestRepo rateRequestRepo;

    private RateRequest savedRequest() {
        RateRequest rr = new RateRequest();
        rr.setCustId("C1");
        rr.setSourceCurrency("KES");
        rr.setDestinationCurrency("USD");
        rr.setRequestedAmountLimit(100.0);
        rr.setStatus((byte) 0);
        Timestamp now = new Timestamp(System.currentTimeMillis());
        rr.setCreatedOn(now);
        rr.setEdittedOn(now);
        return rateRequestRepo.save(rr);
    }

    @Test
    void saveAndFindById() {
        RateRequest rr = savedRequest();

        Transfer t = new Transfer();
        t.setRateRequest(rr);
        t.setAmount(250.0);
        t.setSourceCurrency("KES");
        t.setDestinationCurrency("USD");
        t.setCreatedOn(new Timestamp(System.currentTimeMillis()));
        Transfer saved = transferRepo.save(t);

        assertNotNull(saved);
        assertTrue(saved.getId() > 0);
        assertEquals(250.0, transferRepo.findById(saved.getId()).orElse(null).getAmount());
    }

    @Test
    void findAll_returnsInserted() {
        Transfer t = new Transfer();
        t.setRateRequest(savedRequest());
        t.setAmount(10.0);
        t.setCreatedOn(new Timestamp(System.currentTimeMillis()));
        transferRepo.save(t);

        List<Transfer> all = new ArrayList<>();
        transferRepo.findAll().forEach(all::add);
        assertTrue(all.size() >= 1);
    }
}
