import { Routes } from '@angular/router';
import { MenuComponent } from './pages/menu/menu.component';
import { StationComponent } from './pages/station/station.component';

export const routes: Routes = [
  { path: 'menu/:slug', component: MenuComponent },
  { path: 'station/:station', component: StationComponent },
  { path: '**', redirectTo: 'menu/demo' },
];
