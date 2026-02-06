import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { FormsModule } from '@angular/forms';
import { of, throwError } from 'rxjs';
import { CuentasComponent } from './cuentas.component';
import { CuentaService } from '../../services/cuenta.service';
import { Cuenta } from '../../models/cuenta.model';

describe('CuentasComponent', () => {
  let component: CuentasComponent;
  let fixture: ComponentFixture<CuentasComponent>;
  let cuentaService: jest.Mocked<CuentaService>;

  const mockCuenta: Cuenta = {
    idCuenta: 1,
    numero: '1234567890',
    tipoCuenta: 'Ahorro',
    saldoInicial: 1000,
    estado: true
  };

  beforeEach(async () => {
    const cuentaServiceMock = {
      crear: jest.fn(),
      obtenerPorIdentificacion: jest.fn(),
      actualizar: jest.fn(),
      eliminar: jest.fn()
    };

    await TestBed.configureTestingModule({
      imports: [CuentasComponent, FormsModule],
      providers: [
        { provide: CuentaService, useValue: cuentaServiceMock },
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(CuentasComponent);
    component = fixture.componentInstance;
    cuentaService = TestBed.inject(CuentaService) as jest.Mocked<CuentaService>;
    fixture.detectChanges();
  });

  it('deberia crear el componente', () => {
    expect(component).toBeTruthy();
  });

  describe('crearCuentaVacia', () => {
    it('deberia crear una cuenta vacia con valores por defecto', () => {
      const cuentaVacia = component.crearCuentaVacia();
      
      expect(cuentaVacia.numero).toBe('');
      expect(cuentaVacia.estado).toBe(true);
      expect(cuentaVacia.saldoInicial).toBe(0);
    });
  });

  describe('buscar', () => {
    it('deberia buscar cuentas por identificacion exitosamente', () => {
      component.busqueda = '1234567890';
      cuentaService.obtenerPorIdentificacion.mockReturnValue(of([mockCuenta]));

      component.buscar();

      expect(cuentaService.obtenerPorIdentificacion).toHaveBeenCalledWith('1234567890');
      expect(component.cuentas.length).toBe(1);
      expect(component.mensaje).toContain('Se encontraron 1 cuenta(s)');
    });

    it('deberia mostrar error si busqueda esta vacia', () => {
      component.busqueda = '';

      component.buscar();

      expect(cuentaService.obtenerPorIdentificacion).not.toHaveBeenCalled();
      expect(component.mensaje).toBe('Ingrese una identificación para buscar');
      expect(component.tipoMensaje).toBe('error');
    });

    it('deberia manejar error al buscar cuentas', () => {
      component.busqueda = '1234567890';
      cuentaService.obtenerPorIdentificacion.mockReturnValue(throwError(() => new Error('Error')));

      component.buscar();

      expect(component.cuentas.length).toBe(0);
      expect(component.mensaje).toBe('Error al buscar cuentas');
    });
  });

  describe('nuevo', () => {
    it('deberia resetear cuentaActual y modoEdicion', () => {
      component.cuentaActual = mockCuenta;
      component.modoEdicion = true;

      component.nuevo();

      expect(component.cuentaActual.numero).toBe('');
      expect(component.modoEdicion).toBe(false);
    });
  });

  describe('crear', () => {
    it('deberia crear una cuenta exitosamente', () => {
      component.cuentaActual = { ...mockCuenta, identificacion: '1234567890' };
      delete component.cuentaActual.idCuenta;
      cuentaService.crear.mockReturnValue(of(mockCuenta));

      component.crear();

      expect(cuentaService.crear).toHaveBeenCalled();
      expect(component.cuentas.length).toBe(1);
      expect(component.mensaje).toBe('Cuenta creada exitosamente');
    });

    it('deberia manejar error al crear cuenta', () => {
      component.cuentaActual = { ...mockCuenta };
      cuentaService.crear.mockReturnValue(throwError(() => new Error('Error')));

      component.crear();

      expect(component.mensaje).toBe('Error al crear la cuenta');
      expect(component.tipoMensaje).toBe('error');
    });
  });

  describe('actualizar', () => {
    it('deberia actualizar una cuenta exitosamente', () => {
      component.cuentas = [mockCuenta];
      component.cuentaActual = { ...mockCuenta };
      cuentaService.actualizar.mockReturnValue(of(mockCuenta));

      component.actualizar();

      expect(cuentaService.actualizar).toHaveBeenCalled();
      expect(component.mensaje).toBe('Cuenta actualizada exitosamente');
      expect(component.modoEdicion).toBe(false);
    });
  });

  describe('editar', () => {
    it('deberia cargar cuenta para edicion', () => {
      component.editar(mockCuenta);

      expect(component.cuentaActual).toEqual(mockCuenta);
      expect(component.modoEdicion).toBe(true);
    });
  });

  describe('eliminar', () => {
    it('deberia eliminar una cuenta exitosamente', () => {
      component.cuentas = [mockCuenta];
      cuentaService.eliminar.mockReturnValue(of(undefined));
      jest.spyOn(window, 'confirm').mockReturnValue(true);

      component.eliminar(1);

      expect(cuentaService.eliminar).toHaveBeenCalledWith(1);
      expect(component.cuentas.length).toBe(0);
      expect(component.mensaje).toBe('Cuenta eliminada exitosamente');
    });

    it('no deberia eliminar si el usuario cancela', () => {
      component.cuentas = [mockCuenta];
      jest.spyOn(window, 'confirm').mockReturnValue(false);

      component.eliminar(1);

      expect(cuentaService.eliminar).not.toHaveBeenCalled();
      expect(component.cuentas.length).toBe(1);
    });
  });

  describe('validarCuenta', () => {
    it('deberia validar cuenta correctamente', () => {
      component.cuentaActual = { ...mockCuenta, identificacion: '1234567890' };
      component.modoEdicion = false;

      const resultado = component.validarCuenta();

      expect(resultado).toBe(true);
    });

    it('deberia fallar si numero esta vacio', () => {
      component.cuentaActual = { ...mockCuenta, numero: '' };

      const resultado = component.validarCuenta();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('El número de cuenta es requerido');
    });

    it('deberia fallar si tipo de cuenta esta vacio', () => {
      component.cuentaActual = { ...mockCuenta, tipoCuenta: '' };

      const resultado = component.validarCuenta();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('El tipo de cuenta es requerido');
    });

    it('deberia fallar si saldo inicial es negativo', () => {
      component.cuentaActual = { ...mockCuenta, saldoInicial: -100 };

      const resultado = component.validarCuenta();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('El saldo inicial no puede ser negativo');
    });

    it('deberia fallar si identificacion esta vacia en modo creacion', () => {
      component.cuentaActual = { ...mockCuenta, identificacion: '' };
      component.modoEdicion = false;

      const resultado = component.validarCuenta();

      expect(resultado).toBe(false);
      expect(component.mensaje).toBe('La identificación del cliente es requerida');
    });

    it('deberia validar correctamente en modo edicion sin identificacion', () => {
      component.cuentaActual = { ...mockCuenta };
      component.modoEdicion = true;

      const resultado = component.validarCuenta();

      expect(resultado).toBe(true);
    });
  });

  describe('guardar', () => {
    it('deberia llamar a crear cuando no esta en modo edicion', () => {
      component.cuentaActual = { ...mockCuenta, identificacion: '1234567890' };
      delete component.cuentaActual.idCuenta;
      component.modoEdicion = false;
      cuentaService.crear.mockReturnValue(of(mockCuenta));
      jest.spyOn(component, 'crear');

      component.guardar();

      expect(component.crear).toHaveBeenCalled();
    });

    it('deberia llamar a actualizar cuando esta en modo edicion', () => {
      component.cuentaActual = { ...mockCuenta };
      component.modoEdicion = true;
      cuentaService.actualizar.mockReturnValue(of(mockCuenta));
      jest.spyOn(component, 'actualizar');

      component.guardar();

      expect(component.actualizar).toHaveBeenCalled();
    });
  });
});
