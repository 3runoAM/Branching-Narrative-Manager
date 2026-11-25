package com.brunoam.branching_narrative_manager.enemy;

import com.brunoam.branching_narrative_manager.enemy.dto.*;
import com.brunoam.branching_narrative_manager.paragraph.dto.MinimalParagraphDTO;
import com.brunoam.branching_narrative_manager.security.SecurityUtils;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import com.brunoam.branching_narrative_manager.user.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
class EnemyService {
    private final EnemyRepository enemyRepository;

    private final UserRepository userRepository;

    private final EnemyMapper enemyMapper;

    public void createEnemy(@Valid CreateEnemyDTO enemyDTO) {
        Optional.ofNullable(enemyDTO)
                .map(dto -> {
                    dto = dto.toBuilder()
                            .description(cleanDescription(dto.description()))
                            .build();
                    var userId = SecurityUtils.getCurrentUserId();
                    var enemyEntity = enemyMapper.toEntity(dto);
                    enemyEntity.setUsers(userRepository.getReferenceById(userId));
                    return enemyEntity;
                }).map(enemyRepository::save)
                .orElseThrow(() -> new IllegalArgumentException("EnemyDTO cannot be null"));
    }

    public EnemyDTO getById(UUID enemyId) {
        return Optional.ofNullable(enemyId)
                .map(id -> {
                    var userId = SecurityUtils.getCurrentUserId();
                    return enemyRepository.findByIdAndUsersId(id, userId)
                            .map(enemyMapper::toDTO)
                            .orElseThrow(() -> new IllegalArgumentException("Enemy with ID " + id + " does not exist for the current user"));
                })
                .orElseThrow(() -> new IllegalArgumentException("EnemyId cannot be null"));
    }

    public List<MinimalEnemySelectDTO> getAllMinimalEnemyByStoryId(UUID storyId) {
        var userId = SecurityUtils.getCurrentUserId();
        return enemyRepository.findAllMinimalEnemiesByStoryIdAndUsersId(storyId, userId);
    }

    public PageableResultDTO<List<MinimalEnemyDTO>> searchByStoryId(EnemyByStoryIdSearchDTO searchDTO) {
        var current_user = SecurityUtils.getCurrentUserId();
        return enemyRepository.findEnemiesByStoryIdAndUserId(searchDTO.storyId(), searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limit(), current_user);
    }

    public void update(UUID enemyId, @Valid CreateEnemyDTO enemyDTO) {
        Optional.ofNullable(enemyDTO)
                .map(dto -> {
                    UUID current_user = SecurityUtils.getCurrentUserId();
                    Enemy existingEnemy = enemyRepository.findByIdAndUsersIdAndStoryId(enemyId, current_user, enemyDTO.storyId())
                            .orElseThrow(() -> new IllegalArgumentException("Enemy with ID " + enemyId + " does not exist for the current user"));
                    dto = enemyDTO.toBuilder().id(existingEnemy.getId()).description(cleanDescription(enemyDTO.description())).build();
                    var updatedEnemy = enemyMapper.toEntity(dto);
                    updatedEnemy.setUsers(existingEnemy.getUsers());
                    return updatedEnemy;
                }).map(enemyRepository::save)
                .orElseThrow(() -> new IllegalArgumentException("EnemyDTO cannot be null"));
    }

    public void delete(UUID enemyId) {
        Optional.ofNullable(enemyId)
                .map(id -> {
                    var userId = SecurityUtils.getCurrentUserId();
                    enemyRepository.findByIdAndUsersId(id, userId)
                            .orElseThrow(() -> new IllegalArgumentException("Enemy with ID " + id + " does not exist for the current user"));
                    enemyRepository.deleteById(id);
                    return id;
                })
                .orElseThrow(() -> new IllegalArgumentException("EnemyId cannot be null"));
    }

    public PageableResultDTO<List<MinimalParagraphDTO>> findParagraphsByEnemyId(ParagraphsByEnemyIdSearchDTO searchDTO) {
        var userId = SecurityUtils.getCurrentUserId();
        return enemyRepository.findParagraphsByEnemyIdAndUserId(searchDTO.enemyId(), searchDTO.searchTerm(), searchDTO.pageNumber(), searchDTO.limit(), userId);
    }

    private String cleanDescription(String description) {
        return Jsoup.clean(description, Safelist.basic());
    }
}
