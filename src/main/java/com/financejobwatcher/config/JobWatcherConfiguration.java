package com.financejobwatcher.config;

import com.financejobwatcher.application.JobWatchResult;
import com.financejobwatcher.application.JobWatchService;
import com.financejobwatcher.collector.HttpSaraminClient;
import com.financejobwatcher.collector.SaraminJobCollector;
import com.financejobwatcher.collector.SaraminResponseParser;
import com.financejobwatcher.collector.SmokeJobCollector;
import com.financejobwatcher.domain.filter.KeywordJobFilter;
import com.financejobwatcher.domain.filter.TargetCompanyFilter;
import com.financejobwatcher.domain.port.JobCollector;
import com.financejobwatcher.domain.port.JobFilter;
import com.financejobwatcher.domain.port.JobNotifier;
import com.financejobwatcher.notification.SlackNotifier;
import com.financejobwatcher.persistence.JsonSeenJobStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;
import java.util.List;

@Configuration
public class JobWatcherConfiguration {

    private static final Logger log = LoggerFactory.getLogger(JobWatcherConfiguration.class);

    @Bean
    JobCollector saraminCollector(
            @Value("${SARAMIN_ACCESS_KEY:}") String accessKey,
            @Value("${watcher.target-companies:DB증권,신한투자증권}") List<String> targetCompanies,
            @Value("${WATCHER_MODE:${watcher.mode:live}}") String mode
    ) {
        if ("smoke".equalsIgnoreCase(mode.trim())) {
            return new SmokeJobCollector();
        }
        if (accessKey.isBlank()) {
            throw new IllegalStateException("SARAMIN_ACCESS_KEY is required in live mode");
        }
        return new SaraminJobCollector(new HttpSaraminClient(accessKey), new SaraminResponseParser(), targetCompanies);
    }

    @Bean
    JobFilter targetCompanyFilter(
            @Value("${watcher.target-companies:DB증권,신한투자증권}") List<String> targetCompanies
    ) {
        return new TargetCompanyFilter(targetCompanies);
    }

    @Bean
    JobFilter keywordJobFilter(
            @Value("${watcher.it-keywords:IT,ICT,개발,전산,Digital,디지털,Java,Backend,백엔드,정보기술}") List<String> itKeywords
    ) {
        return new KeywordJobFilter(itKeywords);
    }

    @Bean
    JobNotifier slackNotifier(@Value("${SLACK_WEBHOOK_URL:}") String webhookUrl) {
        if (webhookUrl.isBlank()) {
            throw new IllegalStateException("SLACK_WEBHOOK_URL is required");
        }
        return new SlackNotifier(webhookUrl);
    }

    @Bean
    JobWatchService jobWatchService(
            List<JobCollector> collectors,
            List<JobFilter> filters,
            JobNotifier notifier,
            @Value("${watcher.seen-file:data/seen-jobs.json}") String seenFile
    ) {
        return new JobWatchService(collectors, filters, new JsonSeenJobStore(Path.of(seenFile)), notifier);
    }

    @Bean
    CommandLineRunner jobWatcherRunner(JobWatchService service) {
        return args -> {
            JobWatchResult result = service.run();
            result.warnings().forEach(warning -> log.warn("{}", warning));
            result.errors().forEach(error -> log.error("{}", error));
            log.info("Finance Job Watcher finished: notified={}, warnings={}, errors={}",
                    result.notifiedCount(), result.warnings().size(), result.errors().size());
            if (!result.isSuccessful()) {
                throw new IllegalStateException("Job watcher finished with errors");
            }
        };
    }
}
