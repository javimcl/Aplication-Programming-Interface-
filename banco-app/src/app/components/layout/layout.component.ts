import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-layout',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './layout.component.html',
  styleUrls: ['./layout.component.css']
})
export class LayoutComponent {
  menuItems = [
    { path: '/clientes', label: 'Clientes', icon: '👥' },
    { path: '/cuentas', label: 'Cuentas', icon: '💳' },
    { path: '/movimientos', label: 'Movimientos', icon: '💸' },
    { path: '/reportes', label: 'Reportes', icon: '📊' }
  ];
}
