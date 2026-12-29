import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Category {
  id: string;
  nameEn: string;
  nameFr: string;
  nameAr: string;
  sortOrder: number;
}

export interface Dish {
  id: string;
  categoryId: string;
  nameEn: string;
  nameFr: string;
  nameAr: string;
  descriptionEn?: string;
  descriptionFr?: string;
  descriptionAr?: string;
  priceCents: number;
  station: 'KITCHEN' | 'BAR';
  allergens: string[];
  available: boolean;
}

export interface MenuResponse {
  venue: string;
  currency: string;
  lang: string;
  categories: Category[];
  dishes: Dish[];
}

export interface OrderItem {
  id: string;
  dishId: string;
  dishName: string;
  station: 'KITCHEN' | 'BAR';
  quantity: number;
  unitCents: number;
  status: string;
}

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly base = 'http://localhost:8080/api/v1';

  constructor(private http: HttpClient) {}

  getMenu(slug: string, lang: string): Observable<MenuResponse> {
    return this.http.get<MenuResponse>(`${this.base}/public/venues/${slug}/menu?lang=${lang}`);
  }

  placeOrder(venueId: string, tableId: string, items: any[], notes = ''): Observable<any> {
    const headers = new HttpHeaders({ 'X-Venue-Id': venueId });
    return this.http.post(`${this.base}/orders`, { tableId, notes, items }, { headers });
  }

  getStationQueue(station: string, token: string): Observable<OrderItem[]> {
    const headers = new HttpHeaders({ Authorization: `Bearer ${token}` });
    return this.http.get<OrderItem[]>(`${this.base}/stations/${station}/items`, { headers });
  }

  updateItemStatus(itemId: string, status: string, token: string): Observable<OrderItem> {
    const headers = new HttpHeaders({ Authorization: `Bearer ${token}` });
    return this.http.patch<OrderItem>(
      `${this.base}/items/${itemId}/status`,
      { status },
      { headers },
    );
  }
}
