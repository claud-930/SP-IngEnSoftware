import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface DelayRisk {
  tramiteId: string;
  riskScore: number;
  riskLevel: string;
  predictedDelayDays: number;
  confidence: number;
}

export interface PriorityRecommendation {
  tramiteId: string;
  score: number;
  rank: number;
  reason: string;
}

export interface AnomalyDetection {
  tramiteId: string;
  anomalyScore: number;
  isAnomaly: boolean;
  anomalyType: string;
  details: string;
}

export interface DashboardInsights {
  totalTramites: number;
  highRiskCount: number;
  anomalyCount: number;
  topPriority: PriorityRecommendation[];
  delayRisks: DelayRisk[];
  anomalies: AnomalyDetection[];
  modelVersion: string;
}

@Injectable({ providedIn: 'root' })
export class MlDashboardService {
  private base = `${environment.apiUrl}/dashboard/ml`;

  constructor(private http: HttpClient) {}

  getInsights(): Observable<DashboardInsights> {
    return this.http.get<DashboardInsights>(`${this.base}/insights`);
  }

  getDelayRisk(): Observable<DelayRisk[]> {
    return this.http.get<DelayRisk[]>(`${this.base}/delay-risk`);
  }

  getPriority(): Observable<PriorityRecommendation[]> {
    return this.http.get<PriorityRecommendation[]>(`${this.base}/priority`);
  }

  getAnomalies(): Observable<AnomalyDetection[]> {
    return this.http.get<AnomalyDetection[]>(`${this.base}/anomalies`);
  }
}
