# Barbería Jacob Manager 💈📱

**Barbería Jacob Manager** es una aplicación móvil nativa para Android diseñada específicamente para la gestión diaria de barberías premium. La aplicación funciona de manera **100% offline** (sin necesidad de conexión a Internet), almacenando todos los datos localmente en el dispositivo de forma rápida, eficiente y segura.

Su diseño visual y experiencia de usuario están optimizados para el uso ágil a una sola mano mientras el barbero realiza su trabajo diario.

---

## 📲 Descargar Instalador (APK)
Puedes descargar e instalar la aplicación directamente desde tu celular haciendo clic aquí:
👉 **[DESCARGAR Barbería Jacob Manager APK](https://github.com/Alejopiola21/Barberia_Jacbo_m/raw/main/Barberia_Jacob_Manager.apk)** (19.4 MB)

---

## 🎨 Identidad Visual y Estética Premium
La interfaz está inspirada en las barberías clásicas de estilo premium y elegante, incorporando:
- **Colores Principales**: Fondo Negro Puro (`#121212`), detalles vibrantes en Rojo Barber (`#D32F2F`), grises oscuros y textos blancos.
- **Logotipo Integrado**: Logotipo clásico con el poste de barbero y tijeras que viste la barra de navegación superior y el widget de escritorio.
- **Modo Oscuro Nativo**: Configurable y persistente mediante DataStore para adaptarse a la estética visual del barbero.

---

## 🚀 Funcionalidades Principales

### 1. 📊 Dashboard Principal (Inicio)
Muestra de forma inmediata las métricas clave de rendimiento del negocio:
- **Resumen Financiero**: Ganancias acumuladas del día, de la semana y del mes.
- **Contador de Cortes**: Cortes totales realizados hoy y esta semana.
- **Métricas de Eficiencia**: Tiempo promedio por corte calculado automáticamente.
- **Notificaciones Críticas**: Alertas visuales sobre insumos con stock bajo mínimo y monto acumulado de pagos pendientes (deudores).
- **Acceso Rápido al Cronómetro**: Widget integrado para iniciar el temporizador de servicio en un clic.

### 2. 👥 Gestión de Clientes (CRM Local)
- Registro completo de clientes (Nombre, Teléfono, Observaciones).
- Historial completo de visitas que registra: fecha de visita, servicio realizado, precio cobrado, tiempo empleado y estado de pago (Pagado/Pendiente).
- Acción de llamada rápida directamente desde la ficha del cliente.

### 3. ✂️ Catálogo de Servicios
- ABM (CRUD) de servicios ofrecidos.
- Configuración de nombre, precio y duración estimada por servicio.
- Precarga inicial out-of-the-box de los servicios más habituales: *Corte de pelo*, *Barba*, *Corte + barba*, *Tintura*, *Otros*.

### 4. 💸 Control Financiero y Pagos Pendientes (Deudores)
- Listado de todas las ventas históricas detallando fecha, cliente, servicio, precio y método de pago (Efectivo, Transferencia, Mercado Pago, etc.).
- Sección especial de **Deudores**: Lista organizada de cobros pendientes con indicadores visuales de color rojo y botón de cobro rápido para saldar cuentas al instante.

### 5. ⏱️ Cronómetro Inteligente y Productividad
- Cronómetro integrado para medir el tiempo real que toma cada servicio (Iniciar, Pausar, Finalizar).
- Al finalizar un corte, calcula la duración exacta y crea automáticamente el registro de tiempo y la venta asociada.
- Módulo de análisis con gráficos nativos que comparan tiempos históricos, muestran la evolución de la eficiencia semanal/mensual y destacan la mejor marca del barbero.

### 6. 📦 Gestión de Inventario (Stock)
- Registro e inventario de insumos críticos (*Repuestos de Gillette, Desinfectante, Gel, Talco, Tinturas, Shampoo, Cera*).
- Alerta visual amarilla en caso de que un insumo caiga por debajo de su stock mínimo de seguridad.
- Botones rápidos en lista para registrar consumos (`Consumir`) o reposición (`Reponer`) de productos en 1 toque.

### 7. 🎯 Sistema de Metas
- Configuración de metas semanales o mensuales (Ej: "50 cortes por semana", "200 cortes al mes", "$500,000 de ingresos", etc.).
- Barras de progreso visuales con porcentaje completado en tiempo real.

### 8. 📈 Estadísticas Avanzadas
Paneles estadísticos interactivos dibujados nativamente en `Canvas` de Jetpack Compose:
- **Gráfico de Servicios**: Barra porcentual de servicios más realizados vs menos realizados.
- **Gráfico de Recurrencia**: Gráfico circular (Doughnut) de tipo de clientes (Clientes Nuevos vs Recurrentes).
- **Gráfico de Eficiencia**: Evolución de tiempos en una gráfica de líneas dinámicas.

### 9. 🔒 Seguridad y Exportación Nativa
- Almacenamiento local mediante base de datos SQLite y Room.
- **Exportación a PDF**: Generación nativa de reportes estructurados con zebra striping y resúmenes usando `android.graphics.pdf.PdfDocument`.
- **Exportación a Excel**: Reporte de finanzas e insumos en formato CSV compatible con Microsoft Excel.
- **Copia de seguridad (Backup JSON)**: Exporta e importa el respaldo completo del negocio a un archivo local de forma manual.

---

## 🛠️ Tecnologías y Arquitectura

- **Lenguaje**: Kotlin (LTS 2.0.20)
- **Interfaz de Usuario**: Jetpack Compose con Material Design 3
- **Base de Datos**: Room Database (SQLite) con carga asíncrona mediante Coroutines y Flow reactivos.
- **Preferencias**: Preferences DataStore para configuraciones persistentes locales.
- **Patrón Arquitectónico**: MVVM (Model-View-ViewModel) limpio y escalable.
- **Principio de Desarrollo**: Metodología **Ponytail** para evitar sobre-ingeniería, garantizando un inicio de app de menos de 1.5 segundos y mínimo consumo de batería.

---

## 💻 Requisitos de Compilación

Para compilar el proyecto en Android Studio:
1. Asegúrate de tener instalado el **JDK 17 o superior** (LTS).
2. Abre la carpeta raíz en Android Studio.
3. El proyecto viene configurado con un wrapper de Gradle que descarga automáticamente los SDKs y dependencias de Room, Compose y DataStore localmente.
4. Para realizar un build rápido desde consola, ejecuta:
   ```bash
   ./gradlew assembleDebug
   ```

El archivo APK ejecutable compilado estará ubicado en:
`app/build/outputs/apk/debug/app-debug.apk`

---

## 📄 Licencia
Este proyecto es de uso personal y se distribuye bajo la licencia MIT. Desarrollado con ❤️ para Barbería Jacob.
