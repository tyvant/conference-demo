package com.perso.conferencedemo.controllers;

import com.perso.conferencedemo.models.Speaker;
import com.perso.conferencedemo.repositories.SpeakerRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/speakers")
public class SpeakersController {
    private final SpeakerRepository speakerRepository;

    public SpeakersController(SpeakerRepository speakerRepository) {
        this.speakerRepository = speakerRepository;
    }

    @GetMapping
    public List<Speaker> list() {
        return speakerRepository.findAll();
    }

    @GetMapping("{id}")
    public Speaker get(@PathVariable Long id) {
        return findOrThrow(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Speaker create(@RequestBody final Speaker speaker) {
        return speakerRepository.saveAndFlush(speaker);
    }

    @DeleteMapping("{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        Speaker speaker = findOrThrow(id);
        if (speaker.getSessions() != null && !speaker.getSessions().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Speaker " + id + " is still assigned to sessions");
        }
        speakerRepository.delete(speaker);
    }

    @PutMapping("{id}")
    public Speaker update(@PathVariable Long id, @RequestBody Speaker speaker) {
        Speaker existingSpeaker = findOrThrow(id);
        BeanUtils.copyProperties(speaker, existingSpeaker, "speaker_id", "sessions");
        return speakerRepository.saveAndFlush(existingSpeaker);
    }

    private Speaker findOrThrow(Long id) {
        return speakerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Speaker " + id + " not found"));
    }
}
