import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

export interface UmlNode {
  id: string;
  name: string;
  type: 'start' | 'activity' | 'decision' | 'end';
  department: string;
  documentPermission: 'SIN_ACCESO' | 'SOLO_VER' | 'VER_MODIFICAR' | 'ACCESO_COMPLETO';
  x: number;
  y: number;
}

export interface CollabUser {
  name: string;
  role: string;
  color: string;
  status: string;
}

@Component({
  selector: 'app-flow-designer',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './flow-designer.component.html',
  styleUrl: './flow-designer.component.css'
})
export class FlowDesignerComponent implements OnInit {
  nodes: UmlNode[] = [];
  selectedNode: UmlNode | null = null;
  loading = false;
  collabUsers: CollabUser[] = [];
  collabLogs: string[] = [];

  // Form states for new node
  newNodeName = '';
  newNodeType: 'start' | 'activity' | 'decision' | 'end' = 'activity';
  newDepartment = 'legal';
  newPermission: 'SIN_ACCESO' | 'SOLO_VER' | 'VER_MODIFICAR' | 'ACCESO_COMPLETO' = 'VER_MODIFICAR';

  // Dragging state
  draggingNode: UmlNode | null = null;
  dragStartX = 0;
  dragStartY = 0;
  nodeStartX = 0;
  nodeStartY = 0;

