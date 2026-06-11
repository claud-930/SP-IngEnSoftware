import { Routes } from '@angular/router';
import { FlowDesignerComponent } from './components/flow-designer/flow-designer.component';
import { TramitesViewComponent } from './components/tramites-view/tramites-view.component';
import { DashboardViewComponent } from './components/dashboard-view/dashboard-view.component';

export const routes: Routes = [
  { path: 'diagram', component: FlowDesignerComponent },
  { path: 'tramites', component: TramitesViewComponent },
  { path: 'dashboard', component: DashboardViewComponent },
  { path: '', redirectTo: '/diagram', pathMatch: 'full' },
  { path: '**', redirectTo: '/diagram' }
];
