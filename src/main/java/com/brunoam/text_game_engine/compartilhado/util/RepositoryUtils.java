package com.brunoam.text_game_engine.compartilhado.util;

import org.springframework.stereotype.Component;

@Component
public class RepositoryUtils {
    public Integer getOffset(Integer pagina, Integer limite) {
        return (pagina - 1) * limite;
    }
}
