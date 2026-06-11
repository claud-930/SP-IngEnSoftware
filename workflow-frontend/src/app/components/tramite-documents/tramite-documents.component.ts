import { Component, Input, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DocumentService, TramiteDocument, DocumentAuditLog, OnlyOfficeConfig } from '../../services/document.service';

declare const DocsAPI: { DocEditor: new (id: string, config: Record<string, unknown>) => void };

@Component({
  selector: 'app-tramite-documents',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './tramite-documents.component.html',
  styleUrl: './tramite-documents.component.css',
})
export class TramiteDocumentsComponent implements OnInit {
  @Input({ required: true }) tramiteId!: string;
  @Input({ required: true }) nodeId!: string;

  documents: TramiteDocument[] = [];
  auditLogs: DocumentAuditLog[] = [];
  loading = false;
  error = '';

  constructor(private documentService: DocumentService) {}

  ngOnInit(): void {
    this.refresh();
  }

  refresh(): void {
    this.loading = true;
    this.error = '';
    this.documentService.list(this.tramiteId, this.nodeId).subscribe({
      next: (docs) => {
        this.documents = docs;
        this.loading = false;
      },
      error: (err) => {
        this.error = err.error?.message ?? 'Sin acceso a documentos en este nodo';
        this.loading = false;
      },
    });
    this.documentService.getAudit(this.tramiteId, this.nodeId).subscribe({
      next: (logs) => (this.auditLogs = logs),
    });
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (!file) return;

    this.documentService.upload(this.tramiteId, this.nodeId, file).subscribe({
      next: () => this.refresh(),
      error: (err) => (this.error = err.error?.message ?? 'Error al subir'),
    });
    input.value = '';
  }

  download(doc: TramiteDocument): void {
    this.documentService.getDownloadUrl(this.tramiteId, doc.id, this.nodeId).subscribe({
      next: ({ url }) => window.open(url, '_blank'),
    });
  }

  openCollaborativeEditor(doc: TramiteDocument): void {
    this.documentService.getEditorConfig(this.tramiteId, doc.id, this.nodeId).subscribe({
      next: (cfg) => this.mountOnlyOffice(cfg),
    });
  }

  private mountOnlyOffice(cfg: OnlyOfficeConfig): void {
    const scriptId = 'onlyoffice-api';
    const mount = () => {
      const config = {
        document: {
          fileType: cfg.fileType,
          key: cfg.documentKey,
          title: cfg.fileName,
          url: cfg.documentUrl,
        },
        documentType: ['pdf'].includes(cfg.fileType) ? 'pdf' : 'word',
        editorConfig: {
          mode: cfg.mode,
          callbackUrl: `${window.location.origin}${cfg.callbackUrl}`,
          user: { id: cfg.userId, name: cfg.userName },
          customization: { autosave: true, forcesave: true },
        },
      };
      new DocsAPI.DocEditor('onlyoffice-editor', config);
    };

    if (document.getElementById(scriptId)) {
      mount();
      return;
    }

    const script = document.createElement('script');
    script.id = scriptId;
    script.src = `${cfg.documentServerUrl}/web-apps/apps/api/documents/api.js`;
    script.onload = mount;
    document.body.appendChild(script);
  }

  formatSize(bytes: number): string {
    if (bytes < 1024) return `${bytes} B`;
    if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
  }
}
