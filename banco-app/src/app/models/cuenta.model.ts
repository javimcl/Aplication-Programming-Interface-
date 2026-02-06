export interface Cuenta {
  idCuenta?: number;
  numeroCuenta?: number;  // Para crear (Integer en backend)
  numero?: number;        // Para actualizar
  tipoCuenta: string;
  saldoInicial: number;
  estado: string;
  identificacion: string;
}