  private base = `${environment.apiUrl}/workflow`;

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.loadDiagram();
    this.initCollaborationSimulation();
  }

  onMouseDown(event: MouseEvent, node: UmlNode): void {
    if (event.button !== 0) return; // Only left click
    
    const target = event.target as HTMLElement;
    if (target.classList.contains('node-delete-btn')) return;

    this.draggingNode = node;
    this.dragStartX = event.clientX;
    this.dragStartY = event.clientY;
    this.nodeStartX = node.x;
    this.nodeStartY = node.y;

    event.preventDefault();

    const onMouseMove = (moveEvent: MouseEvent) => {
      if (this.draggingNode) {
        const dx = moveEvent.clientX - this.dragStartX;
        const dy = moveEvent.clientY - this.dragStartY;
        this.draggingNode.x = Math.max(10, this.nodeStartX + dx);
        this.draggingNode.y = Math.max(10, this.nodeStartY + dy);
      }
    };

    const onMouseUp = () => {
      this.draggingNode = null;
      document.removeEventListener('mousemove', onMouseMove);
      document.removeEventListener('mouseup', onMouseUp);
      this.saveDiagram();
    };

    document.addEventListener('mousemove', onMouseMove);
    document.addEventListener('mouseup', onMouseUp);
  }

  getConnections() {
    const connections = [];
    for (let i = 0; i < this.nodes.length - 1; i++) {
      const nodeA = this.nodes[i];
      const nodeB = this.nodes[i + 1];

      const wA = nodeA.type === 'start' || nodeA.type === 'end' ? 30 : (nodeA.type === 'decision' ? 40 : 160);
      const hA = nodeA.type === 'start' || nodeA.type === 'end' ? 30 : (nodeA.type === 'decision' ? 40 : 60);

      const wB = nodeB.type === 'start' || nodeB.type === 'end' ? 30 : (nodeB.type === 'decision' ? 40 : 160);
      const hB = nodeB.type === 'start' || nodeB.type === 'end' ? 30 : (nodeB.type === 'decision' ? 40 : 60);

      const cAx = nodeA.x + wA / 2;
      const cAy = nodeA.y + hA / 2;
      const cBx = nodeB.x + wB / 2;
      const cBy = nodeB.y + hB / 2;

      const dx = cBx - cAx;
      const dy = cBy - cAy;
      const dist = Math.sqrt(dx * dx + dy * dy);

      if (dist > 30) {
        const startX = cAx + (dx / dist) * (wA / 2);
        const startY = cAy + (dy / dist) * (hA / 2);

        const endX = cBx - (dx / dist) * (wB / 2 + 10);
        const endY = cBy - (dy / dist) * (hB / 2 + 10);

        connections.push({ startX, startY, endX, endY });
      }
    }
    return connections;
  }

  loadDiagram(): void {
    this.loading = true;

    // Offline check: Load from localStorage first as backup
    const localData = localStorage.getItem('flowgov_uml_diagram');
    if (localData) {
      this.nodes = JSON.parse(localData);
    }

    // Try to load from backend (online)
    this.http.get<UmlNode[]>(`${this.base}/diagram`).subscribe({
      next: (res) => {
        if (res && res.length > 0) {
          this.nodes = res;
          this.saveLocalStorage();
        }
        this.loading = false;
      },
      error: () => {
        // Fallback silently to offline localStorage data if backend is offline
        this.loading = false;
      }
    });
  }

  saveDiagram(): void {
    this.saveLocalStorage();

    // Push to backend
    this.http.post(`${this.base}/diagram`, this.nodes).subscribe({
      next: () => {
        this.addCollabLog('Tú guardaste el diagrama en el servidor backend.');
      },
      error: () => {
        this.addCollabLog('⚠️ Backend offline. Cambios guardados localmente (Modo Offline).');
      }
    });
  }

  saveLocalStorage(): void {
    localStorage.setItem('flowgov_uml_diagram', JSON.stringify(this.nodes));
  }

  addNode(): void {
    if (!this.newNodeName.trim()) return;

    const id = 'node-' + Math.random().toString(36).substring(2, 9);
    const node: UmlNode = {
      id,
      name: this.newNodeName.trim(),
      type: this.newNodeType,
      department: this.newDepartment,
      documentPermission: this.newPermission,
      x: 100 + Math.random() * 150,
      y: 100 + Math.random() * 150
    };

    this.nodes.push(node);
    this.newNodeName = '';
    this.saveDiagram();
    
    this.addCollabLog(`Añadiste el nodo '${node.name}' (${node.type})`);
  }

  selectNode(node: UmlNode): void {
    this.selectedNode = node;
  }

  updateNode(): void {
    if (!this.selectedNode) return;
    this.saveDiagram();
    this.addCollabLog(`Actualizaste permisos de '${this.selectedNode.name}'`);
    this.selectedNode = null;
  }

  deleteNode(nodeId: string, event: Event): void {
    event.stopPropagation();
    const index = this.nodes.findIndex(n => n.id === nodeId);
    if (index !== -1) {
      const name = this.nodes[index].name;
      this.nodes.splice(index, 1);
      if (this.selectedNode?.id === nodeId) {
        this.selectedNode = null;
      }
      this.saveDiagram();
      this.addCollabLog(`Eliminaste el nodo '${name}'`);
    }
  }

  // Collaborative simulation log
  addCollabLog(message: string): void {
    this.collabLogs.unshift(`[${new Date().toLocaleTimeString()}] ${message}`);
    if (this.collabLogs.length > 8) {
      this.collabLogs.pop();
    }
  }

  initCollaborationSimulation(): void {
    this.collabUsers = [
      { name: 'Dr. Héctor Arce', role: 'Abogado Principal', color: '#722ed1', status: 'editando' },
      { name: 'Ing. Carlos Ruiz', role: 'Técnico Especialista', color: '#13c2c2', status: 'viendo' },
      { name: 'Ana Gómez', role: 'Gestora Comercial', color: '#2f54eb', status: 'conectado' }
    ];

    // Simulated action logs to show multi-user activity
    const simulationEvents = [
      () => {
        this.collabUsers[0].status = 'editando';
        this.addCollabLog('Dr. Héctor Arce está editando el nodo Legal...');
      },
      () => {
        this.collabUsers[0].status = 'conectado';
        this.addCollabLog('Dr. Héctor Arce guardó los cambios en el nodo Legal.');
      },
      () => {
        this.collabUsers[1].status = 'editando';
        this.addCollabLog('Ing. Carlos Ruiz modificó los parámetros del nodo Técnico.');
      },
      () => {
        this.collabUsers[1].status = 'conectado';
      }
    ];

    let step = 0;
    setInterval(() => {
      simulationEvents[step % simulationEvents.length]();
      step++;
    }, 12000);
  }
}
