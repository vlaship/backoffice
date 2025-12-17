package dev.vlaship.backoffice.service;

import dev.vlaship.backoffice.exception.BadRequestException;
import dev.vlaship.backoffice.exception.NotFoundException;
import dev.vlaship.backoffice.model.Model;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Pageable;

import java.util.List;

public abstract class AbstractService<M extends Model> implements BackOfficeService<M> {

    @Getter
    @Setter
    private Class<M> typeClass;

    private final JpaRepository<M, Long> repository;

    @Override
    public M find(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException(typeClass.getSimpleName(), id));
    }

    @Override
    public M get(Long id) {
        return repository.findById(id).orElseThrow(() -> new BadRequestException(typeClass.getSimpleName(), id));
    }

    @Override
    public List<M> findAll(Pageable pageable) {
        return repository.findAll(pageable).getContent();
    }

    @Override
    public void delete(M m) {
        repository.delete(m);
    }

    @Override
    public M save(M m) {
        return repository.save(m);
    }

    protected AbstractService(final JpaRepository<M, Long> repository) {
        this.repository = repository;
    }

}
