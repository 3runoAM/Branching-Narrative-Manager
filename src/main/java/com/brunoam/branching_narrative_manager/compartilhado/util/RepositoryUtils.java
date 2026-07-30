package com.brunoam.branching_narrative_manager.compartilhado.util;

import org.springframework.stereotype.Component;

@Component
public class RepositoryUtils {
    public Integer getOffset(Integer pagina, Integer limite) {
        return (pagina - 1) * limite;
    }
}
