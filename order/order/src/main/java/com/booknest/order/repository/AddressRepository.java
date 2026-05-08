package com.booknest.order.repository;

import com.booknest.order.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByCustomerId(Long customerId);
    List<Address> findByCustomerIdAndDefaultAddressTrue(Long customerId);
    void deleteByCustomerId(Long customerId);
}