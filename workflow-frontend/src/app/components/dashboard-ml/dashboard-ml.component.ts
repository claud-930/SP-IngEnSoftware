import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import {
  MlDashboardService,
  DashboardInsights,
  DelayRisk,
  PriorityRecommendation,
  AnomalyDetection,
} from '../../services/ml-dashboard.service';

@Component({
  selector: 'app-dashboard-ml',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './dashboard-ml.component.html',
  styleUrl: './dashboard-ml.component.css',
})
export class DashboardMlComponent implements OnInit {
  insights: DashboardInsights | null = null;
  delayRisks: DelayRisk[] = [];
  priorities: PriorityRecommendation[] = [];
  anomalies: AnomalyDetection[] = [];
  loading = true;

  constructor(private mlService: MlDashboardService) {}

  ngOnInit(): void {
    this.mlService.getInsights().subscribe({
      next: (data) => {
        this.insights = data;
        this.delayRisks = data.delayRisks;
        this.priorities = data.topPriority;
        this.anomalies = data.anomalies;
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }

  riskClass(level: string): string {
    return `risk-${level.toLowerCase()}`;
  }
}
