package com.app.miguel.prestamodesuelo.Persistencia.Response;

import com.app.miguel.prestamodesuelo.Persistencia.User;

import java.util.List;

public class UserResponse {

    private List<User> users;

    public UserResponse() {}

    public UserResponse(List<User> users) {
        this.users = users;
    }

    public List<User> getUsers() {
        return users;
    }

    public void setUsers(List<User> users) {
        this.users = users;
    }
}
