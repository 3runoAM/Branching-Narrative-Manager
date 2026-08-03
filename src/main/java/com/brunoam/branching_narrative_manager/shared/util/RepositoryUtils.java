package com.brunoam.branching_narrative_manager.shared.util;

import org.springframework.stereotype.Component;

@Component
public class RepositoryUtils {
    public Integer getOffset(Integer pagina, Integer limite) {
        return (pagina - 1) * limite;
    }

    public String formarLike(String valor) {
        return "%" + valor + "%";
    }
}
