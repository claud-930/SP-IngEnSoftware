import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { TramiteDocumentsComponent } from '../tramite-documents/tramite-documents.component';

export interface Tramite {
  id: string;
  clientName: string;
  type: string;
  address: string;
  status: string;
  currentNodeId: string;
  currentNodeName: string;
}

export interface TrackingStep {
  name: string;
  status: 'PENDIENTE' | 'PROCESANDO' | 'COMPLETADO';
  timestamp?: string;
}

@Component({
  selector: 'app-tramites-view',
  standalone: true,
  imports: [CommonModule, FormsModule, TramiteDocumentsComponent],
  templateUrl: './tramites-view.component.html',
  styleUrl: './tramites-view.component.css'
})
export class TramitesViewComponent implements OnInit {
  tramites: Tramite[] = [];
  selectedTramite: Tramite | null = null;
  trackingSteps: TrackingStep[] = [];
  loading = false;

  private base = `${environment.apiUrl}`;

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.loadTramites();
  }

  loadTramites(): void {
    this.loading = true;
    
    // Static initial mock list
    const initialTramites: Tramite[] = [
      {
        id: 'TRM-12345',
        clientName: 'Juan Pérez',
        type: 'Cambio de Nombre / Registro',
        address: 'Av. Ballivián 450',
        status: 'En Revisión Legal',
        currentNodeId: 'node-legal',
        currentNodeName: 'Revisión Departamento Legal'
      },
      {
        id: 'TRM-12346',
        clientName: 'Ana Gómez',
        type: 'Instalación Medidor Eléctrico',
        address: 'Calle Aroma 123',
        status: 'Inspección Técnica',
        currentNodeId: 'node-tecnica',
        currentNodeName: 'Inspección Área Técnica'
      }
    ];

    // Load list from localStorage if there are any chatbot created ones
    const localTramites = localStorage.getItem('flowgov_tramites_list');
    if (localTramites) {
      this.tramites = JSON.parse(localTramites);
    } else {
      this.tramites = initialTramites;
      localStorage.setItem('flowgov_tramites_list', JSON.stringify(this.tramites));
    }
    this.loading = false;
  }

  selectTramite(tramite: Tramite): void {
    this.selectedTramite = tramite;
    this.loadTracking(tramite.id);
  }

  loadTracking(tramiteId: string): void {
    this.http.get<TrackingStep[]>(`${this.base}/chatbot/tracking/${tramiteId}`).subscribe({
      next: (steps) => {
        this.trackingSteps = steps;
      },
      error: () => {
        // Mock fallback if offline
        this.trackingSteps = [
          { name: 'Recepción de Solicitud', status: 'COMPLETADO', timestamp: 'Hace 2 días' },
          { name: 'Validación de Datos Básicos', status: 'COMPLETADO', timestamp: 'Hace 1 día' },
          { name: 'Revisión en Departamento', status: 'PROCESANDO' },
          { name: 'Firma de Contrato y Cierre', status: 'PENDIENTE' }
        ];
      }
    });
  }

  getPermissionLabel(nodeId: string): string {
    const localData = localStorage.getItem('flowgov_uml_diagram');
    if (localData) {
      const nodes = JSON.parse(localData);
      const node = nodes.find((n: any) => n.id === nodeId || n.department?.toLowerCase() === nodeId?.replace('node-', '')?.toLowerCase());
      if (node && node.documentPermission) {
        return node.documentPermission.replace('_', ' ');
      }
    }
    return 'VER MODIFICAR (Por Defecto)';
  }
}
