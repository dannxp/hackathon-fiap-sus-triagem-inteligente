package br.com.fiap.triagem.application.port.in;

import br.com.fiap.triagem.domain.model.Encounter;

import java.util.List;

public interface ListQueueUseCase {
    List<Encounter> listWaiting();
}
