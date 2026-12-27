from datetime import datetime
from typing import List
from loguru import logger

from app.schemas.ml_schemas import (
    MetricInput,
    CauseChain,
    RootCauseResponse
)


class RootCauseAnalyzer:
    """
    Analyzes root cause of incidents
    """

    def __init__(self):
        logger.info("Root cause analyzer initialized")

    def analyze(
            self,
            incident_id: str,
            server_id: str,
            affected_metric: str,
            incident_time: datetime,
            related_metrics: List[MetricInput]
    ) -> RootCauseResponse:
        """Analyze root cause of an incident"""
        cause_chain = self._build_cause_chain(
            related_metrics, incident_time
        )

        root_cause = self._identify_root_cause(
            affected_metric, related_metrics
        )

        recommendation = self._get_recommendation(root_cause)
        confidence = self._calculate_confidence(related_metrics)

        return RootCauseResponse(
            incident_id=incident_id,
            root_cause=root_cause,
            confidence=confidence,
            cause_chain=cause_chain,
            recommended_fix=recommendation,
            similar_incidents_count=0,
            analyzed_at=datetime.now()
        )

    def _build_cause_chain(
            self,
            metrics: List[MetricInput],
            incident_time: datetime
    ) -> List[CauseChain]:
        """Build causal chain of events"""
        chain = []
        step = 1

        sorted_metrics = sorted(
            metrics,
            key=lambda m: m.timestamp or datetime.now()
        )

        for metric in sorted_metrics[:5]:
            issues = []

            if metric.cpu_usage > 80:
                issues.append(f"CPU spiked to {metric.cpu_usage:.1f}%")
            if metric.memory_usage > 80:
                issues.append(f"Memory reached {metric.memory_usage:.1f}%")
            if metric.disk_usage > 80:
                issues.append(f"Disk usage at {metric.disk_usage:.1f}%")

            if issues:
                chain.append(CauseChain(
                    step=step,
                    description=", ".join(issues),
                    metric=", ".join(issues),
                    timestamp=metric.timestamp or datetime.now()
                ))
                step += 1

        return chain

    def _identify_root_cause(
            self,
            affected_metric: str,
            metrics: List[MetricInput]
    ) -> str:
        """Identify the root cause"""
        if not metrics:
            return "Unable to determine root cause"

        avg_cpu = sum(m.cpu_usage for m in metrics) / len(metrics)
        avg_memory = sum(m.memory_usage for m in metrics) / len(metrics)
        avg_disk = sum(m.disk_usage for m in metrics) / len(metrics)

        if avg_cpu > 85:
            return "High CPU utilization causing system slowdown"
        elif avg_memory > 85:
            return "Memory pressure leading to performance issues"
        elif avg_disk > 85:
            return "Disk space critically low affecting operations"
        else:
            return f"Unusual pattern in {affected_metric}"

    def _get_recommendation(self, root_cause: str) -> str:
        """Generate fix recommendation"""
        if "CPU" in root_cause:
            return (
                "1. Identify processes consuming high CPU\n"
                "2. Optimize or restart problematic services\n"
                "3. Consider horizontal scaling"
            )
        elif "Memory" in root_cause:
            return (
                "1. Check for memory leaks in applications\n"
                "2. Restart services with high memory usage\n"
                "3. Increase available memory if needed"
            )
        elif "Disk" in root_cause:
            return (
                "1. Clean up old log files\n"
                "2. Remove unused docker images/containers\n"
                "3. Expand disk storage"
            )
        else:
            return (
                "Monitor the system closely and review logs "
                "for additional context"
            )

    def _calculate_confidence(
            self,
            metrics: List[MetricInput]
    ) -> float:
        """Calculate confidence based on data quality"""
        if len(metrics) < 3:
            return 0.5
        elif len(metrics) < 5:
            return 0.7
        else:
            return 0.9