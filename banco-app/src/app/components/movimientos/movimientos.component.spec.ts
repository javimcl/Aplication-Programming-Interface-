import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { FormsModule } from '@angular/forms';
import { of, throwError } from 'rxjs';
import { MovimientosComponent } from './movimientos.component';
import { MovimientoService } from '../../services/movimiento.service';
import { Movimiento } from '../../models/movimiento.model';

describe('MovimientosComponent', () => {
  let component: MovimientosComponent;
  let fixture: ComponentFixture<MovimientosComponent>;
  let movimientoService: jest.Mocked<MovimientoService>;

  const mockMovimiento: Movimiento = {
    idMovimiento: 1,
    fecha: '2024-01-01',
    tipoMovimiento: 'credito',
    valor: 500,
    saldo: 1500,
    numeroCuenta: '1234567890'
  };

  beforeEach(async () => {
    const movimientoServiceMock = {
      crear: jest.fn(),
      obtener: jest.fn(),
      actualizar: jest.fn(),
      eliminar: jest.fn()
    };

    await TestBed.configureTestingModule({
      imports: [MovimientosComponent, FormsModule],
      providers: [
        { provide: MovimientoService, useValue: movimientoServiceMock },
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(MovimientosComponent);
    component = fixture.componentInstance;
    movimientoService = TestBed.inject(MovimientoService) as jest.Mocked<MovimientoService>;
    fixture.detectChanges();
  });

  it('deberia crear el componente', () => {
    expect(component).toBeTruthy();
  });

  describe('crearMovimientoVacio', () => {
    it('deberia crear un movimiento vacio con valores por defecto', () => {
      const movimientoVacio = component.crearMovimientoVacio();
      
      expect(movimientoVacio.tipoMovimiento).toBe('');
      expect(movimientoVacio.valor).toBe(0);
      expect(movimientoVacio.numeroCuenta).toBe('');
    });
  });

  describe('buscar', () => {
    it('deberia buscar movimientos exitosamente', () => {
      component.busquedaIdentificacion = '1234567890';
      component.busquedaNumeroCuenta = '1234567890';
      movimientoService.obtener.mockReturnValue(of([mockMovimiento]));

      component.buscar();

      expect(movimientoService.obtener).toHaveBeenCalledWith('1234567890', '1234567890');
      expect(component.movimientos.length).toBe(1);
      expect(component.mensaje).toContain('Se encontraron 1 movimiento(s)');
    });

    it('deberia mostrar error si faltan datos de busqueda', () => {
      component.busquedaIdentificacion = '';
      component.busquedaNumeroCuenta = '';

      component.buscar();

      expect(movimientoService.obtener).not.toHaveBeenCalled();
      expect(component.mensaje).toBe('Ingrese identificación y número de cuenta para buscar');
      expect(component.tipoMensaje).toBe('error');
    });

    it('deberia manejar error al buscar movimientos', () => {
      component.busquedaIdentificacion = '1234567890';
      component.busquedaNumeroCuenta = '1234567890';
      movimientoService.obtener.mockReturnValue(throwError(() => new Error('Error')));

      component.buscar();

      expect(component.movimientos.length).toBe(0);
      expect(component.mensaje).toBe('Error al buscar movimientos');
    });
  });

  describe('nuevo', () => {
    it('deberia resetear movimientoActual y modoEdicion', () => {
      component.movimientoActual = mockMovimiento;
      component.modoEdicion = true;

      component.nuevo();

      expect(component.movimientoActual.tipoMovimiento).toBe('');
      expect(component.modoEdicion).toBe(false);
    });
  });

  describe('crear', () => {
    it('deberia crear un movimiento exitosamente', () => {
      component.movimientoActual = { ...mockMovimiento, identificacion: '1234567890' };
      delete component.movimientoActual.idMovimiento;
      movimientoService.crear.mockReturnValue(of(mockMovimiento));

      component.crear();

      expect(movimientoService.crear).toHaveBeenCalled();
      expect(component.movimientos.length).toBe(1);
      expect(component.mensaje).toBe('Movimiento creado exitosamente');
    });

    it('deberia manejar error al crear movimiento', () => {
      component.movimientoActual = { ...mockMovimiento };
      movimientoService.crear.mockReturnValue(throwError(() => new Error('Error')));

      component.crear();

      expect(component.mensaje).toBe('Error al crear el movimiento');
      expect(component.tipoMensaje).toBe('error');
    });
  });

  describe('actualizar', () => {
    it('deberia actualizar un movimiento exitosamente', () => {
      component.movimientos = [mockMovimiento];
      component.movimientoActual = { ...mockMovimiento };
      movimientoService.actualizar.mockReturnValue(of(mockMovimiento));

      component.actualizar();

      expect(movimientoService.actualizar).toHaveBeenCalled();
      expect(component.mensaje).toBe('Movimiento actualizado exitosamente');
      expect(component.modoEdicion).toBe(false);
    });
  });

  describe('editar', () => {
    it('deberia cargar movimiento para edicion', () => {
      component.editar(mockMovimiento);

      expect(component.movimientoActual).toEqual(mockMovimiento);
      expect(component.modoEdicion).toBe(true);
    });
  });

  describe('eliminar', () => {
    it('deberia eliminar un movimiento exitosamente', () => {
      component.movimientos = [mockMovimiento];
      movimientoService.eliminar.mockReturnValue(of(undefined));
      jest.spyOn(window, 'confirm').mockReturnValue(true);

      component.eliminar(1);

      expect(movimientoService.eliminar).toHaveBeenCalledWith(1);
      expect(component.movimientos.length).toBe(0);
      expect(component.mensaje).toBe('Movimiento eliminado exitosamente');
    });

    it('no deberia eliminar si el usuario cancela', () => {
      component.movimientos = [mockMovimiento];
      jest.spyOn(window, 'confirm').mockReturnValue(false);

      component.eliminar(1);

      expect(movimientoService.eliminar).not.toHaveBeenCalled();
      expect(component.movimientos.length).toBe(1);
    });
  });

  describe('validarMovimiento', () => {
    it('deberia validar movimiento correctamente', () => {
      component.movimientoActual = { ...mockMovimiento, identificacion: '1234567890' };
      component.modoEdicion = false;

      const resultado = component.validarMovimiento();

      expect(resultado).toBe(true);
    });

    it('deberia fallar si numero de cuenta esta vacio', () => {
      component.movimientoActual = { ...mockMovimiento, numeroCuenta: '' };

      const resultado = component.validarMovimiento();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('El número de cuenta es requerido');
    });

    it('deberia fallar si tipo de movimiento esta vacio', () => {
      component.movimientoActual = { ...mockMovimiento, tipoMovimiento: '' };

      const resultado = component.validarMovimiento();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('El tipo de movimiento es requerido');
    });

    it('deberia fallar si valor es cero', () => {
      component.movimientoActual = { ...mockMovimiento, valor: 0 };

      const resultado = component.validarMovimiento();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('El valor debe ser diferente de cero');
    });

    it('deberia fallar si identificacion esta vacia en modo creacion', () => {
      component.movimientoActual = { ...mockMovimiento, identificacion: '' };
      component.modoEdicion = false;

      const resultado = component.validarMovimiento();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('La identificación del cliente es requerida');
    });

    it('deberia validar correctamente en modo edicion sin identificacion', () => {
      component.movimientoActual = { ...mockMovimiento };
      component.modoEdicion = true;

      const resultado = component.validarMovimiento();

      expect(resultado).toBe(true);
    });
  });

  describe('guardar', () => {
    it('deberia llamar a crear cuando no esta en modo edicion', () => {
      component.movimientoActual = { ...mockMovimiento, identificacion: '1234567890' };
      delete component.movimientoActual.idMovimiento;
      component.modoEdicion = false;
      movimientoService.crear.mockReturnValue(of(mockMovimiento));
      jest.spyOn(component, 'crear');

      component.guardar();

      expect(component.crear).toHaveBeenCalled();
    });

    it('deberia llamar a actualizar cuando esta en modo edicion', () => {
      component.movimientoActual = { ...mockMovimiento };
      component.modoEdicion = true;
      movimientoService.actualizar.mockReturnValue(of(mockMovimiento));
      jest.spyOn(component, 'actualizar');

      component.guardar();

      expect(component.actualizar).toHaveBeenCalled();
    });
  });
});
