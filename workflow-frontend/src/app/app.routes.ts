import { Routes } from '@angular/router';
import { FlowDesignerComponent } from './components/flow-designer/flow-designer.component';
import { TramitesViewComponent } from './components/tramites-view/tramites-view.component';
import { DashboardViewComponent } from './components/dashboard-view/dashboard-view.component';
import { LoginComponent } from './components/login/login.component';
import { authGuard } from './services/auth.guard';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'diagram', component: FlowDesignerComponent, canActivate: [authGuard] },
  { path: 'tramites', component: TramitesViewComponent, canActivate: [authGuard] },
  { path: 'dashboard', component: DashboardViewComponent, canActivate: [authGuard] },
  { path: '', redirectTo: '/diagram', pathMatch: 'full' },
  { path: '**', redirectTo: '/diagram' }
];
