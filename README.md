# Rodar-Cuentas
Es un servicio que gestiona el cobro  y registro de cuentas por cobrar para un sistema de scooters y bicicletas compartidas en la ciudad.

## Configuración de Checkout

En `mid-liquidacion`, configure mediante variables de entorno `API_CUENTAS_URL`,
`API_VIAJES_GATEWAY`, `STRIPE_SECRETKEY`, `STRIPE_CHECKOUT_SUCCESS_URL`,
`STRIPE_CHECKOUT_CANCEL_URL` y `STRIPE_WEBHOOK_SECRET`. No incluya claves en el
repositorio. La redirección de éxito no acredita saldo: la recarga se registra
cuando llega el evento firmado `checkout.session.completed` de Stripe. El
controlador `UsuariosCRUD` continúa como esqueleto sin endpoints.
