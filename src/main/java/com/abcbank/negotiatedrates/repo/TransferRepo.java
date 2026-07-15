package com.abcbank.negotiatedrates.repo;

import org.springframework.data.repository.CrudRepository;

import com.abcbank.negotiatedrates.entities.Transfer;

public interface TransferRepo extends CrudRepository<Transfer, Integer>{
	Transfer findById(int id);
}