import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DashboardMlComponent } from '../dashboard-ml/dashboard-ml.component';
import { AiReportsComponent } from '../ai-reports/ai-reports.component';

@Component({
  selector: 'app-dashboard-view',
  standalone: true,
  imports: [CommonModule, DashboardMlComponent, AiReportsComponent],
  templateUrl: './dashboard-view.component.html',
  styleUrl: './dashboard-view.component.css'
})
export class DashboardViewComponent {}
