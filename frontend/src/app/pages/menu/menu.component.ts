import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { ApiService, Category, Dish } from '../../services/api.service';

@Component({
  selector: 'app-menu',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div [attr.dir]="lang === 'ar' ? 'rtl' : 'ltr'" class="page">
      <header class="bar">
        <h1>{{ venueName }}</h1>
        <div class="langs">
          <button (click)="setLang('en')" [class.active]="lang === 'en'">EN</button>
          <button (click)="setLang('fr')" [class.active]="lang === 'fr'">FR</button>
          <button (click)="setLang('ar')" [class.active]="lang === 'ar'">AR</button>
        </div>
      </header>

      <section *ngFor="let cat of categories" class="category">
        <h2>{{ pickName(cat) }}</h2>
        <div class="dish" *ngFor="let dish of dishesFor(cat.id)">
          <div class="info">
            <div class="title">{{ pickName(dish) }}</div>
            <div class="allergens" *ngIf="dish.allergens.length">
              Allergens: {{ dish.allergens.join(', ') }}
            </div>
          </div>
          <div class="actions">
            <span class="price">{{ (dish.priceCents / 100).toFixed(2) }} {{ currency }}</span>
            <button (click)="addToCart(dish)">+</button>
          </div>
        </div>
      </section>

      <footer class="cart" *ngIf="cart.length">
        <span>{{ totalItems }} item(s) — {{ (cartTotal / 100).toFixed(2) }} {{ currency }}</span>
        <button (click)="submitOrder()">Place Order</button>
      </footer>
    </div>
  `,
  styles: [
    `
      .page {
        max-width: 720px;
        margin: 0 auto;
        padding: 16px;
        font-family: monospace;
        color: #111;
      }
      .bar {
        display: flex;
        justify-content: space-between;
        align-items: center;
        border-bottom: 2px solid #111;
        padding-bottom: 8px;
      }
      .langs button,
      .actions button,
      .cart button {
        border: 1px solid #111;
        background: #fff;
        padding: 4px 10px;
        cursor: pointer;
      }
      .langs button.active {
        background: #111;
        color: #fff;
      }
      .category h2 {
        margin-top: 24px;
        border-bottom: 1px solid #ccc;
        padding-bottom: 4px;
      }
      .dish {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 10px 0;
        border-bottom: 1px solid #eee;
      }
      .allergens {
        font-size: 12px;
        color: #555;
        margin-top: 2px;
      }
      .actions {
        display: flex;
        gap: 10px;
        align-items: center;
      }
      .cart {
        position: sticky;
        bottom: 0;
        background: #111;
        color: #fff;
        padding: 12px;
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-top: 24px;
      }
      .cart button {
        background: #fff;
        color: #111;
        border: none;
        font-weight: bold;
      }
    `,
  ],
})
export class MenuComponent implements OnInit {
  slug = '';
  lang: 'en' | 'fr' | 'ar' = 'en';
  venueName = '';
  currency = 'MAD';
  categories: Category[] = [];
  dishes: Dish[] = [];
  cart: { dish: Dish; quantity: number }[] = [];

  constructor(
    private route: ActivatedRoute,
    private api: ApiService,
  ) {}

  ngOnInit(): void {
    this.slug = this.route.snapshot.paramMap.get('slug') ?? 'demo';
    this.load();
  }

  setLang(lang: 'en' | 'fr' | 'ar'): void {
    this.lang = lang;
    this.load();
  }

  load(): void {
    this.api.getMenu(this.slug, this.lang).subscribe((res) => {
      this.venueName = res.venue;
      this.currency = res.currency;
      this.categories = res.categories;
      this.dishes = res.dishes;
    });
  }

  pickName(item: { nameEn: string; nameFr: string; nameAr: string }): string {
    if (this.lang === 'fr') return item.nameFr;
    if (this.lang === 'ar') return item.nameAr;
    return item.nameEn;
  }

  dishesFor(categoryId: string): Dish[] {
    return this.dishes.filter((d) => d.categoryId === categoryId);
  }

  addToCart(dish: Dish): void {
    const existing = this.cart.find((c) => c.dish.id === dish.id);
    if (existing) existing.quantity++;
    else this.cart.push({ dish, quantity: 1 });
  }

  get totalItems(): number {
    return this.cart.reduce((s, c) => s + c.quantity, 0);
  }

  get cartTotal(): number {
    return this.cart.reduce((s, c) => s + c.dish.priceCents * c.quantity, 0);
  }

  submitOrder(): void {
    const payload = this.cart.map((c) => ({
      dishId: c.dish.id,
      dishName: c.dish.nameEn,
      station: c.dish.station,
      quantity: c.quantity,
      unitCents: c.dish.priceCents,
    }));
    // Placeholder UUIDs for local Phase 1 testing before QR lookup is wired
    this.api
      .placeOrder(
        '11111111-1111-1111-1111-111111111111',
        '22222222-2222-2222-2222-222222222222',
        payload,
      )
      .subscribe(() => {
        this.cart = [];
      });
  }
}
