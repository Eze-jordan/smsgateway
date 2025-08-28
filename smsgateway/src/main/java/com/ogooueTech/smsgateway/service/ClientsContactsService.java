package com.ogooueTech.smsgateway.service;

import com.ogooueTech.smsgateway.model.ClientsContacts;

import java.util.List;

public interface ClientsContactsService {

    ClientsContacts addToGroup(String groupId, String number, String name);

    List<ClientsContacts> listByGroup(String groupId);

    ClientsContacts get(String contactId);

    ClientsContacts patch(String contactId, String number, String name);

    void delete(String contactId);
}
