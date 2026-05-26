package com.bbl.userapi.service;

import com.bbl.userapi.exception.UserNotFoundException;
import com.bbl.userapi.model.User;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class UserService {

    private final ConcurrentHashMap<Long, User> store = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    @PostConstruct
    void seed() {
        save(User.builder()
                .name("Leanne Graham")
                .username("Bret")
                .email("Sincere@april.biz")
                .phone("1-770-736-8031 x56442")
                .website("hildegard.org")
                .build());

        save(User.builder()
                .name("Ervin Howell")
                .username("Antonette")
                .email("Shanna@melissa.tv")
                .phone("010-692-6593 x09125")
                .website("anastasia.net")
                .build());

        save(User.builder()
                .name("Clementine Bauch")
                .username("Samantha")
                .email("Nathan@yesenia.net")
                .phone("1-463-123-4447")
                .website("ramiro.info")
                .build());
    }

    public List<User> findAll() {
        return new ArrayList<>(store.values());
    }

    public User findById(Long id) {
        return Optional.ofNullable(store.get(id))
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    public User create(User user) {
        return save(user);
    }

    public User update(Long id, User updated) {
        if (!store.containsKey(id)) {
            throw new UserNotFoundException(id);
        }
        updated.setId(id);
        store.put(id, updated);
        return updated;
    }

    public void delete(Long id) {
        if (store.remove(id) == null) {
            throw new UserNotFoundException(id);
        }
    }

    private User save(User user) {
        long id = idGenerator.incrementAndGet();
        user.setId(id);
        store.put(id, user);
        return user;
    }
}
