package com.observa.metricsservice.service;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.QueryApi;
import com.influxdb.client.WriteApiBlocking;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.write.Point;
import com.influxdb.query.FluxRecord;
import com.influxdb.query.FluxTable;
import com.observa.metricsservice.dto.MetricResponse;
import com.observa.metricsservice.model.MetricSnapshot;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MetricsService {

    private final WriteApiBlocking writeApi;
    private final InfluxDBClient influxDBClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final SimpMessagingTemplate messagingTemplate;

    @Value("${influxdb.bucket}")
    private String bucket;

    @Value("${influxdb.org}")
    // rename from `org` to avoid shadowing the `org` package (Lombok-generated logger uses org.slf4j)
    private String influxOrg;

    public void recordMetric(MetricSnapshot snapshot) {
        try {
            // Write to InfluxDB
            Point point = Point
                    .measurement("server_metrics")
                    .addTag("server_id", snapshot.serverId().toString())
                    .addTag("server_name", snapshot.serverName())
                    .addField("cpu_usage", snapshot.cpuUsage())
                    .addField("memory_usage", snapshot.memoryUsage())
                    .addField("disk_usage", snapshot.diskUsage())
                    .addField("network_in", snapshot.networkIn())
                    .addField("network_out", snapshot.networkOut())
                    .addField("load_average", snapshot.loadAverage())
                    .addField("process_count", snapshot.processCount())
                    .time(snapshot.timestamp(), WritePrecision.MS);

            writeApi.writePoint(point);

            // Send to Kafka for alerts
            kafkaTemplate.send("observa-metrics",
                    snapshot.serverId().toString(),
                    snapshot);

            // Send to WebSocket for real-time UI
            messagingTemplate.convertAndSend(
                    "/topic/metrics/" + snapshot.serverId(),
                    snapshot
            );

            log.debug("Metric recorded for server: {}",
                    snapshot.serverId());
        } catch (Exception e) {
            log.error("Failed to record metric: {}", e.getMessage());
        }
    }

    public List<MetricResponse> getMetricsByServerId(
            UUID serverId,
            String timeRange) {

        String flux = String.format("""
            from(bucket: "%s")
              |> range(start: -%s)
              |> filter(fn: (r) => r._measurement == "server_metrics")
              |> filter(fn: (r) => r.server_id == "%s")
              |> pivot(rowKey:["_time"], columnKey: ["_field"], valueColumn: "_value")
              |> sort(columns: ["_time"], desc: false)
            """, bucket, timeRange, serverId.toString());

        QueryApi queryApi = influxDBClient.getQueryApi();
        List<FluxTable> tables = queryApi.query(flux, influxOrg);

        List<MetricResponse> metrics = new ArrayList<>();

        for (FluxTable table : tables) {
            for (FluxRecord record : table.getRecords()) {
                metrics.add(MetricResponse.builder()
                        .serverId(serverId)
                        .cpuUsage(getDoubleValue(record, "cpu_usage"))
                        .memoryUsage(getDoubleValue(record, "memory_usage"))
                        .diskUsage(getDoubleValue(record, "disk_usage"))
                        .networkIn(getLongValue(record, "network_in"))
                        .networkOut(getLongValue(record, "network_out"))
                        .loadAverage(getDoubleValue(record, "load_average"))
                        .timestamp(record.getTime())
                        .build());
            }
        }

        return metrics;
    }

    public MetricResponse getLatestMetric(UUID serverId) {
        String flux = String.format("""
            from(bucket: "%s")
              |> range(start: -5m)
              |> filter(fn: (r) => r._measurement == "server_metrics")
              |> filter(fn: (r) => r.server_id == "%s")
              |> pivot(rowKey:["_time"], columnKey: ["_field"], valueColumn: "_value")
              |> last(column: "cpu_usage")
            """, bucket, serverId.toString());

        QueryApi queryApi = influxDBClient.getQueryApi();
        List<FluxTable> tables = queryApi.query(flux, influxOrg);

        if (tables.isEmpty() || tables.get(0).getRecords().isEmpty()) {
            return null;
        }

        FluxRecord record = tables.get(0).getRecords().get(0);
        return MetricResponse.builder()
                .serverId(serverId)
                .cpuUsage(getDoubleValue(record, "cpu_usage"))
                .memoryUsage(getDoubleValue(record, "memory_usage"))
                .diskUsage(getDoubleValue(record, "disk_usage"))
                .timestamp(record.getTime())
                .build();
    }

    private Double getDoubleValue(FluxRecord record, String field) {
        Object value = record.getValueByKey(field);
        return value != null ? ((Number) value).doubleValue() : 0.0;
    }

    private Long getLongValue(FluxRecord record, String field) {
        Object value = record.getValueByKey(field);
        return value != null ? ((Number) value).longValue() : 0L;
    }
}