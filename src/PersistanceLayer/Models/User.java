package PersistanceLayer.Models;

import PersistanceLayer.Enums.UserRole;

import java.util.UUID;

public class User {
    private UUID id;
    private String name;
    private String password;
    private UserRole role;
}
