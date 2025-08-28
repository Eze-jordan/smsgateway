package com.ogooueTech.smsgateway.repository;

import com.ogooueTech.smsgateway.model.ClientsContacts;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
public interface ClientsContactsRepository extends JpaRepository<ClientsContacts, String> {

    // si l’ID du groupe est "idClientsGroups"
    List<ClientsContacts> findAllByClientsGroup_IdClientsGroupsOrderByCreatedAtDesc(String groupId);

    boolean existsByClientsGroup_IdClientsGroupsAndContactNumberIgnoreCase(String groupId, String contactNumber);

    // si l’ID du groupe est "id" :
    // List<ClientsContacts> findAllByClientsGroup_IdOrderByCreatedAtDesc(String groupId);
    // boolean existsByClientsGroup_IdAndContactNumberIgnoreCase(String groupId, String contactNumber);
}
