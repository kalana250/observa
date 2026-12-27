package com.observa.logservice.repository;

import com.observa.logservice.model.LogEntry;
import com.observa.logservice.model.LogLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface LogRepository
        extends MongoRepository<LogEntry, String> {

    Page<LogEntry> findByOrganizationIdOrderByTimestampDesc(
            String organizationId, Pageable pageable);

    Page<LogEntry> findByOrganizationIdAndLevelOrderByTimestampDesc(
            String organizationId, LogLevel level, Pageable pageable);

    Page<LogEntry> findByOrganizationIdAndServiceNameOrderByTimestampDesc(
            String organizationId, String serviceName, Pageable pageable);

    @Query("{ 'organizationId': ?0, " +
            "'timestamp': { $gte: ?1, $lte: ?2 } }")
    Page<LogEntry> findByOrganizationIdAndTimeRange(
            String organizationId,
            Instant startTime,
            Instant endTime,
            Pageable pageable);

    @Query("{ 'organizationId': ?0, " +
            "$or: [ " +
            "  { 'message': { $regex: ?1, $options: 'i' } }, " +
            "  { 'exception': { $regex: ?1, $options: 'i' } } " +
            "] }")
    Page<LogEntry> searchByText(
            String organizationId,
            String searchText,
            Pageable pageable);

    long countByOrganizationId(String organizationId);

    long countByOrganizationIdAndLevel(
            String organizationId, LogLevel level);

    long countByOrganizationIdAndServiceName(
            String organizationId, String serviceName);

    List<LogEntry> findTop100ByOrganizationIdOrderByTimestampDesc(
            String organizationId);
}