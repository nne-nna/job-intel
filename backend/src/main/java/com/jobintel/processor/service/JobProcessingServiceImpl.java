package com.jobintel.processor.service;

import com.jobintel.processor.exception.InvalidJobMessageException;
import com.jobintel.processor.model.Job;
import com.jobintel.processor.repository.JobRepository;
import com.jobintel.processor.service.JobProcessingService;
import com.jobintel.processor.util.JobFingerprint;
import com.jobintel.shared.messaging.RawJobMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobProcessingServiceImpl implements JobProcessingService {

    private static final int SOURCE_MAX = 50;
    private static final int EXTERNAL_ID_MAX = 255;
    private static final int TITLE_MAX = 500;
    private static final int COMPANY_MAX = 255;
    private static final int LOCATION_MAX = 255;
    private static final int URL_MAX = 1000;

    private final JobRepository jobRepository;
    private final Clock clock;

    @Override
    @Transactional
    public void process(RawJobMessage message){
        validate(message);

        Instant seenAt = message.fetchedAt() != null ? message.fetchedAt() : clock.instant();
        Optional<Job> existing = jobRepository
                .findBySourceAndExternalId(message.source(), message.externalId());

        //Same or older message than what we have in the db: nothing to do
        if (existing.isPresent() && !seenAt.isAfter(existing.get().getLastSeenAt())) {
            log.debug("Ignoring already-seen message for {}:{}", message.source(), message.externalId());
            return;
        }

        Job job = existing.orElseGet(() -> new Job(message.source(), message.externalId(), seenAt));
        apply(job, message, seenAt);
        jobRepository.save(job);
    }

    //This method validates the message
    private void validate(RawJobMessage message){
        if(message == null){
            throw new InvalidJobMessageException("Message is null");
        }
        if(blank(message.source()) || message.source().length() > SOURCE_MAX){
            throw new InvalidJobMessageException("Source is missing or too long");
        }
        if(blank(message.externalId()) || message.externalId().length() > EXTERNAL_ID_MAX){
            throw new InvalidJobMessageException("External id is missing or too long");
        }
        if(blank(message.title())){
            throw new InvalidJobMessageException("Title is missing");
        }
        if(blank(message.url()) || message.url().length() > URL_MAX || !isHttpUrl(message.url())){
            throw new InvalidJobMessageException("Url is missing, too long, or not http(s)");
        }
    }

    private static boolean blank(String value){
        return value == null || value.isBlank();
    }

    //This is a URL check, a security measure.
    private static boolean isHttpUrl(String url){
        String lower = url.strip().toLowerCase(Locale.ROOT);
        return lower.startsWith("http://") || lower.startsWith("https://");
    }

    private void apply(Job job, RawJobMessage message, Instant seenAt){
        job.setTitle(clean(message.title(),  TITLE_MAX));
        job.setCompany(clean(message.company(),  COMPANY_MAX));
        job.setLocation(clean(message.location(),  LOCATION_MAX));
        job.setRemote(message.remote());
        job.setUrl(message.url().strip());
        job.setDescription(message.description() == null
                ? null
                : message.description().replace("\u0000", "").strip());
        job.setPostedAt(message.postedAt());
        job.setFingerprint(JobFingerprint.of(job.getCompany(), job.getTitle(), job.getLocation()));
        job.setLastSeenAt(seenAt);
    }

    private static String clean(String value, int max){
        if(value == null){
            return null;
        }
        String cleaned = value.replace("\u0000", "").strip().replaceAll("\\s+", " ");
        if(cleaned.isEmpty()){
            return null;
        }
        return cleaned.length() > max ? cleaned.substring(0, max) : cleaned;
    }
}
