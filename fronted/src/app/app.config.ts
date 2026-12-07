
import { ApplicationConfig } from '@angular/core';
import { provideHttpClient } from '@angular/common/http';

export const appConfig: ApplicationConfig = {
  providers: [
    provideHttpClient()
  ]
};
//provideHttpClient() habilita el servicio HTTP de Angular, que permite comunicarse c
// on nuestro backend Java mediante solicitudes GET, POST, PUT y DELETE.