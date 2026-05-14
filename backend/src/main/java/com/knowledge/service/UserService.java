package com.knowledge.service;

import com.knowledge.model.User;
import com.knowledge.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserService {

    @Autowired
    private DataStorage dataStorage;

    public User getUser(String id) {
        return dataStorage.getUsers().get(id);
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(dataStorage.getUsers().values());
    }

    public List<String> getUserFavorites(String userId) {
        User user = dataStorage.getUsers().get(userId);
        return user != null ? user.getFavoriteDocuments() : new ArrayList<>();
    }
}
