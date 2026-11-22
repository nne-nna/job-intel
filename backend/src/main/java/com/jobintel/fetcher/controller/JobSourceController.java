package com.jobintel.fetcher.controller;

import com.jobintel.fetcher.dto.JobSourceResponse;
import com.jobintel.fetcher.service.JobSourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sources")
@RequiredArgsConstructor
public class JobSourceController {

    private final JobSourceService jobSourceService;

    @GetMapping
    public List<JobSourceResponse> list() {
        return jobSourceService.listSources();
    }
}
