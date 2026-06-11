import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

export interface ReportData {
  headers: string[];
  rows: string[][];
  summaryText: string;
}

@Component({
  selector: 'app-ai-reports',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './ai-reports.component.html',
  styleUrl: './ai-reports.component.css'
})
export class AiReportsComponent {
  queryPrompt = '';
  report: ReportData | null = null;
  loading = false;
  error = '';

  constructor(private http: HttpClient) {}

  submitQuery(promptText?: string): void {
    const query = promptText || this.queryPrompt;
    if (!query.trim()) return;

    if (promptText) {
      this.queryPrompt = promptText;
    }

    this.loading = true;
    this.error = '';
    this.report = null;

    this.http.post<ReportData>(`${environment.apiUrl}/reports/query`, { query }).subscribe({
      next: (res) => {
        this.report = res;
        this.loading = false;
      },
      error: () => {
        this.error = 'Ocurrió un error al procesar tu consulta de IA.';
        this.loading = false;
      }
    });
  }

  useSuggestion(suggestion: string): void {
    this.submitQuery(suggestion);
  }
}
