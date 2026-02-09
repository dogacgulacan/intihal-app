package com.intihalapp.batch;

import java.time.Instant;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "intihal.batch", name = "run-on-startup", havingValue = "true")
public class BatchJobRunner implements ApplicationRunner {
    private final JobLauncher jobLauncher;
    private final Job documentIngestJob;

    public BatchJobRunner(JobLauncher jobLauncher, Job documentIngestJob) {
        this.jobLauncher = jobLauncher;
        this.documentIngestJob = documentIngestJob;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        jobLauncher.run(
                documentIngestJob,
                new JobParametersBuilder()
                        .addString("runId", Instant.now().toString())
                        .toJobParameters());
    }
}
