package com.ogooueTech.smsgateway.repository;

import com.ogooueTech.smsgateway.model.ClientsContacts;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClientsContactsRepository extends JpaRepository<ClientsContacts, String> {
    List<ClientsContacts> findAllByClientsGroup_IdContactGroup(String groupId);
    boolean existsByClientsGroup_IdContactGroupAndContactNumber(String groupId, String contactNumber);
}
