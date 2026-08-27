package com.brunoam.branching_narrative_manager.shared.util;

import org.springframework.stereotype.Component;

@Component
public class RepositoryUtils {
    public Integer getOffset(Integer page, Integer limit) {
        return (page - 1) * limit;
    }

    public String formarLike(String valor) {
        return "%" + valor + "%";
    }
}
