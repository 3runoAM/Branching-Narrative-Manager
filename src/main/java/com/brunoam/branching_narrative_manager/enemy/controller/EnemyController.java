package com.brunoam.branching_narrative_manager.enemy.controller;


import com.brunoam.branching_narrative_manager.enemy.EnemyFacade;
import com.brunoam.branching_narrative_manager.enemy.dto.MinimalEnemySelectDTO;
import com.brunoam.branching_narrative_manager.enemy.dto.CreateEnemyDTO;
import com.brunoam.branching_narrative_manager.enemy.dto.EnemyByStoryIdSearchDTO;
import com.brunoam.branching_narrative_manager.enemy.dto.EnemyDTO;
import com.brunoam.branching_narrative_manager.enemy.dto.MinimalEnemyDTO;
import com.brunoam.branching_narrative_manager.shared.dto.PageableResultDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.Response;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/enemy")
@RequiredArgsConstructor
public class EnemyController {
    private final EnemyFacade enemyFacade;

    @PostMapping
    public ResponseEntity<String> createEnemy(@Valid @RequestBody CreateEnemyDTO enemyDTO) {
        log.info("Received request to create a new enemy with data: {}", enemyDTO);

        enemyFacade.createEnemy(enemyDTO);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/{storyId}/all")
    public ResponseEntity<PageableResultDTO<List<MinimalEnemyDTO>>> searchEnemies(@PathVariable UUID storyId, @RequestBody EnemyByStoryIdSearchDTO searchDTO) {
        log.info("Received request to search enemies with criteria: {}", searchDTO);

        searchDTO = searchDTO.toBuilder().storyId(storyId).build();

        PageableResultDTO<List<MinimalEnemyDTO>> result = enemyFacade.searchEnemies(searchDTO);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/{storyId}/all-minimal")
    public ResponseEntity<List<MinimalEnemySelectDTO>> getAllMinimalEnemyByStoryId(@PathVariable UUID storyId) {
        log.info("Received request to get all minimal attributes for story with ID: {}", storyId);

        List<MinimalEnemySelectDTO> enemies = enemyFacade.getAllMinimalEnemyByStoryId(storyId);

        return ResponseEntity.ok(enemies);
    }

    @GetMapping("/{enemyId}")
    public ResponseEntity<EnemyDTO> getEnemyById(@PathVariable UUID enemyId) {
        log.info("Received request to get enemy by ID: {}", enemyId);

        EnemyDTO attributeDTO = enemyFacade.getEnemyById(enemyId);

        return ResponseEntity.ok(attributeDTO);
    }

    @PutMapping("/{enemyId}")
    public ResponseEntity<String> updateEnemy(@PathVariable UUID enemyId, @Valid @RequestBody CreateEnemyDTO enemyDTO) {
        log.info("Received request to update enemy with ID: {}", enemyId);

        enemyDTO = enemyDTO.toBuilder().id(enemyId).build();

        enemyFacade.updateEnemy(enemyId, enemyDTO);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{enemyId}")
    public ResponseEntity<String> deleteEnemy(@PathVariable UUID enemyId) {
        log.info("Received request to delete enemy with ID: {}", enemyId);

         enemyFacade.deleteEnemy(enemyId);

        return ResponseEntity.ok().build();
    }

}
