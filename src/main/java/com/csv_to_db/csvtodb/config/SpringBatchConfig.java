package com.csv_to_db.csvtodb.config;

import com.csv_to_db.csvtodb.model.Employee;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class SpringBatchConfig {

    @Autowired
    private JobRepository repository;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private PlatformTransactionManager platformTransactionManager;

    @Bean
    public JpaItemWriter<Employee> jpaItemWriter() {
        JpaItemWriter<Employee> writer = new JpaItemWriter<>();
        writer.setEntityManagerFactory(entityManagerFactory);
        return writer;
    }

    @Bean
    public FlatFileItemReader<Employee> flatFileItemReader() {
        return new FlatFileItemReaderBuilder<Employee>().name("csvfilereader").
                linesToSkip(1).
                targetType(Employee.class).
                resource(new FileSystemResource("D://Projects//employees.csv")). //Path name Location
                delimited().names("name","email").build();
    }

    @Bean
    public Step cvsToDBStep() {
        return new StepBuilder("csv-to-db", repository)
                .<Employee, Employee>chunk(5, platformTransactionManager)
                .reader(flatFileItemReader())
                .writer(jpaItemWriter())
                .build();
    }

    @Bean
    public Job csvToDBJob() {
        return new JobBuilder("csv-to-db-job", repository)
                .incrementer(new RunIdIncrementer())
                .start(cvsToDBStep())
                .build();
    }

}
