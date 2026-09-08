package com.brunoam.branching_narrative_manager.item.controller;

import com.brunoam.branching_narrative_manager.item.ItemFacade;
import com.brunoam.branching_narrative_manager.item.dto.ItemDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/items")
@RequiredArgsConstructor
public class ItemController {
    private final ItemFacade itemFacade;

    @GetMapping("/{itemId}")
    public ItemDTO getItem(@PathVariable UUID itemId) {
        return itemFacade.getItem(itemId);
    }
}
