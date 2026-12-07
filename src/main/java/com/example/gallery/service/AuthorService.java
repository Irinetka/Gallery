package com.example.gallery.service;

import com.example.gallery.exception.DuplicateEntityException;
import com.example.gallery.exception.EntityNotFoundException;
import com.example.gallery.exception.ValidationException;
import com.example.gallery.models.Author;
import com.example.gallery.repository.AuthorRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthorService {

    private static final Logger log = LoggerFactory.getLogger(AuthorService.class);

    private final AuthorRepository authorRepository;

    @Transactional
    public Author createAuthor(Author author) {
        log.info("Creating author: {}", author != null ? author.getFullName() : null);
        validateAuthor(author);
        if (authorRepository.findById(author.getId()).isPresent()) {
            log.warn("Duplicate author id: {}", author.getId());
            throw new DuplicateEntityException("Author with id " + author.getId() + " already exists",
                    "Use another ID or update the existing author via PUT /api/authors/" + author.getId());
        }
        Author saved = authorRepository.save(author);
        log.info("Author created successfully with id: {}", saved.getId());
        return saved;
    }

    public Optional<Author> getAuthor(Long id) {
        log.debug("Getting author by id: {}", id);
        validateId(id);
        return authorRepository.findById(id);
    }

    public List<Author> showAuthors() {
        log.debug("Loading all authors");
        return authorRepository.findAll();
    }

    @Transactional
    public Author updateAuthor(Long id, Author author) {
        log.info("Updating author with id: {}", id);
        validateId(id);
        Author existing = authorRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Author not found for update, id: {}", id);
                    return new EntityNotFoundException("Author not found",
                            "Check the author ID; create the author first via POST /api/authors");
                });
        if (author.getFullName() != null) existing.setFullName(author.getFullName());
        Author saved = authorRepository.save(existing);
        log.info("Author updated successfully, id: {}", id);
        return saved;
    }

    @Transactional
    public void deleteAuthor(Long id) {
        log.info("Deleting author with id: {}", id);
        validateId(id);
        if (authorRepository.findById(id).isEmpty()) {
            log.error("Author not found for deletion, id: {}", id);
            throw new EntityNotFoundException("Author not found",
                    "Nothing to delete: author with ID " + id + " does not exist");
        }
        authorRepository.deleteById(id);
        log.info("Author deleted successfully, id: {}", id);
    }

    private void validateAuthor(Author author) {
        if (author == null) {
            log.warn("Validation failed: author is null");
            throw new ValidationException("Author cannot be null",
                    "Provide a full author object in the request body");
        }
        validateId(author.getId());
        if (author.getFullName() == null || author.getFullName().isBlank()) {
            log.warn("Validation failed: empty full name");
            throw new ValidationException("Author full name cannot be empty",
                    "Fill the 'fullName' field (non-blank string)");
        }
    }

    private void validateId(Long id) {
        if (id == null || id <= 0) {
            log.warn("Validation failed: invalid id: {}", id);
            throw new ValidationException("Id must be positive",
                    "ID must be a positive number, e.g. 1, 2, 3...");
        }
    }
}