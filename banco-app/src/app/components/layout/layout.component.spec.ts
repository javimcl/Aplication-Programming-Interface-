import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { LayoutComponent } from './layout.component';

describe('LayoutComponent', () => {
  let component: LayoutComponent;
  let fixture: ComponentFixture<LayoutComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LayoutComponent],
      providers: [provideRouter([])]
    }).compileComponents();

    fixture = TestBed.createComponent(LayoutComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('deberia crear el componente', () => {
    expect(component).toBeTruthy();
  });

  describe('menuItems', () => {
    it('deberia tener 4 items de menu', () => {
      expect(component.menuItems.length).toBe(4);
    });

    it('deberia tener item de Clientes', () => {
      const clientesItem = component.menuItems.find(item => item.label === 'Clientes');
      expect(clientesItem).toBeDefined();
      expect(clientesItem?.path).toBe('/clientes');
      expect(clientesItem?.icon).toBe('👥');
    });

    it('deberia tener item de Cuentas', () => {
      const cuentasItem = component.menuItems.find(item => item.label === 'Cuentas');
      expect(cuentasItem).toBeDefined();
      expect(cuentasItem?.path).toBe('/cuentas');
      expect(cuentasItem?.icon).toBe('💳');
    });

    it('deberia tener item de Movimientos', () => {
      const movimientosItem = component.menuItems.find(item => item.label === 'Movimientos');
      expect(movimientosItem).toBeDefined();
      expect(movimientosItem?.path).toBe('/movimientos');
      expect(movimientosItem?.icon).toBe('💸');
    });

    it('deberia tener item de Reportes', () => {
      const reportesItem = component.menuItems.find(item => item.label === 'Reportes');
      expect(reportesItem).toBeDefined();
      expect(reportesItem?.path).toBe('/reportes');
      expect(reportesItem?.icon).toBe('📊');
    });
  });
});
