package ru.yandex.practicum.catsgram.service;

import org.springframework.stereotype.Service;
import ru.yandex.practicum.catsgram.exception.ConditionsNotMetException;
import ru.yandex.practicum.catsgram.exception.DuplicatedDataException;
import ru.yandex.practicum.catsgram.model.User;

import java.time.Instant;
import java.util.*;

@Service
public class UserService {
    private final Map<Long, User> users = new HashMap<>();

    public Collection<User> findAllUsers() {
        return users.values();
    }

    public User addUser(User user) {
        if (user.getEmail() == null) {
            throw new ConditionsNotMetException("Имейл должен быть указан");
        } else if (containsEmail(user.getEmail())) {
            throw new DuplicatedDataException("Этот имейл уже используется");
        }
        user.setId(getNextId());
        user.setRegistrationDate(Instant.now());
        users.put(user.getId(), user);
        return user;
    }

    public User updateUser(User reqUser) {
        if (reqUser.getId() == null) {
            throw new ConditionsNotMetException("Id должен быть указан");
        } else if (reqUser.getEmail() != null && containsEmail(reqUser.getEmail())) {
            throw new DuplicatedDataException("Этот имейл уже используется");
        }

        if (users.containsKey(reqUser.getId())) {
            User user = users.get(reqUser.getId());
            if(reqUser.getUsername() != null) {
                user.setUsername(reqUser.getUsername());
            }
            if(reqUser.getPassword() != null) {
                user.setPassword(reqUser.getPassword());
            }
            if(reqUser.getEmail() != null) {
                user.setEmail(reqUser.getEmail());
            }
            users.put(user.getId(), user);
            return user;
        }
        return null;
    }

    private long getNextId() {
        long currentMaxId = users.keySet()
                .stream()
                .mapToLong(id -> id)
                .max()
                .orElse(0);
        return ++currentMaxId;
    }

    private boolean containsEmail(String email){
        return users.values().stream()
                .map(User::getEmail)
                .toList()
                .contains(email);
    }

    public Optional<User> findUserById(Long id) {
        return users.values().stream()
                .filter(user -> (Objects.equals(user.getId(), id)))
                .findFirst();
    }
}
