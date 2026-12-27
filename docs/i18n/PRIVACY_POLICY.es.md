# Política de Privacidad — HydroDrop

**Fecha de entrada en vigor:** 27 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (Maani Singh)  
**Dirección:** 89 Queens Head Road, Birmingham, Reino Unido  
**Correo electrónico de contacto:** maanindersinghsidhu@gmail.com  
**Política en línea:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#hydrodrop

## 1. Arquitectura sin conexión
HydroDrop realiza todas las conversiones de demanda IPC/UPC WSFU/DFU, cálculos de pérdida por fricción de tuberías Hazen-Williams, exportaciones CSV/PDF y almacenamiento de base de datos local Room directamente en su dispositivo, sin inicio de sesión obligatorio y sin SDK de anuncios de terceros.

## 2. Sincronización opcional en la nube y funciones de IA (Pro)
- **Google Sign-In y Cloud Firestore:** Si opcionalmente inicia sesión a través de Google Credential Manager, HydroDrop almacena sus trabajos hidráulicos guardados en una base de datos de inquilino aislada (`hydrodrop`) vinculada exclusivamente a su ID de usuario (`/users/{uid}/...`).
- **Extractor de bocetos y especificaciones con IA:** Cuando elige analizar un boceto de libreta o nota de especificación con Firebase AI Logic (`gemini-2.5-flash`), solo la imagen/texto que seleccione para esa solicitud se transmite a través de TLS para generar recuentos de accesorios estructurados.
- **Google Play Billing:** Las suscripciones y compras de por vida se procesan de forma segura por Google Play. HydroDrop no recopila ni almacena números de tarjetas de pago.

## 3. Permisos y eliminación de datos
HydroDrop solicita cero permisos confidenciales de tiempo de ejecución (como cámara, contactos o ubicación) y utiliza el selector de fotos de Android que preserva la privacidad para importaciones opcionales de bocetos. Puede eliminar trabajos locales dentro de la aplicación en cualquier momento o solicitar la eliminación de la cuenta en la nube enviando un correo electrónico a `maanindersinghsidhu@gmail.com`.
