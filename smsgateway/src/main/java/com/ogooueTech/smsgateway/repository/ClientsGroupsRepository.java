package com.ogooueTech.smsgateway.repository;


import com.ogooueTech.smsgateway.model.ClientsGroups;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClientsGroupsRepository extends JpaRepository<ClientsGroups, String> {
    boolean existsByNomGroupeAndClient_Idclients(String nomGroupe, String clientId);
    List<ClientsGroups> findAllByClient_Idclients(String clientId);
}
