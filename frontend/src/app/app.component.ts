import { Component, OnDestroy, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Client, IMessage } from '@stomp/stompjs';
import {
  DocumentApiService,
  DocumentResult,
  JobUpdate,
} from './document-api.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './app.component.html',
})
export class AppComponent implements OnInit, OnDestroy {
  private api = inject(DocumentApiService);
  private stomp?: Client;

  selected?: File;
  preview = '';
  busy = false;
  status = '';
  message = '';
  error = '';
  result?: DocumentResult;
  history: DocumentResult[] = [];
  copied = false;

  ngOnInit() {
    this.loadHistory();
  }

  ngOnDestroy() {
    this.stomp?.deactivate();
    if (this.preview) URL.revokeObjectURL(this.preview);
  }

  onFile(event: Event) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];

    this.error = '';
    this.result = undefined;
    this.selected = undefined;

    if (!file) return;

    if (!['image/png', 'image/jpeg', 'image/webp'].includes(file.type)) {
      this.error = 'Please select a PNG, JPEG or WebP image.';
      return;
    }

    if (file.size > 8 * 1024 * 1024) {
      this.error = 'The image must be smaller than 8 MB.';
      return;
    }

    this.selected = file;
    if (this.preview) URL.revokeObjectURL(this.preview);
    this.preview = URL.createObjectURL(file);
  }

  async analyze() {
    if (!this.selected || this.busy) return;

    this.busy = true;
    this.error = '';
    this.result = undefined;
    this.status = 'CONNECTING';
    this.message = 'Connecting to live updates…';

    const jobId = crypto.randomUUID();

    void this.stomp?.deactivate();
    this.stomp = new Client({
      brokerURL: 'ws://localhost:8080/ws',
      reconnectDelay: 0,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,
    });

    this.stomp.onConnect = () => {
      this.stomp?.subscribe(`/topic/jobs/${jobId}`, (frame: IMessage) => {
        const update = JSON.parse(frame.body) as JobUpdate;
        this.status = update.status;
        this.message = update.message;
      });

      setTimeout(
        () =>
          this.api.upload(jobId, this.selected!).subscribe({
            next: (value) => {
              this.result = value;
              this.busy = false;
              this.loadHistory();
              void this.stomp?.deactivate();
            },
            error: (e: HttpErrorResponse) => {
              this.error =
                e.error?.message ||
                'Could not process this document. Check that the backend and database are running.';
              this.busy = false;
              void this.stomp?.deactivate();
            },
          }),
        150,
      );
    };

    this.stomp.onStompError = () => {
      this.error = 'WebSocket connection failed. Is the backend running?';
      this.busy = false;
    };

    this.stomp.onWebSocketError = () => {
      this.error = 'Cannot connect to live updates at localhost:8080.';
      this.busy = false;
    };

    try {
      await this.stomp.activate();
    } catch {
      this.error = 'Could not open WebSocket connection.';
      this.busy = false;
    }
  }

  loadHistory() {
    this.api.recent().subscribe({
      next: (items) => (this.history = items),
      error: () => (this.history = []),
    });
  }

  open(item: DocumentResult) {
    this.result = item;
    this.selected = undefined;
    this.preview = '';
    this.status = 'COMPLETED';
    this.message = 'Previous analysis loaded';
  }

  async copyText() {
    if (!this.result) return;

    await navigator.clipboard.writeText(this.result.extractedText);
    this.copied = true;
    setTimeout(() => (this.copied = false), 1600);
  }
}
