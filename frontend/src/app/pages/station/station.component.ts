import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { ApiService, OrderItem } from '../../services/api.service';

@Component({
  selector: 'app-station',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="page">
      <h1>{{ station }} QUEUE</h1>
      <div class="item" *ngFor="let item of items">
        <div>
          <strong>{{ item.quantity }}x {{ item.dishName }}</strong>
          <span class="status">[{{ item.status }}]</span>
        </div>
        <div class="buttons">
          <button (click)="setStatus(item.id, 'PREPARING')">Preparing</button>
          <button (click)="setStatus(item.id, 'READY')">Ready</button>
          <button (click)="setStatus(item.id, 'SERVED')">Served</button>
        </div>
      </div>
      <p *ngIf="!items.length">No active items.</p>
    </div>
  `,
  styles: [
    `
      .page {
        max-width: 720px;
        margin: 0 auto;
        padding: 16px;
        font-family: monospace;
      }
      .item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        border: 1px solid #111;
        padding: 10px;
        margin-bottom: 8px;
      }
      .status {
        margin-left: 8px;
        color: #555;
      }
      .buttons {
        display: flex;
        gap: 6px;
      }
      button {
        border: 1px solid #111;
        background: #fff;
        padding: 4px 8px;
        cursor: pointer;
      }
    `,
  ],
})
export class StationComponent implements OnInit {
  station = 'KITCHEN';
  items: OrderItem[] = [];
  private token = localStorage.getItem('tabla_token') ?? '';

  constructor(
    private route: ActivatedRoute,
    private api: ApiService,
  ) {}

  ngOnInit(): void {
    this.station = (this.route.snapshot.paramMap.get('station') ?? 'KITCHEN').toUpperCase();
    this.refresh();
  }

  refresh(): void {
    if (!this.token) return;
    this.api.getStationQueue(this.station, this.token).subscribe((res) => (this.items = res));
  }

  setStatus(itemId: string, status: string): void {
    this.api.updateItemStatus(itemId, status, this.token).subscribe(() => this.refresh());
  }
}
