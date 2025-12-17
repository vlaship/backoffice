package dev.vlaship.backoffice.service;

import dev.vlaship.backoffice.model.Model;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface BackOfficeService<M extends Model> {

    M find(Long id);

    List<M> findAll(Pageable pageable);

    void delete(M m);

    M save(M m);

    M get(Long id);

}
