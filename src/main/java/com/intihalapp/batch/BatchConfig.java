package com.intihalapp.batch;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.intihalapp.dto.DocumentIngestDto;
import com.intihalapp.service.DocumentProcessingService;
import java.time.Instant;
import java.util.Locale;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.json.JacksonJsonObjectReader;
import org.springframework.batch.item.json.JsonItemReader;
import org.springframework.batch.item.json.builder.JsonItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@EnableBatchProcessing
public class BatchConfig {

    @Bean
    public Job documentIngestJob(JobRepository jobRepository, Step documentIngestStep) {
        return new JobBuilder("documentIngestJob", jobRepository)
                .start(documentIngestStep)
                .build();
    }

    @Bean
    public Step documentIngestStep(
            JobRepository jobRepository,
            PlatformTransactionManager transactionManager,
            ItemReader<DocumentIngestDto> documentItemReader,
            ItemWriter<DocumentIngestDto> documentItemWriter) {
        return new StepBuilder("documentIngestStep", jobRepository)
                .<DocumentIngestDto, DocumentIngestDto>chunk(500, transactionManager)
                // PERF: larger chunk size reduces DB/ES round-trips in ETL.
                .reader(documentItemReader)
                .writer(documentItemWriter)
                .build();
    }

    @Bean
    public ItemReader<DocumentIngestDto> documentItemReader(
            @Value("${intihal.batch.input-path}") String inputPath,
            @Value("${intihal.batch.input-type}") String inputType,
            ObjectMapper objectMapper) {
        String type = inputType.toLowerCase(Locale.ROOT);
        if ("json".equals(type)) {
            return jsonItemReader(inputPath, objectMapper);
        }
        return csvItemReader(inputPath);
    }

    private FlatFileItemReader<DocumentIngestDto> csvItemReader(String inputPath) {
        DefaultConversionService conversionService = new DefaultConversionService();
        conversionService.addConverter(String.class, Instant.class, Instant::parse);

        BeanWrapperFieldSetMapper<DocumentIngestDto> fieldSetMapper = new BeanWrapperFieldSetMapper<>();
        fieldSetMapper.setTargetType(DocumentIngestDto.class);
        fieldSetMapper.setConversionService(conversionService);

        return new FlatFileItemReaderBuilder<DocumentIngestDto>()
                .name("csvDocumentReader")
                .resource(new FileSystemResource(inputPath))
                .linesToSkip(1)
                .delimited()
                .names("title", "author", "content", "sourceType", "createdAt")
                .fieldSetMapper(fieldSetMapper)
                .build();
    }

    private JsonItemReader<DocumentIngestDto> jsonItemReader(String inputPath, ObjectMapper objectMapper) {
        return new JsonItemReaderBuilder<DocumentIngestDto>()
                .name("jsonDocumentReader")
                .resource(new FileSystemResource(inputPath))
                .jsonObjectReader(new JacksonJsonObjectReader<>(objectMapper, DocumentIngestDto.class))
                .build();
    }

    @Bean
    public ItemWriter<DocumentIngestDto> documentItemWriter(DocumentProcessingService processingService) {
        return items -> {
            // PERF: for large ETL loads, switch to bulk insert + bulk index.
            for (DocumentIngestDto item : items) {
                processingService.ingest(item);
            }
        };
    }
}
