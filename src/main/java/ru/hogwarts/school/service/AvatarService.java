package ru.hogwarts.school.service;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.repository.AvatarRepository;
import ru.hogwarts.school.model.Avatar;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@Service
public class AvatarService {

    private final AvatarRepository avatarRepository;

    public AvatarService(AvatarRepository avatarRepository) {
        this.avatarRepository = avatarRepository;
    }

    public Page<Avatar> getAvatarsPaginated(int page, int size) {
        return avatarRepository.findAll(
                PageRequest.of(page, size, Sort.by("id"))
        );
    }
}
